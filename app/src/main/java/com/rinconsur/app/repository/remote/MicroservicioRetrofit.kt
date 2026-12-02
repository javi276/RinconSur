package com.rinconsur.app.repository.remote

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object MicroservicioRetrofit {
    private const val BASE_URL = "https://rinconsur-backend.onrender.com/api/"

    val api: MicroservicioApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(MicroservicioApiService::class.java)
    }
}
