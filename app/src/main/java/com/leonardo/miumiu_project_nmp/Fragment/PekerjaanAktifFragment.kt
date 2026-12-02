package com.leonardo.miumiu_project_nmp.Fragment

import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.os.BundleCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.android.volley.Request
import com.android.volley.Response
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.leonardo.miumiu_project_nmp.Activity.TambahLaporanHarianActivity
import com.leonardo.miumiu_project_nmp.Activity.TukangMainActivity
import com.leonardo.miumiu_project_nmp.Adapter.LaporanHarianAdapter
import com.leonardo.miumiu_project_nmp.Adapter.PesananMasukAdapter
import com.leonardo.miumiu_project_nmp.Class.Pengguna
import com.leonardo.miumiu_project_nmp.Class.Pesanan
import com.leonardo.miumiu_project_nmp.Class.Tukang
import com.leonardo.miumiu_project_nmp.R
import com.leonardo.miumiu_project_nmp.databinding.FragmentPekerjaanAktifBinding
import com.leonardo.miumiu_project_nmp.databinding.FragmentPesananMasukBinding
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Locale

class PekerjaanAktifFragment : Fragment() {
    private lateinit var binding: FragmentPekerjaanAktifBinding
    lateinit var pesananAktif: Pesanan
    lateinit var user: Pengguna
    lateinit var tukang: Tukang

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        arguments?.let {
            user = BundleCompat.getParcelable(
                it,
                "DATA_USER",
                Pengguna::class.java
            ) as Pengguna

            tukang = BundleCompat.getParcelable(
                it,
                "DATA_TUKANG",
                Tukang::class.java
            ) as Tukang
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentPekerjaanAktifBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        ambilPesananAktif()

        binding.btnTambahLaporanHarian.setOnClickListener {
            val intent = Intent(requireContext(), TambahLaporanHarianActivity::class.java)
            startActivity(intent)
        }
    }

    override fun onResume() {
        super.onResume()
        ambilPesananAktif()
    }

    fun ambilPesananAktif() {
        val q = Volley.newRequestQueue(activity)
        val url = "https://ubaya.fun/hybrid/160424077/nmp/ambil_pesanan.php"
        val stringRequest = object : StringRequest(
            Request.Method.POST,
            url,
            Response.Listener<String> {
                Log.d("apiresult", it)
                val obj = JSONObject(it)
                if (obj.getString("result") == "success") {
                    val data = obj.getJSONArray("data")
                    if (data.length() > 0) {
                        pesananAktif = Gson().fromJson(
                            data.getJSONObject(0).toString(),
                            Pesanan::class.java
                        )
                        tampilkanPesananAktif()
                    } else {
                        binding.cardKosongPekerjaanAktif.visibility = View.VISIBLE
                        binding.layoutKontenPekerjaanAktif.visibility = View.GONE
                    }
                }
            },
            Response.ErrorListener {
                Log.e("apiresult", it.message.toString())
                if (context != null) {
                    Toast.makeText(requireContext(), "Gagal mengambil data pesanan aktif", Toast.LENGTH_SHORT).show()
                }
            }
        ) {
            override fun getParams(): MutableMap<String, String> {
                val params = hashMapOf(
                    "id_tukang" to user.id.toString(),
                    "status_pesanan" to "in_progress"
                )
                return params
            }
        }

        q.add(stringRequest)
    }

    private fun tampilkanPesananAktif() {
        with(binding) {
            cardKosongPekerjaanAktif.visibility = View.GONE
            layoutKontenPekerjaanAktif.visibility = View.VISIBLE

            // Nama pelanggan dan status pesanan
            txtPekerjaanNamaPelanggan.text = pesananAktif.nama_pelanggan

            txtPekerjaanStatus.text = when (pesananAktif.status_pesanan) {
                "pending" -> "Menunggu Konfirmasi"
                "rejected" -> "Ditolak"
                "in_progress" -> "Sedang Dikerjakan"
                "waiting_approval" -> "Menunggu Persetujuan"
                "done" -> "Selesai"
                else -> "Status Tidak Diketahui"
            }

            // Kategori
            txtPekerjaanKategori.text = "Kategori: ${pesananAktif.nama_kategori}"

            // Tanggal mulai dan durasi
            txtPekerjaanTanggal.text = formatTanggal(pesananAktif.tanggal_mulai)

            txtPekerjaanDurasi.text = "${pesananAktif.estimasi_durasi_hari} Hari"

            // Alamat dan deskripsi
            txtPekerjaanAlamat.text = pesananAktif.alamat_kerja
            txtPekerjaanDeskripsi.text = pesananAktif.deskripsi_pekerjaan

            // Metode dan status pembayaran
            val metodeBayar = when (pesananAktif.metode_pembayaran) {
                "tunai" -> "Tunai"
                "transfer" -> "Transfer"
                else -> "Tidak diketahui"
            }

            val statusBayar = when (pesananAktif.status_pembayaran) {
                "belum_bayar" -> "Belum Bayar"
                "lunas" -> "Lunas"
                "selesai" -> "Selesai"
                else -> "Tidak diketahui"
            }

            txtPekerjaanPembayaran.text =
                "$metodeBayar ($statusBayar)"

            // Total biaya
            txtPekerjaanTotalBiaya.text = "Rp " + String.format("%,.0f", pesananAktif.total_biaya)

            // Progres pekerjaan
            val progres = pesananAktif.persentase_progres
            txtPekerjaanPersentase.text = "$progres%"
            pbPekerjaanProgres.progress = progres

            // Tombol konfirmasi pembayaran
            btnKonfirmasiLunas.visibility =
                if (pesananAktif.status_pembayaran == "lunas") {
                    View.VISIBLE
                } else {
                    View.GONE
                }

            // Update progres dan laporan hanya saat pekerjaan berlangsung
            val sedangDikerjakan = pesananAktif.status_pesanan == "in_progress"

            btnUpdateProgress.visibility =
                if (sedangDikerjakan) View.VISIBLE else View.GONE

            btnTambahLaporanHarian.visibility =
                if (sedangDikerjakan) View.VISIBLE else View.GONE
        }
    }

    fun updateList() {
        val lm = LinearLayoutManager(activity)
        with(binding.rvLaporanHarianTukang) {
            layoutManager = lm
            setHasFixedSize(true)
//            adapter = LaporanHarianAdapter(listPesananMasuk)
        }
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

    companion object {
        @JvmStatic
        fun newInstance(user: Pengguna, tukang: Tukang) =
            PekerjaanAktifFragment().apply {
                arguments = Bundle().apply {
                    putParcelable("DATA_USER", user)
                    putParcelable("DATA_TUKANG", tukang)
                }
            }
    }
}