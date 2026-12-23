package com.example.nba_chitato.Transaksi

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.DividerItemDecoration
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.nba_chitato.Data.Api.SupabaseApiClient
import com.example.nba_chitato.Data.Model.TransaksiModel
import com.example.nba_chitato.R
import com.example.nba_chitato.databinding.FragmentTransaksiBinding
import com.example.nba_chitato.usernameLogin
import kotlinx.coroutines.launch

class TransaksiFragment : Fragment() {
    private var _binding: FragmentTransaksiBinding? = null
    private val binding get() = _binding!!

    /** Variabel Adapter dan data **/
    private lateinit var adapter: TransaksiAdapter
    private val semuaTransaksi = mutableListOf<TransaksiModel>() // semua data dari Supabase
    private val transaksiTampil = mutableListOf<TransaksiModel>() // data setelah difilter Chip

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
        binding.btnJualTbs.setOnClickListener { bukaFormTambah(getString(R.string.kategori_jual_tbs)) }
        binding.btnPupuk.setOnClickListener { bukaFormTambah(getString(R.string.kategori_pupuk)) }
        binding.btnUpah.setOnClickListener { bukaFormTambah(getString(R.string.kategori_upah)) }
        binding.btnAlat.setOnClickListener { bukaFormTambah(getString(R.string.kategori_alat)) }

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
    }

    // Data diambil ulang setiap halaman tampil, termasuk setelah form ditutup
    override fun onResume() {
        super.onResume()
        fetchTransaksi()
    }

    private fun bukaFormTambah(kategori: String) {
        val intent = Intent(requireContext(), TransaksiFormActivity::class.java)
        intent.putExtra("kategori", kategori)
        startActivity(intent)
    }

    fun bukaFormUbah(transaksi: TransaksiModel) {
        val intent = Intent(requireContext(), TransaksiFormActivity::class.java)
        intent.putExtra("id", transaksi.id)
        intent.putExtra("kategori", transaksi.kategori)
        intent.putExtra("judul", transaksi.judul)
        intent.putExtra("pihak", transaksi.pihak)
        intent.putExtra("nominal", transaksi.nominal)
        startActivity(intent)
    }

    // READ: GET /transaksi?username=eq.<username>
    private fun fetchTransaksi() {
        lifecycleScope.launch {
            try {
                // Hanya transaksi milik akun yang sedang login
                val data = SupabaseApiClient.apiService.getTransaksi("eq." + usernameLogin(requireContext()))
                semuaTransaksi.clear()
                semuaTransaksi.addAll(data)
                terapkanFilter()
            } catch (e: Exception) {
                // Tidak perlu pesan kalau pengguna sudah pindah halaman saat data masih dimuat
                if (isResumed) {
                    Toast.makeText(requireContext(), "Gagal memuat transaksi dari server", Toast.LENGTH_SHORT).show()
                }
            }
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

    // DELETE: DELETE /transaksi?id=eq.<id>
    fun deleteTransaksi(transaksi: TransaksiModel) {
        lifecycleScope.launch {
            try {
                val response = SupabaseApiClient.apiService.hapusTransaksi("eq." + transaksi.id)
                if (response.isSuccessful) {
                    Toast.makeText(requireContext(), "Transaksi dihapus", Toast.LENGTH_SHORT).show()
                    fetchTransaksi()
                } else {
                    Toast.makeText(requireContext(), "Gagal menghapus (kode " + response.code() + ")", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(requireContext(), "Tidak bisa terhubung ke server", Toast.LENGTH_SHORT).show()
            }
        }
    }

    // Hapus binding saat view dihancurkan untuk mencegah memory leak
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
