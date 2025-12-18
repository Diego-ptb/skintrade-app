package com.skintrades.data.remote

import okhttp3.Interceptor
import okhttp3.Request
import okhttp3.Response
import okhttp3.internal.http.RealResponseBody
import okio.Buffer
import org.junit.Assert.*
import org.junit.Test
import org.mockito.Mockito.*
import org.mockito.kotlin.any

class AuthInterceptorTest {

    @Test
    fun `test intercept adds authorization`() {
        val testToken = "test-jwt-token"
        val interceptor = AuthInterceptor(testToken)

        val mockChain = mock(Interceptor.Chain::class.java)
        val originalRequest = Request.Builder()
            .url("https://api.example.com/test")
            .get()
            .build()

        val mockResponse = Response.Builder()
            .request(originalRequest)
            .protocol(okhttp3.Protocol.HTTP_1_1)
            .code(200)
            .message("OK")
            .body(RealResponseBody("application/json", 0, Buffer()))
            .build()

        `when`(mockChain.request()).thenReturn(originalRequest)
        `when`(mockChain.proceed(any())).thenAnswer { invocation ->
            val request = invocation.getArgument<Request>(0)
            assertEquals("Bearer $testToken", request.header("Authorization"))
            mockResponse
        }

        val response = interceptor.intercept(mockChain)

        verify(mockChain).proceed(any())
        assertEquals(200, response.code)
    }

    @Test
    fun `test intercept does not add authorization`() {
        val interceptor = AuthInterceptor(null)

        val mockChain = mock(Interceptor.Chain::class.java)
        val originalRequest = Request.Builder()
            .url("https://api.example.com/test")
            .get()
            .build()

        val mockResponse = Response.Builder()
            .request(originalRequest)
            .protocol(okhttp3.Protocol.HTTP_1_1)
            .code(200)
            .message("OK")
            .body(RealResponseBody("application/json", 0, Buffer()))
            .build()

        `when`(mockChain.request()).thenReturn(originalRequest)
        `when`(mockChain.proceed(any())).thenAnswer { invocation ->
            val request = invocation.getArgument<Request>(0)
            assertNull(request.header("Authorization"))
            mockResponse
        }

        val response = interceptor.intercept(mockChain)

        verify(mockChain).proceed(any())
        assertEquals(200, response.code)
    }

    @Test
    fun `test intercept does not add authorization header when token is blank`() {
        val interceptor = AuthInterceptor("")

        val mockChain = mock(Interceptor.Chain::class.java)
        val originalRequest = Request.Builder()
            .url("https://api.example.com/test")
            .get()
            .build()

        val mockResponse = Response.Builder()
            .request(originalRequest)
            .protocol(okhttp3.Protocol.HTTP_1_1)
            .code(200)
            .message("OK")
            .body(RealResponseBody("application/json", 0, Buffer()))
            .build()

        `when`(mockChain.request()).thenReturn(originalRequest)
        `when`(mockChain.proceed(any())).thenAnswer { invocation ->
            val request = invocation.getArgument<Request>(0)
            // Verify no Authorization header was added
            assertNull(request.header("Authorization"))
            mockResponse
        }

        val response = interceptor.intercept(mockChain)

        verify(mockChain).proceed(any())
        assertEquals(200, response.code)
    }

    @Test
    fun `test intercept does not add authorization `() {
        val interceptor = AuthInterceptor("   ")

        val mockChain = mock(Interceptor.Chain::class.java)
        val originalRequest = Request.Builder()
            .url("https://api.example.com/test")
            .get()
            .build()

        val mockResponse = Response.Builder()
            .request(originalRequest)
            .protocol(okhttp3.Protocol.HTTP_1_1)
            .code(200)
            .message("OK")
            .body(RealResponseBody("application/json", 0, Buffer()))
            .build()

        `when`(mockChain.request()).thenReturn(originalRequest)
        `when`(mockChain.proceed(any())).thenAnswer { invocation ->
            val request = invocation.getArgument<Request>(0)
            // Verify no Authorization header was added
            assertNull(request.header("Authorization"))
            mockResponse
        }

        val response = interceptor.intercept(mockChain)

        verify(mockChain).proceed(any())
        assertEquals(200, response.code)
    }

    @Test
    fun `test intercept preserves `() {
        val testToken = "test-jwt-token"
        val interceptor = AuthInterceptor(testToken)

        val mockChain = mock(Interceptor.Chain::class.java)
        val originalRequest = Request.Builder()
            .url("https://api.example.com/test")
            .get()
            .header("Content-Type", "application/json")
            .header("User-Agent", "TestApp")
            .build()

        val mockResponse = Response.Builder()
            .request(originalRequest)
            .protocol(okhttp3.Protocol.HTTP_1_1)
            .code(200)
            .message("OK")
            .body(RealResponseBody("application/json", 0, Buffer()))
            .build()

        `when`(mockChain.request()).thenReturn(originalRequest)
        `when`(mockChain.proceed(any())).thenAnswer { invocation ->
            val request = invocation.getArgument<Request>(0)
            // Verify Authorization header was added
            assertEquals("Bearer $testToken", request.header("Authorization"))
            // Verify existing headers are preserved
            assertEquals("application/json", request.header("Content-Type"))
            assertEquals("TestApp", request.header("User-Agent"))
            mockResponse
        }

        val response = interceptor.intercept(mockChain)

        verify(mockChain).proceed(any())
        assertEquals(200, response.code)
    }
}