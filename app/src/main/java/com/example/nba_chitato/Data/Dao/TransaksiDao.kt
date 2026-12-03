package com.example.nba_chitato.Data.Dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import com.example.nba_chitato.Data.Entity.TransaksiEntity

@Dao
interface TransaksiDao {
    // Transaksi terbaru tampil paling atas
    @Query("SELECT * FROM transaksi ORDER BY createdAt DESC")
    suspend fun getAll(): List<TransaksiEntity>

    @Insert
    suspend fun insert(transaksi: TransaksiEntity)

    @Delete
    suspend fun delete(transaksi: TransaksiEntity)
}
