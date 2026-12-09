package com.stupid.chlorodachi.network

import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.Interceptor
import okhttp3.ResponseBody
import retrofit2.Retrofit
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.Path
import retrofit2.http.Query
import retrofit2.http.Streaming

private val networkJson = Json { ignoreUnknownKeys = true }

interface ApiService {
    @POST("api/v1/registration")
    suspend fun register(@Body credentials: Credentials): SessionResponse

    @POST("api/v1/login")
    suspend fun login(@Body credentials: Credentials): SessionResponse

    @POST("api/v1/refreshkey")
    suspend fun refreshAccessToken(@Body request: RefreshRequest): AccessTokenResponse

    @POST("api/v1/logout")
    suspend fun logout()

    @Multipart
    @POST("api/v1/image/upload")
    suspend fun uploadImage(@Part file: MultipartBody.Part): ResponseBody

    @Streaming
    @GET("api/v1/image/{filename}")
    suspend fun getImage(@Path("filename") filename: String): ResponseBody

    @GET("api/v1/event/get")
    suspend fun getEvents(): List<NetworkEvent>

    @GET("api/v1/greenhouse")
    suspend fun getGreenhouse(): GreenhouseResponse

    @GET("api/v1/greenhouse/zones")
    suspend fun getZones(): ZonesResponse

    @POST("api/v1/greenhouse/device/state")
    suspend fun setDeviceState(
        @Query("device_serial") deviceSerial: String,
        @Body request: DeviceStateRequest
    ): DeviceControlResponse

    @POST("api/v1/greenhouse/device/level")
    suspend fun setDeviceLevel(
        @Query("device_serial") deviceSerial: String,
        @Body request: DeviceLevelRequest
    ): DeviceControlResponse
}

object ApiServiceFactory {
    fun create(serverAddress: String, accessToken: () -> String? = { null }): ApiService {
        val baseUrl = serverAddress.trim().let {
            if (it.endsWith("/")) it
            else "$it/"
        }
        val httpClient = OkHttpClient.Builder()
            .addInterceptor(Interceptor { chain ->
                val request = chain.request().newBuilder().apply {
                    accessToken()?.let { header("Authorization", "Bearer $it") }
                }.build()
                chain.proceed(request)
            })
            .build()

        return Retrofit.Builder()
            .client(httpClient)
            .addConverterFactory(
                networkJson.asConverterFactory("application/json".toMediaType())
            )
            .baseUrl(baseUrl)
            .build()
            .create(ApiService::class.java)
    }
}