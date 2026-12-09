package com.example.nba_chitato.Data.Model

// Satu baris tabel mobile.harga_pupuk. id dan created_at diisi otomatis oleh Supabase.
data class HargaPupukModel(
    val id: Long? = null,
    val nama: String,
    val harga: Long,
    val satuan: String,
    val created_at: String? = null
)
