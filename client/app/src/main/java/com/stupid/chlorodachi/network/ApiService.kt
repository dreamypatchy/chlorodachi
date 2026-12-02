package com.stupid.chlorodachi.network

import retrofit2.Retrofit
import retrofit2.converter.scalars.ScalarsConverterFactory
import retrofit2.http.GET

interface ApiService {
    @GET("/")
    suspend fun getRoot(): String
}

object ApiServiceFactory {
    fun create(serverAddress: String): ApiService {
        val baseUrl = serverAddress.trim().let {
            if (it.endsWith("/")) it
            else "$it/"
        }

        return Retrofit.Builder()
            .addConverterFactory(ScalarsConverterFactory.create())
            .baseUrl(baseUrl)
            .build()
            .create(ApiService::class.java)
    }
}