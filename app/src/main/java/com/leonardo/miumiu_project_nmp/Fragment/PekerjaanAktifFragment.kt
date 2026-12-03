package com.leonardo.miumiu_project_nmp.Fragment

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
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
import com.leonardo.miumiu_project_nmp.Class.LaporanHarian
import com.leonardo.miumiu_project_nmp.Class.Pengguna
import com.leonardo.miumiu_project_nmp.Class.Pesanan
import com.leonardo.miumiu_project_nmp.Class.Tukang
import com.leonardo.miumiu_project_nmp.databinding.FragmentPekerjaanAktifBinding
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class PekerjaanAktifFragment : Fragment() {
    private lateinit var binding: FragmentPekerjaanAktifBinding
    lateinit var pesananAktif: Pesanan
    lateinit var user: Pengguna
    lateinit var tukang: Tukang
    var listPersentase: ArrayList<Int> = ArrayList()
    var listLabelProgres: ArrayList<String> = ArrayList()
    var listLaporanHarian: ArrayList<LaporanHarian> = ArrayList()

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
            intent.putExtra("EXTRA_PESANAN", pesananAktif)
            startActivity(intent)
        }

        binding.btnUpdateProgress.setOnClickListener {
            cekDanUpdateProgress()
        }

        binding.btnKonfirmasiLunas.setOnClickListener {
            konfirmasiPembayaranLunas()
        }

        binding.btnLokasiKerja.setOnClickListener {
            val uri = Uri.parse(pesananAktif.alamat_kerja)

            val intent = Intent(Intent.ACTION_VIEW, uri)
            startActivity(intent)
        }

        binding.btnPekerjaanHubungiWa.setOnClickListener {
            var nomor = ""
            for (ch in pesananAktif.no_hp_pelanggan) {
                if (ch in '0'..'9') {
                    nomor += ch
                }
            }
            if (nomor.startsWith("0")) {
                nomor = "62" + nomor.substring(1)
            }
            val pesan = Uri.encode("Halo, saya ingin menanyakan terkait pesanan Anda")

            val intent = Intent(
                Intent.ACTION_VIEW,
                Uri.parse("https://wa.me/$nomor?text=$pesan")
            )

            startActivity(intent)
        }

        binding.fabRefreshPekerjaanAktif.setOnClickListener {
            ambilPesananAktif()
        }
    }

    override fun onResume() {
        super.onResume()
        if (activity is TukangMainActivity) {
            val mainActivity = activity as TukangMainActivity
            user = mainActivity.user
            tukang = mainActivity.tukang
        }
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

                        val formatDatabase = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                        val tanggalMulai = formatDatabase.parse(pesananAktif.tanggal_mulai)
                        val today = formatDatabase.parse(formatDatabase.format(Date()))

                        if (tanggalMulai != null && today != null && tanggalMulai.after(today)) {
                            with(binding) {
                                txtBelumMulai.visibility = View.VISIBLE
                                cardDeskripsiPekerjaan.isEnabled = false
                                btnLokasiKerja.isEnabled = true
                                btnKonfirmasiLunas.isEnabled = false
                                btnPekerjaanHubungiWa.isEnabled = true
                                cardProgress.visibility = View.GONE
                                linearLayoutLaporan.visibility = View.GONE
                                txtKosongLaporanTukang.visibility = View.GONE
                                rvLaporanHarianTukang.visibility = View.GONE
                            }
                        } else {
                            with(binding) {
                                txtBelumMulai.visibility = View.GONE
                                cardDeskripsiPekerjaan.isEnabled = true
                                btnLokasiKerja.isEnabled = true
                                btnKonfirmasiLunas.isEnabled = true
                                btnPekerjaanHubungiWa.isEnabled = true
                                cardProgress.visibility = View.VISIBLE
                                linearLayoutLaporan.visibility = View.VISIBLE
                                txtKosongLaporanTukang.visibility = View.VISIBLE
                                rvLaporanHarianTukang.visibility = View.VISIBLE
                            }
                        }

                        ambilLaporanHarian()
                        tampilkanPesananAktif()

                    } else {
                        binding.cardKosongPekerjaanAktif.visibility = View.VISIBLE
                        binding.layoutKontenPekerjaanAktif.visibility = View.GONE
                    }
                }
            },
            Response.ErrorListener {
                Log.e("apiresult", it.message.toString())
                Toast.makeText(activity, "Gagal mengambil data pesanan aktif", Toast.LENGTH_SHORT).show()
            }
        ) {
            override fun getParams(): MutableMap<String, String> {
                val params = hashMapOf(
                    "id_tukang" to user.id.toString(),
                    "status_pesanan" to "in_progress/waiting_approval"
                )
                return params
            }
        }

        q.add(stringRequest)
    }

    private fun ambilLaporanHarian() {
        val url = "https://ubaya.fun/hybrid/160424077/nmp/ambil_laporan_harian.php"
        val q = Volley.newRequestQueue(activity)
        val stringRequest = object : StringRequest(
            Request.Method.POST, url,
            { response ->
                Log.d("apiresult", response)

                val obj = JSONObject(response)

                if (obj.getString("result") == "success") {
                    val data = obj.getJSONArray("data")

                    val sType = object : TypeToken<ArrayList<LaporanHarian>>() {}.type
                    listLaporanHarian = Gson().fromJson(data.toString(), sType)

                    tampilkanLaporanHarian()
                    updateList()
                }
            },
            { error ->
                Log.e("apiresult", error.message.toString())
                Toast.makeText(
                    activity,
                    "Gagal mengambil laporan harian",
                    Toast.LENGTH_SHORT
                ).show()
            }
        ) {
            override fun getParams(): MutableMap<String, String> {

            return hashMapOf(
                "id_pesanan" to pesananAktif.id.toString()
            )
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

            txtPekerjaanPembayaran.text = "$metodeBayar ($statusBayar)"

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

            setupSpinnerProgres()
            spinnerPekerjaanProgres.isEnabled = sedangDikerjakan

            btnUpdateProgress.visibility = if (sedangDikerjakan) View.VISIBLE else View.GONE

            btnTambahLaporanHarian.visibility = if (sedangDikerjakan) View.VISIBLE else View.GONE
        }
    }

    fun setupSpinnerProgres() {
        listPersentase.clear()
        listLabelProgres.clear()

        for (nilai in 0..100 step 10) {
            if (nilai >= pesananAktif.persentase_progres) {
                listPersentase.add(nilai)
                if (nilai == 100) {
                    listLabelProgres.add("100% (Selesai)")
                } else {
                    listLabelProgres.add("$nilai%")
                }
            }
        }

        val adapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_spinner_item,
            listLabelProgres
        )
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerPekerjaanProgres.adapter = adapter
    }

    fun cekDanUpdateProgress() {
        val posisi = binding.spinnerPekerjaanProgres.selectedItemPosition
        val persentaseTerpilih = listPersentase[posisi]

        if (persentaseTerpilih <= pesananAktif.persentase_progres) {
            Toast.makeText(
                activity,
                "Pilih persentase progres lebih besar dari ${pesananAktif.persentase_progres}%",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        if (persentaseTerpilih == 100) {
            val builder = AlertDialog.Builder(requireContext())
            builder.setTitle("Konfirmasi Progres 100%?")
            builder.setMessage("Progres 100% akan mengubah status pekerjaan menjadi menunggu persetujuan pelanggan.")
            builder.setPositiveButton("Ya, Lanjutkan") { dialog, _ ->
                kirimUpdateProgress(persentaseTerpilih)
                dialog.dismiss()
            }
            builder.setNegativeButton("Batal") { dialog, _ ->
                dialog.dismiss()
            }
            builder.create().show()
        } else {
            kirimUpdateProgress(persentaseTerpilih)
        }
    }

    fun kirimUpdateProgress(persentaseBaru: Int) {
        val q = Volley.newRequestQueue(activity)
        val url = "https://ubaya.fun/hybrid/160424077/nmp/update_progress.php"
        val stringRequest = object : StringRequest(
            Request.Method.POST,
            url,
            Response.Listener<String> {
                Log.d("apiresult", it)
                val obj = JSONObject(it)
                if (obj.getString("result") == "success") {
                    val progresTerbaru = obj.getInt("persentase_progres")
                    val statusTerbaru = obj.getString("status_pesanan")

                    pesananAktif = Pesanan(
                        pesananAktif.id,
                        pesananAktif.id_pelanggan,
                        pesananAktif.id_tukang,
                        pesananAktif.id_kategori,
                        pesananAktif.tanggal_mulai,
                        pesananAktif.estimasi_durasi_hari,
                        pesananAktif.alamat_kerja,
                        pesananAktif.deskripsi_pekerjaan,
                        pesananAktif.total_biaya,
                        pesananAktif.metode_pembayaran,
                        pesananAktif.status_pembayaran,
                        progresTerbaru,
                        statusTerbaru,
                        pesananAktif.dibuat_pada,
                        user.nama,
                        pesananAktif.nama_pelanggan,
                        pesananAktif.nama_kategori,
                        user.no_hp,
                        pesananAktif.no_hp_pelanggan,
                        pesananAktif.jarak_km
                    )

                    Toast.makeText(
                        activity,
                        obj.getString("message"),
                        Toast.LENGTH_SHORT
                    ).show()
                    tampilkanPesananAktif()
                } else {
                    Toast.makeText(
                        activity,
                        obj.getString("message"),
                        Toast.LENGTH_SHORT
                    ).show()
                }
            },
            Response.ErrorListener {
                Log.e("apiresult", it.message.toString())
                Toast.makeText(
                    activity,
                    "Gagal memperbarui progres pekerjaan",
                    Toast.LENGTH_SHORT
                ).show()
            }
        ) {
            override fun getParams(): MutableMap<String, String> {
                val params = hashMapOf(
                    "id_pesanan" to pesananAktif.id.toString(),
                    "persentase_progres" to persentaseBaru.toString()
                )
                return params
            }
        }

        q.add(stringRequest)
    }

    fun konfirmasiPembayaranLunas() {
        val builder = AlertDialog.Builder(requireContext())
        builder.setTitle("Konfirmasi Pembayaran Lunas")
        builder.setMessage("Apakah pembayaran dari pelanggan sudah Anda terima?")
        builder.setPositiveButton("Ya, Sudah Lunas") { dialog, _ ->
            kirimKonfirmasiLunas()
            dialog.dismiss()
        }
        builder.setNegativeButton("Batal") { dialog, _ ->
            dialog.dismiss()
        }
        builder.create().show()
    }

    fun kirimKonfirmasiLunas() {
        val q = Volley.newRequestQueue(activity)
        val url = "https://ubaya.fun/hybrid/160424077/nmp/konfirmasi_lunas.php"
        val stringRequest = object : StringRequest(
            Request.Method.POST,
            url,
            Response.Listener<String> {
                Log.d("apiresult", it)
                val obj = JSONObject(it)
                if (obj.getString("result") == "success") {
                    pesananAktif = Pesanan(
                        pesananAktif.id,
                        pesananAktif.id_pelanggan,
                        pesananAktif.id_tukang,
                        pesananAktif.id_kategori,
                        pesananAktif.tanggal_mulai,
                        pesananAktif.estimasi_durasi_hari,
                        pesananAktif.alamat_kerja,
                        pesananAktif.deskripsi_pekerjaan,
                        pesananAktif.total_biaya,
                        pesananAktif.metode_pembayaran,
                        "selesai",
                        pesananAktif.persentase_progres,
                        pesananAktif.status_pesanan,
                        pesananAktif.dibuat_pada,
                        user.nama,
                        pesananAktif.nama_pelanggan,
                        pesananAktif.nama_kategori,
                        user.no_hp,
                        pesananAktif.no_hp_pelanggan,
                        pesananAktif.jarak_km
                    )

                    Toast.makeText(
                        activity,
                        obj.getString("message"),
                        Toast.LENGTH_SHORT
                    ).show()
                    tampilkanPesananAktif()
                } else {
                    Toast.makeText(
                        activity,
                        obj.getString("message"),
                        Toast.LENGTH_SHORT
                    ).show()
                }
            },
            Response.ErrorListener {
                Log.e("apiresult", it.message.toString())
                Toast.makeText(
                    activity,
                    "Gagal mengonfirmasi pembayaran",
                    Toast.LENGTH_SHORT
                ).show()
            }
        ) {
            override fun getParams(): MutableMap<String, String> {
                val params = hashMapOf(
                    "id_pesanan" to pesananAktif.id.toString()
                )
                return params
            }
        }

        q.add(stringRequest)
    }

    private fun tampilkanLaporanHarian() {
        if (listLaporanHarian.isEmpty()) {
            val formatDatabase = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            val tanggalMulai = formatDatabase.parse(pesananAktif.tanggal_mulai)
            val today = formatDatabase.parse(formatDatabase.format(Date()))

            if (tanggalMulai != null && today != null && tanggalMulai.after(today)) {
                with(binding) {
                    txtKosongLaporanTukang.visibility = View.GONE
                    binding.rvLaporanHarianTukang.visibility = View.GONE
                }
            } else {
                binding.txtKosongLaporanTukang.visibility = View.VISIBLE
                binding.rvLaporanHarianTukang.visibility = View.GONE
            }
        } else {
            binding.txtKosongLaporanTukang.visibility = View.GONE
            binding.rvLaporanHarianTukang.visibility = View.VISIBLE
            binding.rvLaporanHarianTukang.adapter = LaporanHarianAdapter(listLaporanHarian)
        }
    }

    fun updateList() {
        val lm = LinearLayoutManager(activity)
        with(binding.rvLaporanHarianTukang) {
            layoutManager = lm
            setHasFixedSize(true)
            adapter = LaporanHarianAdapter(listLaporanHarian)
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
