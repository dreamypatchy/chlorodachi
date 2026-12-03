package com.stupid.chlorodachi.network

import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import retrofit2.Retrofit
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

private val networkJson = Json { ignoreUnknownKeys = true }

interface ApiService {
    @GET("/")
    suspend fun getRoot(): String

    @POST("api/v1/test/db/get_user")
    suspend fun getUser(@Query("username") username: String): User

    @GET("api/v1/event/get")
    suspend fun getEvents(): List<NetworkEvent>
}

object ApiServiceFactory {
    fun create(serverAddress: String): ApiService {
        val baseUrl = serverAddress.trim().let {
            if (it.endsWith("/")) it
            else "$it/"
        }

        return Retrofit.Builder()
            .addConverterFactory(
                networkJson.asConverterFactory("application/json".toMediaType())
            )
            .baseUrl(baseUrl)
            .build()
            .create(ApiService::class.java)
    }
}