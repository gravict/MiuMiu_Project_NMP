package com.leonardo.miumiu_project_nmp.Adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.leonardo.miumiu_project_nmp.Class.Pesanan
import com.leonardo.miumiu_project_nmp.databinding.ItemPesananMasukBinding
import java.text.DecimalFormat
import java.text.SimpleDateFormat
import java.util.Locale

class PesananMasukAdapter(private val listPesanan: ArrayList<Pesanan>) :
    RecyclerView.Adapter<PesananMasukAdapter.ViewHolder>() {

    class ViewHolder(val binding: ItemPesananMasukBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemPesananMasukBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val pesanan = listPesanan[position]

        with(holder.binding) {
            txtItemPesananMasukNamaPelanggan.text = pesanan.nama_pelanggan

            txtItemPesananMasukStatus.text = when (pesanan.status_pesanan) {
                "pending" -> "Menunggu Konfirmasi"
                "rejected" -> "Ditolak"
                "in_progress" -> "Sedang Dikerjakan"
                "waiting_approval" -> "Menunggu Persetujuan"
                "done" -> "Selesai"
                else -> "Status Tidak Diketahui"
            }

            txtItemPesananMasukTanggal.text = "Mulai: ${formatTanggal(pesanan.tanggal_mulai)}"

            txtItemPesananMasukDurasi.text = "Estimasi: ${pesanan.estimasi_durasi_hari} Hari"

            txtItemPesananMasukAlamat.text = pesanan.alamat_kerja

            txtItemPesananMasukDeskripsi.text = pesanan.deskripsi_pekerjaan

            txtItemPesananMasukMetodeBayar.text =
                "Metode: ${when (pesanan.metode_pembayaran) {
                    "tunai" -> "Tunai"
                    "transfer" -> "Transfer"
                    else -> "Tidak diketahui"
                }}"

            txtItemPesananMasukTotalBiaya.text = "Rp " + String.format("%,.0f", pesanan.total_biaya)

            if (pesanan.status_pesanan == "pending") {
                btnTerimaPesanan.visibility = View.VISIBLE
                btnTolakPesanan.visibility = View.VISIBLE
            } else {
                btnTerimaPesanan.visibility = View.GONE
                btnTolakPesanan.visibility = View.GONE
            }

            btnTerimaPesanan.setOnClickListener {
//                onTerima(pesanan)
            }

            btnTolakPesanan.setOnClickListener {
//                onTolak(pesanan)
            }
        }
    }

    override fun getItemCount(): Int {
        return listPesanan.size
    }

    private fun formatTanggal(tanggal: String): String {
        return try {
            val formatDatabase =
                SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

            val formatTampilan =
                SimpleDateFormat("dd/MM/yyyy", Locale("id", "ID"))

            val hasil = formatDatabase.parse(tanggal)
            hasil?.let { formatTampilan.format(it) } ?: tanggal
        } catch (e: Exception) {
            tanggal
        }
    }
}