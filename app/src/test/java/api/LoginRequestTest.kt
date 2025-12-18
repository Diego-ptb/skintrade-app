package com.skintrades.data.remote.dto

import org.junit.Assert.*
import org.junit.Test

class LoginRequestTest {
    @Test
    fun testLoginRequest() {
        val request = LoginRequest("user", "pass")
        assertEquals("user", request.username)
        assertEquals("pass", request.password)
    }

    @Test
    fun testEqualsAndHashCode() {
        val request1 = LoginRequest("user", "pass")
        val request2 = LoginRequest("user", "pass")
        assertEquals(request1, request2)
        assertEquals(request1.hashCode(), request2.hashCode())
    }
}