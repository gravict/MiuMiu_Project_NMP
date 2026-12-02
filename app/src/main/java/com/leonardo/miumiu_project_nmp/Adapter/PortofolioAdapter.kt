package com.leonardo.miumiu_project_nmp.Adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.squareup.picasso.Picasso
import com.leonardo.miumiu_project_nmp.Class.Portofolio
import com.leonardo.miumiu_project_nmp.databinding.ItemPortofolioBinding
import java.text.SimpleDateFormat
import java.util.Locale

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
            val formatDatabase = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
            val formatTampilan = SimpleDateFormat("dd MMMM yyyy, HH:mm", Locale("id", "ID"))

            val tanggal = formatDatabase.parse(portofolio.dibuat_pada)
            txtPortofolioDibuatPada.text = "Dibuat pada: " + (tanggal?.let {
                formatTampilan.format(it)
            } ?: portofolio.dibuat_pada)

            val url = "https://ubaya.fun/hybrid/160424077/nmp/images/portofolio/"
            val builder = Picasso.Builder(holder.itemView.context)
            builder.listener { picasso, uri, exception ->
                exception.printStackTrace()
            }
            builder.build().load(url + portofolio.foto_sebelum_url)
                .into(imgPortofolioSebelum)
            builder.build().load(url + portofolio.foto_sesudah_url)
                .into(imgPortofolioSesudah)
        }
    }

    override fun getItemCount() = listPortofolio.size

    class PortofolioViewHolder(val binding: ItemPortofolioBinding) :
        RecyclerView.ViewHolder(binding.root)
}
