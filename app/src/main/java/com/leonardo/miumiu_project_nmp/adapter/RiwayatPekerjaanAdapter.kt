package com.leonardo.miumiu_project_nmp.Adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.leonardo.miumiu_project_nmp.Class.Pesanan
import com.leonardo.miumiu_project_nmp.Class.Ulasan
import com.leonardo.miumiu_project_nmp.databinding.ItemRiwayatPekerjaanBinding
import java.text.SimpleDateFormat
import java.util.Locale

class RiwayatPekerjaanAdapter(
    val listRiwayat: ArrayList<Pesanan>,
    val listUlasan: ArrayList<Ulasan>
) : RecyclerView.Adapter<RiwayatPekerjaanAdapter.RiwayatViewHolder>() {

    class RiwayatViewHolder(val binding: ItemRiwayatPekerjaanBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RiwayatViewHolder {
        val binding = ItemRiwayatPekerjaanBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return RiwayatViewHolder(binding)
    }

    override fun onBindViewHolder(holder: RiwayatViewHolder, position: Int) {
        val pesanan = listRiwayat[position]

        with(holder.binding) {
            txtRiwayatNamaPelanggan.text = pesanan.nama_pelanggan
            txtRiwayatStatus.text = "Selesai"
            txtRiwayatKategori.text = "Kategori: ${pesanan.nama_kategori}"
            txtRiwayatTanggal.text = "Mulai: ${formatTanggal(pesanan.tanggal_mulai)}"
            txtRiwayatDurasi.text = "Durasi: ${pesanan.estimasi_durasi_hari} hari"
            txtRiwayatDeskripsi.text = pesanan.deskripsi_pekerjaan

            val metode = when (pesanan.metode_pembayaran) {
                "tunai" -> "Tunai"
                "transfer" -> "Transfer"
                else -> pesanan.metode_pembayaran
            }
            val statusBayar = when (pesanan.status_pembayaran) {
                "lunas", "selesai" -> "Lunas"
                "belum_bayar" -> "Belum Bayar"
                else -> pesanan.status_pembayaran
            }
            txtRiwayatPembayaran.text = "$metode ($statusBayar)"
            txtRiwayatTotalBiaya.text = "Rp ${String.format("%,.0f", pesanan.total_biaya)}"

            var ulasanCocok: Ulasan? = null
            for (ulasan in listUlasan) {
                if (ulasan.id_pesanan == pesanan.id) {
                    ulasanCocok = ulasan
                    break
                }
            }

            if (ulasanCocok != null) {
                layoutRiwayatUlasan.visibility = View.VISIBLE
                txtRiwayatBelumDiulas.visibility = View.GONE
                txtRiwayatRating.text = "${ulasanCocok.rating} / 5"
                txtRiwayatKomentar.text = ulasanCocok.komentar
            } else {
                layoutRiwayatUlasan.visibility = View.GONE
                txtRiwayatBelumDiulas.visibility = View.VISIBLE
            }
        }
    }

    override fun getItemCount(): Int {
        return listRiwayat.size
    }

    private fun formatTanggal(tanggal: String): String {
        return try {
            val formatDatabase = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            val formatTampilan = SimpleDateFormat("dd/MM/yyyy", Locale("id", "ID"))
            val hasil = formatDatabase.parse(tanggal)
            hasil?.let { formatTampilan.format(it) } ?: tanggal
        } catch (e: Exception) {
            tanggal
        }
    }
}
