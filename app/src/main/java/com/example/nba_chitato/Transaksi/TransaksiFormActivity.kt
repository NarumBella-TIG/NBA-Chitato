package com.example.nba_chitato.Transaksi

import android.os.Bundle
import android.view.MenuItem
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.nba_chitato.Data.AppDatabase
import com.example.nba_chitato.Data.Entity.TransaksiEntity
import com.example.nba_chitato.R
import com.example.nba_chitato.databinding.ActivityTransaksiFormBinding
import kotlinx.coroutines.launch

class TransaksiFormActivity : AppCompatActivity() {

    private lateinit var binding: ActivityTransaksiFormBinding
    private lateinit var db: AppDatabase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityTransaksiFormBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Kategori dikirim dari tombol di halaman Transaksi
        val kategori = intent.getStringExtra("kategori") ?: getString(R.string.kategori_jual_tbs)
        // Jual TBS = uang masuk, kategori lain = uang keluar
        val jenis = if (kategori == getString(R.string.kategori_jual_tbs)) "masuk" else "keluar"

        /** Toolbar **/
        setSupportActionBar(binding.toolbar)
        supportActionBar?.apply {
            title = "Catat " + kategori
            setDisplayHomeAsUpEnabled(true)
            setHomeAsUpIndicator(R.drawable.ic_arrow_back)
        }

        if (jenis == "masuk") {
            binding.textJenis.text = getString(R.string.jenis_pemasukan)
            binding.textJenis.setTextColor(getColor(R.color.hijau_daun))
        }
        binding.etJudul.setText(kategori)

        /** Inisialisasi DB **/
        db = AppDatabase.getInstance(this)

        binding.btnSimpan.setOnClickListener {
            val judul = binding.etJudul.text.toString().trim()
            val pihak = binding.etPihak.text.toString().trim()
            val teksNominal = binding.etNominal.text.toString()

            if (judul.isNotBlank() && pihak.isNotBlank() && teksNominal.isNotBlank() && teksNominal.toLong() > 0) {
                /** Penggunaan Coroutine dalam melakukan insert data **/
                lifecycleScope.launch {
                    val transaksi = TransaksiEntity(
                        judul = judul,
                        pihak = pihak,
                        nominal = teksNominal.toLong(),
                        jenis = jenis,
                        kategori = kategori,
                        createdAt = System.currentTimeMillis()
                    )
                    db.transaksiDao().insert(transaksi)
                    Toast.makeText(this@TransaksiFormActivity, "Transaksi tersimpan", Toast.LENGTH_SHORT).show()
                    finish()
                }
            } else {
                Toast.makeText(this, "Isi semua kolom!", Toast.LENGTH_SHORT).show()
            }
        }
    }

    // Tombol back di toolbar
    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            android.R.id.home -> {
                onBackPressedDispatcher.onBackPressed()
                true
            }

            else -> super.onOptionsItemSelected(item)
        }
    }
}
