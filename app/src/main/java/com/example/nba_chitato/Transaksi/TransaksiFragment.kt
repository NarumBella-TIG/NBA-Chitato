package com.example.nba_chitato.Transaksi

import android.content.Context.MODE_PRIVATE
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.DividerItemDecoration
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.nba_chitato.Data.AppDatabase
import com.example.nba_chitato.Data.Entity.TransaksiEntity
import com.example.nba_chitato.R
import com.example.nba_chitato.databinding.FragmentTransaksiBinding
import kotlinx.coroutines.launch

class TransaksiFragment : Fragment() {
    private var _binding: FragmentTransaksiBinding? = null
    private val binding get() = _binding!!

    /** Variabel database & Adapter **/
    private lateinit var adapter: TransaksiAdapter
    private lateinit var db: AppDatabase
    private val semuaTransaksi = mutableListOf<TransaksiEntity>() // semua data dari Room
    private val transaksiTampil = mutableListOf<TransaksiEntity>() // data setelah difilter Chip

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _binding = FragmentTransaksiBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        (requireActivity() as AppCompatActivity).setSupportActionBar(binding.toolbar)
        (requireActivity() as AppCompatActivity).supportActionBar?.apply {
            title = "Transaksi"
        }

        // Tombol kategori di GridLayout membuka form catat transaksi
        binding.btnJualTbs.setOnClickListener { bukaForm(getString(R.string.kategori_jual_tbs)) }
        binding.btnPupuk.setOnClickListener { bukaForm(getString(R.string.kategori_pupuk)) }
        binding.btnUpah.setOnClickListener { bukaForm(getString(R.string.kategori_upah)) }
        binding.btnAlat.setOnClickListener { bukaForm(getString(R.string.kategori_alat)) }

        /** Inisialisasi AppDatabase & Adapter **/
        db = AppDatabase.getInstance(requireContext())
        adapter = TransaksiAdapter(transaksiTampil, this)

        binding.rvTransaksi.layoutManager = LinearLayoutManager(requireContext())
        binding.rvTransaksi.adapter = adapter

        // Garis pemisah antar item
        val dividerItemDecoration = DividerItemDecoration(context, DividerItemDecoration.VERTICAL)
        binding.rvTransaksi.addItemDecoration(dividerItemDecoration)

        // Filter riwayat dengan ChipGroup
        binding.chipGroupFilter.setOnCheckedStateChangeListener { _, _ ->
            terapkanFilter()
        }

        fetchTransaksi()
    }

    // Dipanggil lagi setelah TransaksiFormActivity ditutup
    override fun onResume() {
        super.onResume()
        fetchTransaksi()
    }

    private fun bukaForm(kategori: String) {
        val intent = Intent(requireContext(), TransaksiFormActivity::class.java)
        intent.putExtra("kategori", kategori)
        startActivity(intent)
    }

    private fun fetchTransaksi() {
        lifecycleScope.launch {
            isiContohSekali()
            val data = db.transaksiDao().getAll() // pemanggilan query
            semuaTransaksi.clear()
            semuaTransaksi.addAll(data)
            terapkanFilter()
        }
    }

    private fun terapkanFilter() {
        val dipilih = binding.chipGroupFilter.checkedChipId
        transaksiTampil.clear()
        when (dipilih) {
            binding.chipMasuk.id -> transaksiTampil.addAll(semuaTransaksi.filter { it.jenis == "masuk" })
            binding.chipKeluar.id -> transaksiTampil.addAll(semuaTransaksi.filter { it.jenis == "keluar" })
            else -> transaksiTampil.addAll(semuaTransaksi)
        }
        adapter.notifyDataSetChanged()

        // Pesan saat riwayat kosong
        binding.textKosong.visibility = if (transaksiTampil.isEmpty()) View.VISIBLE else View.GONE
    }

    fun deleteTransaksi(transaksi: TransaksiEntity) {
        lifecycleScope.launch {
            db.transaksiDao().delete(transaksi) // hapus transaksi
            fetchTransaksi()                    // ambil lagi data terbaru
        }
    }

    // Data contoh dimasukkan ke Room satu kali saja, saat aplikasi pertama dibuka
    private suspend fun isiContohSekali() {
        val appPref = requireContext().getSharedPreferences("app_pref", MODE_PRIVATE)
        if (appPref.getBoolean("contoh_transaksi_dimuat", false)) return
        // Tandai dulu sebelum insert, karena fetchTransaksi() bisa terpanggil dua kali
        // (onViewCreated dan onResume) sehingga data contoh tidak masuk dobel
        appPref.edit().putBoolean("contoh_transaksi_dimuat", true).apply()

        val sehari = 24L * 60 * 60 * 1000
        val sekarang = System.currentTimeMillis()
        val contoh = listOf(
            TransaksiEntity(judul = "Jual TBS 1,1 ton", pihak = "PT Sawit Jaya", nominal = 3410000, jenis = "masuk", kategori = "Jual TBS", createdAt = sekarang - 26 * sehari),
            TransaksiEntity(judul = "Servis egrek dan dodos", pihak = "Bengkel Jaya", nominal = 150000, jenis = "keluar", kategori = "Alat Kebun", createdAt = sekarang - 16 * sehari),
            TransaksiEntity(judul = "Upah pemupukan", pihak = "Bu Rina", nominal = 400000, jenis = "keluar", kategori = "Upah Panen", createdAt = sekarang - 13 * sehari),
            TransaksiEntity(judul = "Jual TBS 0,9 ton", pihak = "RAM Pak Hasan", nominal = 2835000, jenis = "masuk", kategori = "Jual TBS", createdAt = sekarang - 12 * sehari),
            TransaksiEntity(judul = "Pupuk NPK 2 karung", pihak = "Toko Tani Makmur", nominal = 760000, jenis = "keluar", kategori = "Pupuk", createdAt = sekarang - 4 * sehari),
            TransaksiEntity(judul = "Upah pemanen", pihak = "Pak Udin", nominal = 900000, jenis = "keluar", kategori = "Upah Panen", createdAt = sekarang - sehari),
            TransaksiEntity(judul = "Jual TBS 1,2 ton", pihak = "PT Sawit Jaya", nominal = 3780000, jenis = "masuk", kategori = "Jual TBS", createdAt = sekarang - sehari + 1000)
        )
        for (item in contoh) {
            db.transaksiDao().insert(item)
        }
    }
}
