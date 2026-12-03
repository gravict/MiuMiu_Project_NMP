package com.leonardo.miumiu_project_nmp.Adapter

import android.app.AlertDialog
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Switch
import android.widget.TextView
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import com.android.volley.Response
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import com.google.android.material.card.MaterialCardView
import com.google.android.material.materialswitch.MaterialSwitch
import com.leonardo.miumiu_project_nmp.Activity.TukangMainActivity
import com.leonardo.miumiu_project_nmp.Class.Pesanan
import com.leonardo.miumiu_project_nmp.databinding.ItemPesananMasukBinding
import org.json.JSONObject
import java.text.DecimalFormat
import java.text.SimpleDateFormat
import java.util.Locale

class PesananMasukAdapter(private val listPesanan: ArrayList<Pesanan>,
                          val recyclerView: RecyclerView,
                          val txtKosongPesananMasuk: TextView,
                          val switchStatus: MaterialSwitch,
                          val txtStatus: TextView,
                          val card: MaterialCardView) :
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

            txtItemPesananMasukJarak.text = String.format("%.2f km dari lokasi Anda", pesanan.jarak_km)

            txtItemPesananMasukTanggal.text = "Mulai: ${formatTanggal(pesanan.tanggal_mulai)}"

            txtItemPesananMasukDurasi.text = "Estimasi: ${pesanan.estimasi_durasi_hari} Hari"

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
                val q = Volley.newRequestQueue(holder.itemView.context)
                val url = "https://ubaya.fun/hybrid/160424077/nmp/terima_pesanan.php"
                val stringRequest = object : StringRequest(
                    Method.POST, url,
                    Response.Listener<String> {
                        Log.d("apiresult", it)

                        val obj = JSONObject(it)

                        if (obj.getString("result") == "success") {
                            Toast.makeText(
                                holder.itemView.context,
                                "Pesanan berhasil diterima",
                                Toast.LENGTH_SHORT
                            ).show()

                            listPesanan.clear()

                            recyclerView.adapter = PesananMasukAdapter(
                                listPesanan,
                                recyclerView,
                                txtKosongPesananMasuk,
                                switchStatus,
                                txtStatus,
                                card
                            )

                            if (listPesanan.isEmpty()) {
                                switchStatus.isEnabled = false
                                switchStatus.isChecked = false
                                txtStatus.text = "Tidak menerima pesanan baru"
                                txtKosongPesananMasuk.visibility = View.VISIBLE
                                txtKosongPesananMasuk.text = "Anda sudah memiliki pesanan aktif."
                                recyclerView.visibility = View.GONE
                                card.visibility = View.GONE
                            }

                        } else {
                            Toast.makeText(
                                holder.itemView.context,
                                obj.getString("message"),
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    },
                    Response.ErrorListener {
                        Log.e("apiresult", it.message.toString())
                        Toast.makeText(
                            holder.itemView.context,
                            "Gagal menghubungi server",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                ) {
                    override fun getParams(): MutableMap<String, String> {
                        return hashMapOf(
                            "id_pesanan" to pesanan.id.toString(),
                            "id_tukang" to pesanan.id_tukang.toString()
                        )
                    }
                }

                q.add(stringRequest)
            }

            btnTolakPesanan.setOnClickListener {
                val q = Volley.newRequestQueue(holder.itemView.context)
                val url = "https://ubaya.fun/hybrid/160424077/nmp/tolak_pesanan.php"
                val stringRequest = object : StringRequest(
                    Method.POST, url,
                    Response.Listener<String> {
                        Log.d("apiresult", it)

                        val obj = JSONObject(it)

                        if (obj.getString("result") == "success") {
                            Toast.makeText(
                                holder.itemView.context,
                                "Pesanan berhasil ditolak",
                                Toast.LENGTH_SHORT
                            ).show()

                            listPesanan.removeAt(holder.adapterPosition)
                            recyclerView.adapter = PesananMasukAdapter(
                                listPesanan,
                                recyclerView,
                                txtKosongPesananMasuk,
                                switchStatus,
                                txtStatus,
                                card
                            )

                            if (listPesanan.isEmpty()) {
                                txtKosongPesananMasuk.visibility = View.VISIBLE
                                recyclerView.visibility = View.GONE
                                card.visibility = View.GONE
                            }

                        } else {
                            Toast.makeText(
                                holder.itemView.context,
                                obj.getString("message"),
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    },
                    Response.ErrorListener {
                        Log.e("apiresult", it.message.toString())
                        Toast.makeText(
                            holder.itemView.context,
                            "Gagal menghubungi server",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                ) {
                    override fun getParams(): MutableMap<String, String> {
                        return hashMapOf(
                            "id_pesanan" to pesanan.id.toString()
                        )
                    }
                }

                q.add(stringRequest)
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