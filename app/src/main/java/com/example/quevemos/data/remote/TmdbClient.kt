package com.example.quevemos.data.remote

import com.example.quevemos.BuildConfig
import com.example.quevemos.data.remote.api.TmdbApi
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

/**
 * Cliente HTTP centralizado para TMDB.
 * Utiliza un [Interceptor] de OkHttp para inyectar automáticamente el Bearer Token en todas las peticiones,
 * protegiendo a los repositorios de llamadas directas a BuildConfig.
 */
object TmdbClient {

    private const val BASE_URL = "https://api.themoviedb.org/3/"

    private val authInterceptor = Interceptor { chain ->
        val originalRequest = chain.request()
        val authenticatedRequest = originalRequest.newBuilder()
            .header("Authorization", "Bearer ${BuildConfig.TMDB_READ_ACCESS_TOKEN}")
            .header("Accept", "application/json")
            .build()
        chain.proceed(authenticatedRequest)
    }

    private val okHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .addInterceptor(authInterceptor)
            .build()
    }

    val api: TmdbApi by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(TmdbApi::class.java)
    }
}
