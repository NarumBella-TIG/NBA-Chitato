package com.example.nba_chitato.Transaksi

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.nba_chitato.Data.Model.TransaksiModel
import com.example.nba_chitato.R
import com.example.nba_chitato.databinding.ItemTransaksiBinding
import com.example.nba_chitato.formatRupiah
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import java.text.SimpleDateFormat
import java.util.Locale

class TransaksiAdapter(
    private val transaksi: List<TransaksiModel>,
    private val transaksiFragment: TransaksiFragment
) : RecyclerView.Adapter<TransaksiAdapter.TransaksiViewHolder>() {

    // created_at dari Supabase berformat 2026-12-09T10:21:33, tampil jadi "9 Des"
    private val formatAsal = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    private val formatTampil = SimpleDateFormat("d MMM", Locale("id", "ID"))

    inner class TransaksiViewHolder(val binding: ItemTransaksiBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TransaksiViewHolder {
        val binding = ItemTransaksiBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return TransaksiViewHolder(binding)
    }

    override fun onBindViewHolder(holder: TransaksiViewHolder, position: Int) {
        val data = transaksi[position]
        val context = holder.itemView.context

        // Foto pihak transaksi diambil dari URL dengan Glide
        val seed = data.pihak.replace(" ", "")
        Glide.with(context)
            .load("https://api.dicebear.com/9.x/notionists/png?backgroundColor=f1e9d8&seed=$seed")
            .into(holder.binding.imgFoto)

        holder.binding.textJudul.text = data.judul
        holder.binding.textKeterangan.text = tanggal(data.created_at) + " · " + data.pihak

        // Pemasukan hijau dengan tanda +, pengeluaran merah dengan tanda -
        if (data.jenis == "masuk") {
            holder.binding.textNominal.text = "+" + formatRupiah(data.nominal)
            holder.binding.textNominal.setTextColor(context.getColor(R.color.hijau_daun))
        } else {
            holder.binding.textNominal.text = "-" + formatRupiah(data.nominal)
            holder.binding.textNominal.setTextColor(context.getColor(R.color.merah_tbs))
        }

        // Ketuk item untuk mengubah transaksi
        holder.itemView.setOnClickListener {
            transaksiFragment.bukaFormUbah(data)
        }

        holder.binding.btnDelete.setOnClickListener {
            MaterialAlertDialogBuilder(holder.itemView.context)
                .setTitle("Hapus Transaksi")
                .setMessage("Yakin ingin menghapus \"" + data.judul + "\"?")
                .setPositiveButton("Ya") { dialog, _ ->
                    transaksiFragment.deleteTransaksi(data)
                    dialog.dismiss()
                }
                .setNegativeButton("Batal") { dialog, _ ->
                    dialog.dismiss()
                }
                .show()
        }
    }

    override fun getItemCount(): Int = transaksi.size

    private fun tanggal(createdAt: String?): String {
        if (createdAt == null || createdAt.length < 10) return ""
        val date = formatAsal.parse(createdAt.substring(0, 10)) ?: return ""
        return formatTampil.format(date)
    }
}
