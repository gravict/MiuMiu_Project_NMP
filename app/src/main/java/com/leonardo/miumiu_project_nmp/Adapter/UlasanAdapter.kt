package com.leonardo.miumiu_project_nmp.Adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.leonardo.miumiu_project_nmp.Class.Ulasan
import com.leonardo.miumiu_project_nmp.databinding.ItemUlasanBinding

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
            txtUlasanDibuatPada.text = ulasan.dibuat_pada.toString()
        }
    }

    override fun getItemCount() = listUlasan.size

    class UlasanViewHolder(val binding: ItemUlasanBinding) :
        RecyclerView.ViewHolder(binding.root)
}