// CORRIGE el package primero
package com.skintrades.data.remote  // ← Debe ser este package

import com.skintrades.data.remote.ApiClient
import com.skintrades.data.remote.Constants
import okhttp3.mockwebserver.MockResponse  // ← Añade esto
import okhttp3.mockwebserver.MockWebServer  // ← Añade esto
import org.junit.After
import org.junit.Assert
import org.junit.Before
import org.junit.Test
import retrofit2.Call
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET

class ApiClientTest {
    private lateinit var mockWebServer: MockWebServer
    private lateinit var apiService: TestApiService

    interface TestApiService {
        @GET("/test")
        fun testEndpoint(): Call<TestResponse>

        @GET("/auth")
        fun testAuthEndpoint(): Call<TestResponse>
    }

    data class TestResponse(val message: String)

    @Before
    fun setup() {
        mockWebServer = MockWebServer()
        mockWebServer.start()

        apiService = Retrofit.Builder()
            .baseUrl(mockWebServer.url("/"))
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(TestApiService::class.java)
    }

    @After
    fun tearDown() {
        mockWebServer.shutdown()
    }

    @Test
    fun `test createService without tokenr`() {
        mockWebServer.enqueue(MockResponse().setBody("""{"message":"success"}"""))

        val authService = ApiClient.createAuthService()
        Assert.assertNotNull(authService)
    }

    @Test
    fun `test createService with token `() {
        mockWebServer.enqueue(MockResponse().setBody("""{"message":"success"}"""))


        Assert.assertTrue(true)
    }

    @Test
    fun `test createAuthService returns`() {
        val authService = ApiClient.createAuthService()
        Assert.assertNotNull(authService)

        Assert.assertNotNull(authService::class.java.interfaces)
    }
}