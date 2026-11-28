package com.datacore.kaijuapp.data.remote

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

// Guarda el JWT que entrega el backend al iniciar sesión (solo en memoria)
object TokenStore {
    @Volatile
    var token: String? = null
}

object KaijuApiClient {
    // 10.0.2.2 es el "localhost" del PC visto desde el emulador de Android.
    // Con un celular real hay que poner la IP del PC (ej: http://192.168.1.50:8080/api/v1/).

    //aqui va la dirrecion del backend IP
    const val BASE_URL = "http://34.229.47.180:8080/api/v1/"

    // Respaldo desarrollo local (emulador Android -> localhost del PC)
    // const val BASE_URL = "http://10.0.2.2:8080/api/v1/"

    val api: KaijuApi by lazy {
        val clienteHttp = OkHttpClient.Builder()
            // agrega "Authorization: Bearer <token>" a cada petición si ya hay sesión
            .addInterceptor { cadena ->
                val token = TokenStore.token
                val peticion = if (token == null) cadena.request()
                else cadena.request().newBuilder()
                    .header("Authorization", "Bearer $token")
                    .build()
                cadena.proceed(peticion)
            }
            .addInterceptor(HttpLoggingInterceptor().apply { level = HttpLoggingInterceptor.Level.BODY })
            .callTimeout(20, TimeUnit.SECONDS)
            .build()

        Retrofit.Builder()
            .baseUrl(BASE_URL) // la barra final es necesaria
            .client(clienteHttp)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(KaijuApi::class.java)
    }
}