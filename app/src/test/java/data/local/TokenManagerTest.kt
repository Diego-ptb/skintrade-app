package com.skintrades.data.local

import android.content.SharedPreferences
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.mockito.Mockito.*
import org.mockito.kotlin.eq

class TokenManagerTest {
    private lateinit var mockPrefs: SharedPreferences
    private lateinit var mockEditor: SharedPreferences.Editor
    private lateinit var tokenManager: TokenManager

    @Before
    fun setup() {
        mockPrefs = mock(SharedPreferences::class.java)
        mockEditor = mock(SharedPreferences.Editor::class.java)

        `when`(mockPrefs.edit()).thenReturn(mockEditor)
        `when`(mockEditor.putString(anyString(), anyString())).thenReturn(mockEditor)
        `when`(mockEditor.clear()).thenReturn(mockEditor)
        `when`(mockEditor.apply()).then {  }

        // Usar constructor que acepta SharedPreferences para test
        tokenManager = TokenManager(null, mockPrefs)
    }

    @Test
    fun `test saveToken `() {
        val testToken = "test-jwt-token"

        tokenManager.saveToken(testToken)

        verify(mockEditor).putString("jwt_token", testToken)
        verify(mockEditor).apply()
    }

    @Test
    fun `test getToken `() {
        val testToken = "test-jwt-token"
        `when`(mockPrefs.getString(eq("jwt_token"), eq(null)))
            .thenReturn(testToken)

        val result = tokenManager.getToken()

        assertEquals(testToken, result)
        verify(mockPrefs).getString("jwt_token", null)
    }

    @Test
    fun `test getToken returns null`() {
        `when`(mockPrefs.getString(eq("jwt_token"), eq(null)))
            .thenReturn(null)

        val result = tokenManager.getToken()

        assertNull(result)
    }

    @Test
    fun `test saveUserId stores userId in preferences`() {
        val userId = "user-123"

        tokenManager.saveUserId(userId)

        verify(mockEditor).putString("user_id", userId)
        verify(mockEditor).apply()
    }

    @Test
    fun `test getUserId retrieves stored userId`() {
        val userId = "user-123"
        `when`(mockPrefs.getString(eq("user_id"), eq(null)))
            .thenReturn(userId)

        val result = tokenManager.getUserId()

        assertEquals(userId, result)
    }

    @Test
    fun `test saveUserName stores name in preferences`() {
        val userName = "John Doe"

        tokenManager.saveUserName(userName)

        verify(mockEditor).putString("user_name", userName)
        verify(mockEditor).apply()
    }

    @Test
    fun `test getUserName retrieves stored name`() {
        val userName = "John Doe"
        `when`(mockPrefs.getString(eq("user_name"), eq(null)))
            .thenReturn(userName)

        val result = tokenManager.getUserName()

        assertEquals(userName, result)
    }

    @Test
    fun `test saveLanguage stores language and updates flow`() = runTest {
        val language = "es"

        tokenManager.saveLanguage(language)

        verify(mockEditor).putString("language", language)
        verify(mockEditor).apply()

        // Verify flow is updated
        val flowValue = tokenManager.languageFlow.first()
        assertEquals(language, flowValue)
    }

    @Test
    @OptIn(ExperimentalCoroutinesApi::class)
    fun `test getLanguage retrieves stored language`() {
        val language = "en"
        `when`(mockPrefs.getString(eq("language"), eq(null)))
            .thenReturn(language)

        val result = tokenManager.getLanguage()

        assertEquals(language, result)
    }

    @Test
    fun `test getLanguage returns null when no language stored`() {
        `when`(mockPrefs.getString(eq("language"), eq(null)))
            .thenReturn(null)

        val result = tokenManager.getLanguage()

        assertNull(result)
    }

    @Test
    fun `test clear removes all data from preferences`() {
        tokenManager.clear()

        verify(mockEditor).clear()
        verify(mockEditor).apply()
    }

    @Test
    fun `test languageFlow emits initial value from preferences`() = runTest {
        val initialLanguage = "fr"
        `when`(mockPrefs.getString(eq("language"), eq(null)))
            .thenReturn(initialLanguage)

        // Crear nueva instancia con el valor mockeado
        val newTokenManager = TokenManager(null, mockPrefs)

        val flowValue = newTokenManager.languageFlow.first()
        assertEquals(initialLanguage, flowValue)
    }

    @Test
    fun `test languageFlow defaults to en when no language stored`() = runTest {
        `when`(mockPrefs.getString(eq("language"), eq(null)))
            .thenReturn(null)

        val newTokenManager = TokenManager(null, mockPrefs)

        val flowValue = newTokenManager.languageFlow.first()
        assertEquals("en", flowValue)
    }
}