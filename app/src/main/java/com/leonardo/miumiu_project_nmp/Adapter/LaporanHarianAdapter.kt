package com.leonardo.miumiu_project_nmp.Adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.squareup.picasso.Picasso
import com.leonardo.miumiu_project_nmp.Class.LaporanHarian
import com.leonardo.miumiu_project_nmp.databinding.ItemLaporanHarianBinding
import java.text.SimpleDateFormat
import java.util.Locale

class LaporanHarianAdapter(val listLaporanHarian: ArrayList<LaporanHarian>) :
    RecyclerView.Adapter<LaporanHarianAdapter.LaporanHarianViewHolder>() {

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): LaporanHarianViewHolder {
        val binding = ItemLaporanHarianBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )

        return LaporanHarianViewHolder(binding)
    }

    override fun onBindViewHolder(
        holder: LaporanHarianViewHolder,
        position: Int
    ) {
        with(holder.binding) {
            val laporan = listLaporanHarian[position]

            val formatDatabase = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            val formatTampilan = SimpleDateFormat("dd MMMM yyyy", Locale("id", "ID"))

            val tanggal = formatDatabase.parse(laporan.tanggal_laporan)
            txtLaporanTanggal.text = tanggal?.let {
                formatTampilan.format(it)
            } ?: laporan.tanggal_laporan
            txtLaporanDeskripsi.text = laporan.deskripsi

            val url = "https://ubaya.fun/hybrid/160424077/nmp/images/laporan/"
            val builder = Picasso.Builder(holder.itemView.context)
            builder.listener { picasso, uri, exception ->
                exception.printStackTrace()
            }

            builder.build().load(url + laporan.foto_progres_url)
                .placeholder(android.R.drawable.ic_menu_gallery)
                .error(android.R.drawable.ic_menu_report_image)
                .into(imgLaporanFoto)
        }
    }

    override fun getItemCount() = listLaporanHarian.size

    class LaporanHarianViewHolder(val binding: ItemLaporanHarianBinding) :
        RecyclerView.ViewHolder(binding.root)
}