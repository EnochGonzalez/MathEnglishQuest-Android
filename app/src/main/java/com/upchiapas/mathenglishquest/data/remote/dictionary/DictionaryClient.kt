package com.upchiapas.mathenglishquest.data.remote.dictionary

import okhttp3.ConnectionPool
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

/** Arma el cliente de Retrofit (dirección base, tiempos de espera, pool de conexiones y Gson). */
object DictionaryClient {
    private const val BASE_URL = "https://api.dictionaryapi.dev/"

    /** Cliente HTTP compartido y elástico: reutiliza conexiones y reintenta fallos transitorios de red. */
    val httpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .callTimeout(25, TimeUnit.SECONDS)   // tope para toda la llamada: nunca se queda cargando para siempre
            .retryOnConnectionFailure(true)
            .connectionPool(ConnectionPool(5, 5, TimeUnit.MINUTES))
            .build()
    }

    fun createApi(): DictionaryApi {
        return Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(httpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(DictionaryApi::class.java)
    }
}
