package com.skintrades.data.local

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

open class TokenManager(
    context: Context?,
    private val testPrefs: SharedPreferences? = null
) {

    // Si vienen prefs de test → úsalas
    // Si no, usa las prefs reales desde el contexto
    protected open val prefs: SharedPreferences =
        testPrefs ?: context!!.getSharedPreferences("auth_prefs", Context.MODE_PRIVATE)

    // Simple state flow to observe language changes
    private val _languageFlow = MutableStateFlow(getLanguage() ?: "es")
    val languageFlow: StateFlow<String> = _languageFlow

    companion object {
        private const val KEY_TOKEN = "jwt_token"
        private const val KEY_USER_ID = "user_id"
        private const val KEY_USER_NAME = "user_name"
        private const val KEY_LANGUAGE = "language"
    }

    fun saveToken(token: String) {
        prefs.edit().putString(KEY_TOKEN, token).apply()
    }

    fun getToken(): String? {
        return prefs.getString(KEY_TOKEN, null)
    }

    fun saveUserId(userId: String) {
        prefs.edit().putString(KEY_USER_ID, userId).apply()
    }

    fun getUserId(): String? {
        return prefs.getString(KEY_USER_ID, null)
    }

    fun saveUserName(name: String) {
        prefs.edit().putString(KEY_USER_NAME, name).apply()
    }

    fun getUserName(): String? {
        return prefs.getString(KEY_USER_NAME, null)
    }

    fun saveLanguage(language: String) {
        prefs.edit().putString(KEY_LANGUAGE, language).apply()
        _languageFlow.value = language
    }

    fun getLanguage(): String? {
        return prefs.getString(KEY_LANGUAGE, null)
    }

    fun clear() {
        prefs.edit().clear().apply()
    }
}
