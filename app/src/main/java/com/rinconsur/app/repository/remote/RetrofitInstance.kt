package com.rinconsur.app.repository.remote

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

/** API externa (JSONPlaceholder), usada en la pantalla Comunicados. */
object RetrofitInstance {
    private const val BASE_URL = "https://jsonplaceholder.typicode.com/"

    val api: ApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }
}
