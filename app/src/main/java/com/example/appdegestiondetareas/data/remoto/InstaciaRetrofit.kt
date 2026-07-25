package com.example.appdegestiondetareas.data.remoto

import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object InstaciaRetrofit {
    private const val BASE_URL = "https://jsonplaceholder.typicode.com/"
    private val http = OkHttpClient.Builder().build()

    val api: ServicioApi by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(http)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ServicioApi::class.java)
    }
}
