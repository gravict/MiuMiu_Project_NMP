package com.leonardo.miumiu_project_nmp.Adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.squareup.picasso.Picasso
import com.leonardo.miumiu_project_nmp.Class.Portofolio
import com.leonardo.miumiu_project_nmp.databinding.ItemPortofolioBinding

class PortofolioAdapter(val listPortofolio: ArrayList<Portofolio>) :
    RecyclerView.Adapter<PortofolioAdapter.PortofolioViewHolder>() {

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): PortofolioViewHolder {
        val binding = ItemPortofolioBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )

        return PortofolioViewHolder(binding)
    }

    override fun onBindViewHolder(
        holder: PortofolioViewHolder,
        position: Int
    ) {
        with(holder.binding) {
            val portofolio = listPortofolio[position]

            txtPortofolioJudul.text = portofolio.judul
            txtPortofolioDeskripsi.text = portofolio.deskripsi
            txtPortofolioDurasi.text = portofolio.durasi_hari.toString() + " hari"
            txtPortofolioBiaya.text = "Rp " + String.format("%,.0f", portofolio.estimasi_biaya)
            txtPortofolioDibuatPada.text = "Dibuat pada: " + portofolio.dibuat_pada.toString()

            val builder = Picasso.Builder(holder.itemView.context)
            builder.listener { picasso, uri, exception ->
                exception.printStackTrace()
            }
            builder.build().load(portofolio.foto_sebelum_url)
                .into(imgPortofolioSebelum)
            builder.build().load(portofolio.foto_sesudah_url)
                .into(imgPortofolioSesudah)
        }
    }

    override fun getItemCount() = listPortofolio.size

    class PortofolioViewHolder(val binding: ItemPortofolioBinding) :
        RecyclerView.ViewHolder(binding.root)
}
