package com.leonardo.miumiu_project_nmp.Adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.leonardo.miumiu_project_nmp.Class.Ulasan
import com.leonardo.miumiu_project_nmp.databinding.ItemUlasanBinding
import java.text.SimpleDateFormat
import java.util.Locale

class UlasanAdapter(val listUlasan: ArrayList<Ulasan>) :
    RecyclerView.Adapter<UlasanAdapter.UlasanViewHolder>() {

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): UlasanViewHolder {
        val binding = ItemUlasanBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )

        return UlasanViewHolder(binding)
    }

    override fun onBindViewHolder(
        holder: UlasanViewHolder,
        position: Int
    ) {
        with(holder.binding) {
            val ulasan = listUlasan[position]

            txtUlasanNamaPelanggan.text = ulasan.nama_pelanggan
            txtUlasanRating.text = ulasan.rating.toString() + " / 5"
            txtUlasanKomentar.text = ulasan.komentar
            txtUlasanDeskripsi.text = "Deskripsi pekerjaan: " + ulasan.deskripsi_pekerjaan
            val formatDatabase = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
            val formatTampilan = SimpleDateFormat("dd MMMM yyyy, HH:mm", Locale("id", "ID"))

            val tanggal = formatDatabase.parse(ulasan.dibuat_pada)
            txtUlasanDibuatPada.text = tanggal?.let {
                formatTampilan.format(it)
            } ?: ulasan.dibuat_pada
        }
    }

    override fun getItemCount() = listUlasan.size

    class UlasanViewHolder(val binding: ItemUlasanBinding) :
        RecyclerView.ViewHolder(binding.root)
}