package com.example.nba_chitato.Harga

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.SimpleAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.nba_chitato.Data.Api.SupabaseApiClient
import com.example.nba_chitato.Data.Model.HargaPupukModel
import com.example.nba_chitato.R
import com.example.nba_chitato.databinding.FragmentHargaBinding
import com.example.nba_chitato.formatRupiah
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.launch

class HargaFragment : Fragment() {
    private var _binding: FragmentHargaBinding? = null
    private val binding get() = _binding!!

    // Data harga pupuk dari tabel harga_pupuk di Supabase
    private val daftarPupuk = mutableListOf<HargaPupukModel>()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _binding = FragmentHargaBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        (requireActivity() as AppCompatActivity).setSupportActionBar(binding.toolbar)
        (requireActivity() as AppCompatActivity).supportActionBar?.apply {
            title = "Harga TBS dan Pupuk"
        }

        // Harga TBS per kg diambil dari integers.xml, sama dengan yang dipakai Kalkulator
        val hargaTbs = resources.getInteger(R.integer.harga_tbs_per_kg).toLong()
        binding.textHargaTbs.text = formatRupiah(hargaTbs) + " / kg"
        binding.btnHitungTbs.setOnClickListener {
            startActivity(Intent(requireContext(), KalkulatorActivity::class.java))
        }

        // FAB untuk menambah harga pupuk baru
        binding.fabTambahPupuk.setOnClickListener {
            startActivity(Intent(requireContext(), HargaPupukFormActivity::class.java))
        }

        // Ketuk item: buka form ubah
        binding.listHargaPupuk.setOnItemClickListener { _, _, position, _ ->
            val pupuk = daftarPupuk[position]
            val intent = Intent(requireContext(), HargaPupukFormActivity::class.java)
            intent.putExtra("id", pupuk.id)
            intent.putExtra("nama", pupuk.nama)
            intent.putExtra("harga", pupuk.harga)
            intent.putExtra("satuan", pupuk.satuan)
            startActivity(intent)
        }

        // Tekan lama item: hapus
        binding.listHargaPupuk.setOnItemLongClickListener { _, _, position, _ ->
            val pupuk = daftarPupuk[position]
            MaterialAlertDialogBuilder(requireContext())
                .setTitle("Hapus Harga Pupuk")
                .setMessage("Yakin ingin menghapus harga " + pupuk.nama + "?")
                .setPositiveButton("Ya") { dialog, _ ->
                    deletePupuk(pupuk)
                    dialog.dismiss()
                }
                .setNegativeButton("Batal") { dialog, _ ->
                    dialog.dismiss()
                }
                .show()
            true
        }
    }

    // Data diambil ulang setiap halaman tampil, termasuk setelah form ditutup
    override fun onResume() {
        super.onResume()
        fetchPupuk()
    }

    // READ: GET /harga_pupuk
    private fun fetchPupuk() {
        lifecycleScope.launch {
            try {
                val data = SupabaseApiClient.apiService.getHargaPupuk()
                daftarPupuk.clear()
                daftarPupuk.addAll(data)
                tampilkan()
            } catch (e: Exception) {
                // Tidak perlu pesan kalau pengguna sudah pindah halaman saat data masih dimuat
                if (isResumed) {
                    Toast.makeText(requireContext(), "Gagal memuat harga pupuk dari server", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun tampilkan() {
        // ListView dengan SimpleAdapter dan layout bawaan simple_list_item_2
        val isi = daftarPupuk.map {
            mapOf("title" to it.nama, "desc" to formatRupiah(it.harga) + " " + it.satuan)
        }
        val adapter = SimpleAdapter(
            requireContext(),
            isi,
            android.R.layout.simple_list_item_2,
            arrayOf("title", "desc"),
            intArrayOf(android.R.id.text1, android.R.id.text2)
        )
        binding.listHargaPupuk.adapter = adapter
    }

    // DELETE: DELETE /harga_pupuk?id=eq.<id>
    private fun deletePupuk(pupuk: HargaPupukModel) {
        lifecycleScope.launch {
            try {
                val response = SupabaseApiClient.apiService.hapusHargaPupuk("eq." + pupuk.id)
                if (response.isSuccessful) {
                    Toast.makeText(requireContext(), "Harga " + pupuk.nama + " dihapus", Toast.LENGTH_SHORT).show()
                    fetchPupuk()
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
