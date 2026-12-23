package com.example.nba_chitato.Transaksi

import android.os.Bundle
import android.view.MenuItem
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.nba_chitato.Data.Api.SupabaseApiClient
import com.example.nba_chitato.Data.Model.TransaksiModel
import com.example.nba_chitato.R
import com.example.nba_chitato.databinding.ActivityTransaksiFormBinding
import com.example.nba_chitato.usernameLogin
import kotlinx.coroutines.launch

class TransaksiFormActivity : AppCompatActivity() {

    private lateinit var binding: ActivityTransaksiFormBinding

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

        // id dikirim hanya saat mengubah transaksi; -1 berarti transaksi baru
        val id = intent.getLongExtra("id", -1L)
        val modeUbah = id != -1L

        // Kategori dikirim dari tombol di halaman Transaksi
        val kategori = intent.getStringExtra("kategori") ?: getString(R.string.kategori_jual_tbs)
        // Jual TBS = uang masuk, kategori lain = uang keluar
        val jenis = if (kategori == getString(R.string.kategori_jual_tbs)) "masuk" else "keluar"

        /** Toolbar **/
        setSupportActionBar(binding.toolbar)
        supportActionBar?.apply {
            title = if (modeUbah) "Ubah Transaksi" else "Catat " + kategori
            setDisplayHomeAsUpEnabled(true)
            setHomeAsUpIndicator(R.drawable.ic_arrow_back)
        }

        if (jenis == "masuk") {
            binding.textJenis.text = getString(R.string.jenis_pemasukan)
            binding.textJenis.setTextColor(getColor(R.color.hijau_daun))
        }

        if (modeUbah) {
            // Isi form dengan data lama
            binding.etJudul.setText(intent.getStringExtra("judul"))
            binding.etPihak.setText(intent.getStringExtra("pihak"))
            binding.etNominal.setText(intent.getLongExtra("nominal", 0L).toString())
            binding.btnSimpan.text = getString(R.string.tombol_simpan_perubahan)
        } else {
            // Dari hasil scan QR nota, judul, pihak, dan nominal ikut dikirim
            binding.etJudul.setText(intent.getStringExtra("judul") ?: kategori)
            binding.etPihak.setText(intent.getStringExtra("pihak"))
            val nominal = intent.getLongExtra("nominal", 0L)
            if (nominal > 0) {
                binding.etNominal.setText(nominal.toString())
            }
        }

        binding.btnSimpan.setOnClickListener {
            val judul = binding.etJudul.text.toString().trim()
            val pihak = binding.etPihak.text.toString().trim()
            val teksNominal = binding.etNominal.text.toString()

            if (judul.isNotBlank() && pihak.isNotBlank() && teksNominal.isNotBlank() && teksNominal.toLong() > 0) {
                val transaksi = TransaksiModel(
                    username = usernameLogin(this),
                    judul = judul,
                    pihak = pihak,
                    nominal = teksNominal.toLong(),
                    jenis = jenis,
                    kategori = kategori
                )
                simpan(modeUbah, id, transaksi)
            } else {
                Toast.makeText(this, "Isi semua kolom!", Toast.LENGTH_SHORT).show()
            }
        }
    }

    // CREATE: POST /transaksi, UPDATE: PATCH /transaksi?id=eq.<id>
    private fun simpan(modeUbah: Boolean, id: Long, transaksi: TransaksiModel) {
        binding.btnSimpan.isEnabled = false
        lifecycleScope.launch {
            try {
                val response = if (modeUbah) {
                    SupabaseApiClient.apiService.ubahTransaksi("eq.$id", transaksi)
                } else {
                    SupabaseApiClient.apiService.tambahTransaksi(transaksi)
                }

                if (response.isSuccessful) {
                    val pesan = if (modeUbah) "Transaksi diperbarui" else "Transaksi tersimpan"
                    Toast.makeText(this@TransaksiFormActivity, pesan, Toast.LENGTH_SHORT).show()
                    finish()
                } else {
                    Toast.makeText(this@TransaksiFormActivity, "Gagal menyimpan (kode " + response.code() + ")", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(this@TransaksiFormActivity, "Tidak bisa terhubung ke server", Toast.LENGTH_SHORT).show()
            }
            binding.btnSimpan.isEnabled = true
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
