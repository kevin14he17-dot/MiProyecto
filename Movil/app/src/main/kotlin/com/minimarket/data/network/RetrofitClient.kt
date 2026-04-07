package com.minimarket.data.network

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

// =============================================
// RETROFIT CLIENT - Configura cliente HTTP
// Patrón EXACTO del .md de referencia
// object = Singleton (una sola instancia)
// =============================================

object RetrofitClient {

    // ⚠️ Cambiar esta IP por la IP real del servidor
    private const val BASE_URL = "http://192.168.1.100:3000/"

    // Crea instancia de Retrofit (singleton)
    private val retrofit = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    // Exposición del servicio de API
    val apiService: ApiService = retrofit.create(ApiService::class.java)
}
