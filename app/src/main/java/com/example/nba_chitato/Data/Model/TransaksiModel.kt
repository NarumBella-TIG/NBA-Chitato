package com.example.nba_chitato.Data.Model

// Satu baris tabel mobile.transaksi. id dan created_at diisi otomatis oleh Supabase.
data class TransaksiModel(
    val id: Long? = null,
    val username: String, // pemilik catatan, akun yang sedang login
    val judul: String,
    val pihak: String,
    val nominal: Long,
    val jenis: String, // "masuk" atau "keluar"
    val kategori: String,
    val created_at: String? = null
)
