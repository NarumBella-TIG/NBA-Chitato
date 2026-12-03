package com.example.nba_chitato.Data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.nba_chitato.Data.Dao.TransaksiDao
import com.example.nba_chitato.Data.Entity.TransaksiEntity

@Database(
    entities = [TransaksiEntity::class], // tambahkan entitas baru di sini
    version = 1
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun transaksiDao(): TransaksiDao
    /* Tambahkan Dao baru di sini */

    companion object {
        @Volatile private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "palmsys_database"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
