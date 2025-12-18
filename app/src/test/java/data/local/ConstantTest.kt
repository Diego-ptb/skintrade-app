package com.skintrades.data.remote

import org.junit.Assert.*
import org.junit.Test

class ConstantsTest {
    @Test
    fun testApiBaseUrl() {
        assertEquals("http://54.167.33.43:8080/", Constants.API_BASE_URL)
    }
}