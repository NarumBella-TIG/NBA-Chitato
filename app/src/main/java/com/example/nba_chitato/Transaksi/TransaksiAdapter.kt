package com.example.nba_chitato.Transaksi

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.nba_chitato.Data.Entity.TransaksiEntity
import com.example.nba_chitato.R
import com.example.nba_chitato.databinding.ItemTransaksiBinding
import com.example.nba_chitato.formatRupiah
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class TransaksiAdapter(
    private val transaksi: List<TransaksiEntity>,
    private val transaksiFragment: TransaksiFragment
) : RecyclerView.Adapter<TransaksiAdapter.TransaksiViewHolder>() {

    private val formatTanggal = SimpleDateFormat("d MMM", Locale("id", "ID"))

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
        holder.binding.textKeterangan.text = formatTanggal.format(Date(data.createdAt)) + " · " + data.pihak

        // Pemasukan hijau dengan tanda +, pengeluaran merah dengan tanda -
        if (data.jenis == "masuk") {
            holder.binding.textNominal.text = "+" + formatRupiah(data.nominal)
            holder.binding.textNominal.setTextColor(context.getColor(R.color.hijau_daun))
        } else {
            holder.binding.textNominal.text = "-" + formatRupiah(data.nominal)
            holder.binding.textNominal.setTextColor(context.getColor(R.color.merah_tbs))
        }

        holder.itemView.setOnClickListener {
            Snackbar.make(holder.itemView, data.judul + " (" + data.kategori + ")", Snackbar.LENGTH_SHORT).show()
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
}
