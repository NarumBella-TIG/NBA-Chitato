package com.example.nba_chitato.Data.Entity

import androidx.room.Entity
import androidx.room.PrimaryKey

// Tabel transaksi kebun
@Entity(tableName = "transaksi")
data class TransaksiEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val judul: String,
    val pihak: String,
    val nominal: Long,
    val jenis: String, // "masuk" atau "keluar"
    val kategori: String,
    val createdAt: Long
)
