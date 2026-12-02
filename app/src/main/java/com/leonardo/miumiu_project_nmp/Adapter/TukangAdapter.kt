package com.leonardo.miumiu_project_nmp.Adapter

import android.content.Intent
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.Paint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.color.MaterialColors
import com.leonardo.miumiu_project_nmp.Activity.DetailTukangActivity
import com.leonardo.miumiu_project_nmp.Activity.UserMainActivity
import com.leonardo.miumiu_project_nmp.Class.Pengguna
import com.leonardo.miumiu_project_nmp.Class.Tukang
import com.leonardo.miumiu_project_nmp.R
import com.leonardo.miumiu_project_nmp.databinding.ItemTukangBinding

class TukangAdapter(val listTukang: ArrayList<Tukang>, val user: Pengguna):
    RecyclerView.Adapter<TukangAdapter.TukangViewHolder>() {
    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): TukangViewHolder {
        val binding = ItemTukangBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false)

        return TukangViewHolder(binding)
    }

    override fun onBindViewHolder(holder: TukangAdapter.TukangViewHolder, position: Int) {
        with(holder.binding) {
            txtItemTukangNama.text = listTukang[position].nama
            if (listTukang[position].status_tersedia == 1) {
                txtItemTukangStatus.text = "Tersedia"
                cardTukang.isEnabled = true
            } else {
                txtItemTukangStatus.text = "Tidak Tersedia"
                txtItemTukangStatus.setTextColor(
                    ContextCompat.getColor(holder.itemView.context, R.color.md_theme_error)
                )
                cardTukang.isEnabled = true
            }
            txtItemTukangKategori.text = listTukang[position].nama_kategori
            txtItemTukangJarak.text = String.format("%.2f km", listTukang[position].jarak_km)
            txtItemTukangRating.text = String.format("%.2f", listTukang[position].rata_rata_rating)
            txtItemTukangPengalaman.text = listTukang[position].lama_pengalaman.toString() + " tahun pengalaman"
            txtItemTukangTarif.text = "Rp" + String.format("%,.0f", listTukang[position].tarif_dasar)

            btnItemTukangDetail.setOnClickListener {
                val intent = Intent(holder.itemView.context, DetailTukangActivity::class.java)
                intent.putExtra("EXTRA_TUKANG", listTukang[position])
                intent.putExtra("EXTRA_PENGGUNA", user)
                holder.itemView.context.startActivity(intent)
            }
        }
    }

    override fun getItemCount() = listTukang.size

    class TukangViewHolder(val binding: ItemTukangBinding)
        :RecyclerView.ViewHolder(binding.root)

}
