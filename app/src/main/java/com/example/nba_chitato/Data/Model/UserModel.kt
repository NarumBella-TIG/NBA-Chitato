package com.example.nba_chitato.Data.Model

// Satu baris tabel mobile.users. id dan created_at diisi otomatis oleh Supabase.
data class UserModel(
    val id: Long? = null,
    val nama: String,
    val email: String,
    val username: String,
    val password: String,
    val created_at: String? = null
)
