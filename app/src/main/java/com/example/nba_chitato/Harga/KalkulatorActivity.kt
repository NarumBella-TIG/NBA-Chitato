package com.example.nba_chitato.Harga

import android.content.Intent
import android.os.Bundle
import android.view.MenuItem
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.nba_chitato.R
import com.example.nba_chitato.Transaksi.TransaksiFormActivity
import com.example.nba_chitato.databinding.ActivityKalkulatorBinding
import com.example.nba_chitato.formatRupiah

class KalkulatorActivity : AppCompatActivity() {

    private lateinit var binding: ActivityKalkulatorBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityKalkulatorBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        /** Toolbar **/
        setSupportActionBar(binding.toolbar)
        supportActionBar?.apply {
            title = getString(R.string.judul_kalkulator)
            setDisplayHomeAsUpEnabled(true)
            setHomeAsUpIndicator(R.drawable.ic_arrow_back)
        }

        // Harga TBS minggu ini langsung terisi, masih bisa diubah
        binding.etHargaTbs.setText(resources.getInteger(R.integer.harga_tbs_per_kg).toString())
        binding.etPotongan.setText("0")

        binding.btnHitung.setOnClickListener {
            hitung()
        }
    }

    private fun hitung() {
        val berat = binding.etBerat.text.toString().toLongOrNull() ?: 0L
        val potongan = binding.etPotongan.text.toString().toDoubleOrNull() ?: 0.0
        val harga = binding.etHargaTbs.text.toString().toLongOrNull() ?: 0L

        // Pesan error tampil di bawah kolom (TextInputLayout)
        binding.layoutBerat.error = if (berat <= 0) "Berat belum diisi" else null
        binding.layoutPotongan.error = if (potongan < 0 || potongan >= 100) "Potongan antara 0 sampai 99" else null
        binding.layoutHargaTbs.error = if (harga <= 0) "Harga belum diisi" else null
        if (berat <= 0 || potongan < 0 || potongan >= 100 || harga <= 0) {
            binding.cardHasil.visibility = View.GONE
            binding.btnCatat.visibility = View.GONE
            return
        }

        // Berat bersih = berat kotor dikurangi potongan sortasi
        val beratBersih = (berat * (100 - potongan) / 100).toLong()
        val total = beratBersih * harga
        val teksBerat = String.format("%,d", beratBersih).replace(",", ".") + " kg"

        binding.textDiterima.text = formatRupiah(total)
        binding.textRumus.text = teksBerat + " bersih x " + formatRupiah(harga)
        binding.cardHasil.visibility = View.VISIBLE
        binding.btnCatat.visibility = View.VISIBLE

        // Hasil hitungan dikirim ke form Transaksi, tinggal isi nama pembeli
        binding.btnCatat.setOnClickListener {
            val intent = Intent(this, TransaksiFormActivity::class.java)
            intent.putExtra("kategori", getString(R.string.kategori_jual_tbs))
            intent.putExtra("judul", "Jual TBS $teksBerat")
            intent.putExtra("nominal", total)
            startActivity(intent)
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
