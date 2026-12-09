package com.example.nba_chitato.Harga

import android.os.Bundle
import android.view.MenuItem
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.nba_chitato.Data.Api.SupabaseApiClient
import com.example.nba_chitato.Data.Model.HargaPupukModel
import com.example.nba_chitato.R
import com.example.nba_chitato.databinding.ActivityHargaPupukFormBinding
import kotlinx.coroutines.launch

class HargaPupukFormActivity : AppCompatActivity() {

    private lateinit var binding: ActivityHargaPupukFormBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityHargaPupukFormBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // id dikirim hanya saat mengubah data; -1 berarti data baru
        val id = intent.getLongExtra("id", -1L)
        val modeUbah = id != -1L

        /** Toolbar **/
        setSupportActionBar(binding.toolbar)
        supportActionBar?.apply {
            title = if (modeUbah) "Ubah Harga Pupuk" else "Tambah Harga Pupuk"
            setDisplayHomeAsUpEnabled(true)
            setHomeAsUpIndicator(R.drawable.ic_arrow_back)
        }

        if (modeUbah) {
            // Isi form dengan data lama
            binding.etNama.setText(intent.getStringExtra("nama"))
            binding.etHarga.setText(intent.getLongExtra("harga", 0L).toString())
            binding.etSatuan.setText(intent.getStringExtra("satuan"))
            binding.btnSimpan.text = getString(R.string.tombol_simpan_perubahan)
        } else {
            binding.etSatuan.setText("per karung 50 kg")
        }

        binding.btnSimpan.setOnClickListener {
            val nama = binding.etNama.text.toString().trim()
            val teksHarga = binding.etHarga.text.toString()
            val satuan = binding.etSatuan.text.toString().trim()

            if (nama.isNotBlank() && teksHarga.isNotBlank() && satuan.isNotBlank() && teksHarga.toLong() > 0) {
                val pupuk = HargaPupukModel(nama = nama, harga = teksHarga.toLong(), satuan = satuan)
                simpan(modeUbah, id, pupuk)
            } else {
                Toast.makeText(this, "Isi semua kolom!", Toast.LENGTH_SHORT).show()
            }
        }
    }

    // CREATE: POST /harga_pupuk, UPDATE: PATCH /harga_pupuk?id=eq.<id>
    private fun simpan(modeUbah: Boolean, id: Long, pupuk: HargaPupukModel) {
        binding.btnSimpan.isEnabled = false
        lifecycleScope.launch {
            try {
                val response = if (modeUbah) {
                    SupabaseApiClient.apiService.ubahHargaPupuk("eq.$id", pupuk)
                } else {
                    SupabaseApiClient.apiService.tambahHargaPupuk(pupuk)
                }

                if (response.isSuccessful) {
                    val pesan = if (modeUbah) "Harga pupuk diperbarui" else "Harga pupuk ditambahkan"
                    Toast.makeText(this@HargaPupukFormActivity, pesan, Toast.LENGTH_SHORT).show()
                    finish()
                } else {
                    Toast.makeText(this@HargaPupukFormActivity, "Gagal menyimpan (kode " + response.code() + ")", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(this@HargaPupukFormActivity, "Tidak bisa terhubung ke server", Toast.LENGTH_SHORT).show()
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
