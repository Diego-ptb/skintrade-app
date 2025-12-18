package com.skintrades.logging

import android.util.Log
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object JsonLog {
    enum class Level(val priority: Int, val nameStr: String) {
        VERBOSE(Log.VERBOSE, "VERBOSE"),
        DEBUG(Log.DEBUG, "DEBUG"),
        INFO(Log.INFO, "INFO"),
        WARN(Log.WARN, "WARN"),
        ERROR(Log.ERROR, "ERROR")
    }

    private val dateFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSSZ", Locale.US)

    private const val MAX_FIELD_LENGTH = 3000   // límite por campo (mensaje/stack)
    private const val MAX_JSON_LENGTH = 3800    // margen seguro para Logcat (~4000)

    private fun stackTraceToString(t: Throwable?): String? {
        if (t == null) return null
        val sw = java.io.StringWriter()
        val pw = java.io.PrintWriter(sw)
        t.printStackTrace(pw)
        pw.flush()
        val raw = sw.toString()
        // Sanear saltos de línea para que JSON sea una sola línea y truncar si es muy largo
        val singleLine = raw.replace("\r\n", "\n").replace("\n", "\\n")
        return if (singleLine.length > MAX_FIELD_LENGTH) {
            singleLine.substring(0, MAX_FIELD_LENGTH) + "\\n...(truncated)"
        } else {
            singleLine
        }
    }

    private fun buildJson(level: Level, tag: String?, message: String?, t: Throwable?, extras: Map<String, Any>?): String {
        val obj = JSONObject()
        try {
            obj.put("ts", dateFormat.format(Date()))
            obj.put("pid", android.os.Process.myPid())
            obj.put("tid", android.os.Process.myTid())
            obj.put("level", level.nameStr)
            if (!tag.isNullOrEmpty()) obj.put("tag", tag)
            if (!message.isNullOrEmpty()) {
                // sanear mensaje y truncar si es demasiado largo
                var m = message.replace("\r\n", "\n").replace("\n", "\\n")
                if (m.length > MAX_FIELD_LENGTH) {
                    m = m.substring(0, MAX_FIELD_LENGTH) + "...(truncated)"
                }
                obj.put("msg", m)
            }
            stackTraceToString(t)?.let { obj.put("throw", it) }
            if (!extras.isNullOrEmpty()) {
                val ex = JSONObject()
                extras.forEach { (k, v) -> ex.put(k, JSONObject.wrap(v)) }
                obj.put("extras", ex)
            }

            // construir string y detectar si habría truncamiento por Logcat
            var jsonStr = obj.toString()
            if (jsonStr.length > MAX_JSON_LENGTH) {
                // intentar marcar truncamiento: recortar campos más grandes si es posible
                if (obj.has("throw")) {
                    val th = obj.optString("throw")
                    val truncatedTh = if (th.length > MAX_FIELD_LENGTH) th.substring(0, MAX_FIELD_LENGTH) + "\\n...(truncated)" else th
                    obj.put("throw", truncatedTh)
                }
                if (obj.has("msg")) {
                    val ms = obj.optString("msg")
                    val truncatedMsg = if (ms.length > MAX_FIELD_LENGTH) ms.substring(0, MAX_FIELD_LENGTH) + "...(truncated)" else ms
                    obj.put("msg", truncatedMsg)
                }
                obj.put("truncated", true)
                jsonStr = obj.toString()
                // si aún es demasiado largo, recortar a MAX_JSON_LENGTH manteniendo JSON válido
                if (jsonStr.length > MAX_JSON_LENGTH) {
                    // fallback: devolver un JSON mínimo indicando truncamiento
                    return "{\"ts\":\"${dateFormat.format(Date())}\",\"level\":\"${level.nameStr}\",\"tag\":\"${tag ?: "JsonLog"}\",\"msg\":\"(truncated)\",\"truncated\":true}"
                }
            }
            return jsonStr
        } catch (e: Exception) {
            // fallback simple JSON-like string
            val safeMsg = message?.replace("\"", "\\\"") ?: ""
            return "{\"level\":\"${level.nameStr}\",\"msg\":\"$safeMsg\"}"
        }
    }

    fun log(level: Level, tag: String? = null, message: String?, t: Throwable? = null, extras: Map<String, Any>? = null) {
        val json = buildJson(level, tag, message, t, extras)
        Log.println(level.priority, tag ?: "JsonLog", json)
    }

    // Conveniencias
    fun v(tag: String? = null, message: String?, t: Throwable? = null, extras: Map<String, Any>? = null) =
        log(Level.VERBOSE, tag, message, t, extras)
    fun d(tag: String? = null, message: String?, t: Throwable? = null, extras: Map<String, Any>? = null) =
        log(Level.DEBUG, tag, message, t, extras)
    fun i(tag: String? = null, message: String?, t: Throwable? = null, extras: Map<String, Any>? = null) =
        log(Level.INFO, tag, message, t, extras)
    fun w(tag: String? = null, message: String?, t: Throwable? = null, extras: Map<String, Any>? = null) =
        log(Level.WARN, tag, message, t, extras)
    fun e(tag: String? = null, message: String?, t: Throwable? = null, extras: Map<String, Any>? = null) =
        log(Level.ERROR, tag, message, t, extras)
}
