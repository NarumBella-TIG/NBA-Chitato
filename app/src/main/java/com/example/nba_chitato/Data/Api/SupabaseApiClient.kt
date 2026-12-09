package com.example.nba_chitato.Data.Api

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object SupabaseApiClient {
    // REST API Supabase: https://<project-url>/rest/v1/<nama-tabel>
    private const val BASE_URL = "$SUPABASE_URL/rest/v1/"

    val apiService: SupabaseApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(SupabaseApiService::class.java)
    }
}
