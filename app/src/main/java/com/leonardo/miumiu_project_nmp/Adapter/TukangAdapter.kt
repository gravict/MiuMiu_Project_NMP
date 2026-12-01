package com.leonardo.miumiu_project_nmp.Adapter

import android.util.Log
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.android.volley.Request
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import com.leonardo.miumiu_project_nmp.Class.Tukang
import com.leonardo.miumiu_project_nmp.databinding.ItemTukangBinding
import kotlin.math.roundToLong

class TukangAdapter(val listTukang: ArrayList<Tukang>):
    RecyclerView.Adapter<TukangAdapter.TukangViewHolder>() {
    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): TukangViewHolder {
        var binding = ItemTukangBinding.inflate(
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
                cardTukang.isEnabled = false
            }
            txtItemTukangKategori.text = listTukang[position].nama_kategori
            txtItemTukangJarak.text = String.format("%.2f km",listTukang[position].jarak_km)
            txtItemTukangRating.text = String.format("%.2f", listTukang[position].rata_rata_rating)
            txtItemTukangPengalaman.text = listTukang[position].lama_pengalaman.toString() + " tahun pengalaman"
            txtItemTukangTarif.text = "Rp" + String.format("%,.0f", listTukang[position].tarif_dasar)        }
    }

    override fun getItemCount() = listTukang.size

    class TukangViewHolder(val binding: ItemTukangBinding)
        :RecyclerView.ViewHolder(binding.root)

}