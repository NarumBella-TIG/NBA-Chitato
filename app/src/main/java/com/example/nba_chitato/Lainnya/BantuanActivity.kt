package com.example.nba_chitato.Lainnya

import android.content.Intent
import android.os.Bundle
import android.view.MenuItem
import android.widget.ArrayAdapter
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.nba_chitato.ProfilActivity
import com.example.nba_chitato.R
import com.example.nba_chitato.databinding.ActivityBantuanBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar

class BantuanActivity : AppCompatActivity() {

    private lateinit var binding: ActivityBantuanBinding

    // Pertanyaan dan jawaban seputar pemakaian PalmSys
    private val daftarBantuan = listOf(
        "Bagaimana cara mencatat transaksi?" to
                "Buka menu Transaksi, ketuk kategori (Jual TBS, Pupuk, Upah Panen, atau Alat Kebun), isi form, lalu ketuk Simpan Transaksi.",
        "Bagaimana cara mengubah atau menghapus transaksi?" to
                "Ketuk item di Transaksi terakhir untuk mengubahnya. Ketuk ikon tempat sampah di sebelah kanan untuk menghapus.",
        "Bagaimana cara memindahkan dana antar kantong?" to
                "Buka menu Kantong, ketuk kartu kantong asal, pilih kantong tujuan, isi nominal, lalu ketuk Transfer.",
        "Bagaimana cara mengubah harga pupuk?" to
                "Buka menu Harga. Ketuk pupuk untuk mengubah, tekan lama untuk menghapus, atau ketuk tombol tambah untuk pupuk baru.",
        "Untuk apa QR di Nota & QR?" to
                "Pengepul membuat QR dari nota jual TBS di tab Buat QR. Petani memindainya di tab Scan QR, lalu form transaksi terisi sendiri.",
        "Di mana foto nota disimpan?" to
                "Di Galeri HP, folder PalmSys.",
        "Kenapa data gagal dimuat?" to
                "Data disimpan di server, jadi HP harus terhubung ke internet. Periksa koneksi lalu buka ulang halamannya.",
        "Bagaimana cara keluar dari akun?" to
                "Buka menu Lainnya, lalu ketuk Keluar."
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityBantuanBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        /** Toolbar **/
        setSupportActionBar(binding.toolbar)
        supportActionBar?.apply {
            title = getString(R.string.judul_bantuan)
            setDisplayHomeAsUpEnabled(true)
            setHomeAsUpIndicator(R.drawable.ic_arrow_back)
        }

        // ListView dengan ArrayAdapter: satu baris satu pertanyaan
        val pertanyaan = daftarBantuan.map { it.first }
        binding.listBantuan.adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, pertanyaan)

        binding.listBantuan.setOnItemClickListener { _, _, position, _ ->
            val (tanya, jawab) = daftarBantuan[position]
            MaterialAlertDialogBuilder(this)
                .setTitle(tanya)
                .setMessage(jawab)
                .setPositiveButton("Mengerti") { dialog, _ ->
                    dialog.dismiss()
                }
                .setNegativeButton("Belum jelas") { dialog, _ ->
                    dialog.dismiss()
                    tawarkanKontak()
                }
                .show()
        }
    }

    // Snackbar dengan tombol aksi menuju halaman Profil Developer
    private fun tawarkanKontak() {
        Snackbar.make(binding.root, "Tanyakan langsung ke developer", Snackbar.LENGTH_LONG)
            .setAction("Lihat kontak") {
                startActivity(Intent(this, ProfilActivity::class.java))
            }
            .show()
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
