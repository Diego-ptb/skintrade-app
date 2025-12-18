package com.skintrades.logging

import android.util.Log

class JsonTimberTree {
    fun log(priority: Int, tag: String?, message: String, t: Throwable?) {
        val level = when (priority) {
            Log.VERBOSE -> JsonLog.Level.VERBOSE
            Log.DEBUG -> JsonLog.Level.DEBUG
            Log.INFO -> JsonLog.Level.INFO
            Log.WARN -> JsonLog.Level.WARN
            Log.ERROR, Log.ASSERT -> JsonLog.Level.ERROR
            else -> JsonLog.Level.DEBUG
        }
        // reusar JsonLog; si se necesita pasar extras en el futuro, extender aquí.
        JsonLog.log(level, tag, message, t)
    }
}
