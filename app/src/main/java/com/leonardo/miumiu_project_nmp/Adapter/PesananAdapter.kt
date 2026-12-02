package com.leonardo.miumiu_project_nmp.Adapter

import android.content.Intent
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.Paint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.leonardo.miumiu_project_nmp.Activity.DetailPesananUserActivity
import com.leonardo.miumiu_project_nmp.Activity.DetailTukangActivity
import com.leonardo.miumiu_project_nmp.Class.Pesanan
import com.leonardo.miumiu_project_nmp.Class.Tukang
import com.leonardo.miumiu_project_nmp.databinding.ItemPesananUserBinding
import com.leonardo.miumiu_project_nmp.databinding.ItemTukangBinding

class PesananAdapter(val listPesanan: ArrayList<Pesanan>):
    RecyclerView.Adapter<PesananAdapter.PesananViewHolder>() {
    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): PesananViewHolder {
        val binding = ItemPesananUserBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false)

        return PesananViewHolder(binding)
    }

    override fun onBindViewHolder(holder: PesananAdapter.PesananViewHolder, position: Int) {
        with(holder.binding) {

            val pesanan = listPesanan[position]

            txtItemPesananNamaTukang.text = pesanan.nama_tukang
            txtItemPesananKategori.text = pesanan.nama_kategori
            txtItemPesananStatus.text = when (pesanan.status_pesanan) {
                "pending" -> "Menunggu"
                "rejected" -> "Ditolak"
                "in_progress" -> "Sedang Dikerjakan"
                "waiting_approval" -> "Menunggu Persetujuan"
                "done" -> "Selesai"
                else -> pesanan.status_pesanan
            }
            val formatTanggal = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale("id", "ID"))
            val hasilTanggal = java.text.SimpleDateFormat("dd MMMM yyyy", java.util.Locale("id", "ID"))
            val tanggal = formatTanggal.parse(pesanan.tanggal_mulai)

            txtItemPesananTanggal.text = "Mulai: ${tanggal?.let { hasilTanggal.format(it) } ?: pesanan.tanggal_mulai}"
            txtItemPesananDeskripsi.text = pesanan.deskripsi_pekerjaan

            pbItemPesananProgres.progress = pesanan.persentase_progres
            txtItemPesananPersentase.text = "${pesanan.persentase_progres}%"

            val metode = when (pesanan.metode_pembayaran) {
                "tunai" -> "Tunai"
                "transfer" -> "Transfer"
                else -> pesanan.metode_pembayaran
            }
            val statusBayar = when (pesanan.status_pembayaran) {
                "belum_bayar" -> "Belum Bayar"
                "lunas", "selesai" -> "Lunas"
                else -> pesanan.status_pembayaran
            }
            txtItemPesananPembayaran.text = "$metode • $statusBayar"

            txtItemPesananTotalBiaya.text = "Rp " + String.format("%,.0f", pesanan.total_biaya)

            btnItemPesananDetail.setOnClickListener {
                val intent = Intent(holder.itemView.context, DetailPesananUserActivity::class.java)
                intent.putExtra("EXTRA_PESANAN", pesanan)
                holder.itemView.context.startActivity(intent)
            }
        }
    }

    override fun getItemCount() = listPesanan.size

    class PesananViewHolder(val binding: ItemPesananUserBinding)
        :RecyclerView.ViewHolder(binding.root)

}
