package com.example.agenticlender.data

import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit

object RetrofitInstance {

    private const val BASE_URL =
        "https://api4gpgp.pythonanywhere.com/"

    private val json = Json {
        ignoreUnknownKeys = true
    }

    val client = OkHttpClient.Builder()
        .addInterceptor(BasicAuthInterceptor("Get your own login", "Buddy"))
        .build()

    val retrofit = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .client(client)
        .addConverterFactory(
            json.asConverterFactory(
                "application/json".toMediaType()
            )
        )
        .build()

    val api = retrofit.create(AssessmentAPIService::class.java)
}