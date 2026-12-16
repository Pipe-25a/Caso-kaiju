package com.datacore.kaijuapp.data.remote

import com.datacore.kaijuapp.BuildConfig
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
    // Las URL base se leen dinámicamente desde BuildConfig (configuradas por entorno en local.properties / gradle)
    val BASE_URL_EMULATOR: String = BuildConfig.BASE_URL_EMULATOR
    val BASE_URL_SERVER: String = BuildConfig.BASE_URL_SERVER
    val BASE_URL: String = BuildConfig.BASE_URL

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
            .addInterceptor(HttpLoggingInterceptor().apply { level = if (BuildConfig.DEBUG) HttpLoggingInterceptor.Level.BODY
            else HttpLoggingInterceptor.Level.NONE })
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
