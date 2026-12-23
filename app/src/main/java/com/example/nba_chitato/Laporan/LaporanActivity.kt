package com.example.nba_chitato.Laporan

import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.SimpleAdapter
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.nba_chitato.Data.Api.SupabaseApiClient
import com.example.nba_chitato.Data.Model.TransaksiModel
import com.example.nba_chitato.R
import com.example.nba_chitato.bacaWaktu
import com.example.nba_chitato.databinding.ActivityLaporanBinding
import com.example.nba_chitato.formatRupiah
import com.example.nba_chitato.usernameLogin
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class LaporanActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLaporanBinding

    private val semuaTransaksi = mutableListOf<TransaksiModel>() // semua data dari Supabase
    private var teksLaporan = "" // isi pesan untuk tombol Bagikan

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityLaporanBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        /** Toolbar **/
        setSupportActionBar(binding.toolbar)
        supportActionBar?.apply {
            title = getString(R.string.judul_laporan)
            setDisplayHomeAsUpEnabled(true)
            setHomeAsUpIndicator(R.drawable.ic_arrow_back)
        }

        // Ganti periode dengan Chip: bulan ini atau semua
        binding.chipGroupPeriode.setOnCheckedStateChangeListener { _, _ ->
            tampilkanLaporan()
        }
    }

    override fun onResume() {
        super.onResume()
        fetchTransaksi()
    }

    // READ: GET /transaksi?username=eq.<username>
    private fun fetchTransaksi() {
        lifecycleScope.launch {
            try {
                val data = SupabaseApiClient.apiService.getTransaksi("eq." + usernameLogin(this@LaporanActivity))
                semuaTransaksi.clear()
                semuaTransaksi.addAll(data)
                tampilkanLaporan()
            } catch (e: Exception) {
                Snackbar.make(binding.root, "Gagal memuat laporan dari server", Snackbar.LENGTH_LONG)
                    .setAction("Coba lagi") { fetchTransaksi() }
                    .show()
            }
        }
    }

    private fun tampilkanLaporan() {
        // Bandingkan tahun-bulan tiap transaksi dengan bulan sekarang, contoh "2026-12"
        val formatBulan = SimpleDateFormat("yyyy-MM", Locale.US)
        val bulanIni = formatBulan.format(Date())
        val data = if (binding.chipBulanIni.isChecked) {
            semuaTransaksi.filter {
                val waktu = bacaWaktu(it.created_at)
                waktu != null && formatBulan.format(waktu) == bulanIni
            }
        } else {
            semuaTransaksi
        }

        val masuk = data.filter { it.jenis == "masuk" }.sumOf { it.nominal }
        val keluar = data.filter { it.jenis == "keluar" }.sumOf { it.nominal }
        binding.textMasuk.text = "+" + formatRupiah(masuk)
        binding.textKeluar.text = "-" + formatRupiah(keluar)
        binding.textSelisih.text = if (masuk >= keluar) formatRupiah(masuk - keluar) else "-" + formatRupiah(keluar - masuk)

        // Total tiap kategori ditampilkan dengan ListView dan SimpleAdapter
        val rincian = data.groupBy { it.kategori }.map { (kategori, isi) ->
            val tanda = if (isi[0].jenis == "masuk") "+" else "-"
            mapOf(
                "title" to kategori,
                "desc" to isi.size.toString() + " transaksi · " + tanda + formatRupiah(isi.sumOf { it.nominal })
            )
        }
        binding.listRincian.adapter = SimpleAdapter(
            this,
            rincian,
            android.R.layout.simple_list_item_2,
            arrayOf("title", "desc"),
            intArrayOf(android.R.id.text1, android.R.id.text2)
        )
        binding.textKosong.visibility = if (data.isEmpty()) View.VISIBLE else View.GONE

        teksLaporan = "Laporan Keuangan Kebun PalmSys\n" +
                "Pemasukan: " + formatRupiah(masuk) + "\n" +
                "Pengeluaran: " + formatRupiah(keluar) + "\n" +
                "Selisih: " + binding.textSelisih.text + "\n\n" +
                rincian.joinToString("\n") { it["title"] + " (" + it["desc"] + ")" }
    }

    private fun bagikan() {
        val intent = Intent(Intent.ACTION_SEND)
        intent.type = "text/plain"
        intent.putExtra(Intent.EXTRA_TEXT, teksLaporan)
        startActivity(Intent.createChooser(intent, "Bagikan laporan lewat"))
    }

    // Option Menu: Bagikan dan Muat ulang
    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.laporan_menu, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_bagikan -> {
                bagikan()
                true
            }

            R.id.action_muat_ulang -> {
                fetchTransaksi()
                true
            }

            android.R.id.home -> {
                onBackPressedDispatcher.onBackPressed()
                true
            }

            else -> super.onOptionsItemSelected(item)
        }
    }
}
