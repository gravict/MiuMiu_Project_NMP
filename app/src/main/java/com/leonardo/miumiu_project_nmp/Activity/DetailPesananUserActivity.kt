package com.leonardo.miumiu_project_nmp.Activity

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.android.volley.Request
import com.android.volley.Response
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.leonardo.miumiu_project_nmp.Adapter.LaporanHarianAdapter
import com.leonardo.miumiu_project_nmp.Class.LaporanHarian
import com.leonardo.miumiu_project_nmp.Class.Pesanan
import com.leonardo.miumiu_project_nmp.Class.Tukang
import com.leonardo.miumiu_project_nmp.R
import com.leonardo.miumiu_project_nmp.databinding.ActivityDetailPesananUserBinding
import com.leonardo.miumiu_project_nmp.databinding.ActivityDetailTukangBinding
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Locale

class DetailPesananUserActivity : AppCompatActivity() {
    private lateinit var binding: ActivityDetailPesananUserBinding
    private lateinit var pesanan: Pesanan
    private var listLaporanHarian = ArrayList<LaporanHarian>()
    private var sudahAdaUlasan = false
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        binding = ActivityDetailPesananUserBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        pesanan = intent.getParcelableExtra("EXTRA_PESANAN")!!

        tampilkanDetailPesanan()
        ambilLaporanHarian()
        setupRecyclerView()
        setupSpinner()
        setupButton()
        cekUlasan()
    }

    fun setupButton() {
        binding.btnLunasiPesanan.setOnClickListener {
            lunasiPesanan()
        }
        binding.btnAccSelesai.setOnClickListener {
            selesaikanPesanan()
        }
        binding.btnKirimUlasan.setOnClickListener {
            kirimUlasan()
        }
        binding.btnLokasiKerja.setOnClickListener {
            val uri = Uri.parse(pesanan.alamat_kerja)

            val intent = Intent(Intent.ACTION_VIEW, uri)
            startActivity(intent)
        }
        binding.btnHubungiTukangWa.setOnClickListener {
            var nomor = ""
            for (ch in pesanan.no_hp_tukang) {
                if (ch in '0'..'9') {
                    nomor += ch
                }
            }
            if (nomor.startsWith("0")) {
                nomor = "62" + nomor.substring(1)
            }
            val pesan = Uri.encode("Halo, saya ingin menanyakan terkait pesanan saya")

            val intent = Intent(
                Intent.ACTION_VIEW,
                Uri.parse("https://wa.me/$nomor?text=$pesan")
            )

            startActivity(intent)
        }
        binding.fabRefreshDetailPesanan.setOnClickListener {
            ambilDetailPesananTerbaru()
            ambilLaporanHarian()
            cekUlasan()
        }
    }

    private fun ambilDetailPesananTerbaru() {
        val url = "https://ubaya.fun/hybrid/160424077/nmp/ambil_pesanan.php"
        val q = Volley.newRequestQueue(this)
        val stringRequest = object : StringRequest(
            Request.Method.POST,
            url,
            Response.Listener<String> {
                Log.d("apiresult", it)
                val obj = JSONObject(it)
                if (obj.getString("result") == "success") {
                    val data = obj.getJSONArray("data")
                    if (data.length() > 0) {
                        pesanan = Gson().fromJson(
                            data.getJSONObject(0).toString(),
                            Pesanan::class.java
                        )

                    }
                    tampilkanDetailPesanan()
                }
            },
                Response.ErrorListener {
                Log.e("apiresult", it.message.toString())
                Toast.makeText(this, "Gagal mengambil data pesanan terbaru", Toast.LENGTH_SHORT).show()
            }
        ) {
            override fun getParams(): MutableMap<String, String> {
                return hashMapOf(
                    "id_pelanggan" to pesanan.id_pelanggan.toString(),
                    "id_pesanan" to pesanan.id.toString(),
                )
            }
        }
        q.add(stringRequest)
    }

    fun setupSpinner() {
        val pilihanRating = arrayOf(
            "Pilih Rating",
            "⭐ 1 Bintang",
            "⭐⭐ 2 Bintang",
            "⭐⭐⭐ 3 Bintang",
            "⭐⭐⭐⭐ 4 Bintang",
            "⭐⭐⭐⭐⭐ 5 Bintang"
        )

        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            pilihanRating
        )

        adapter.setDropDownViewResource(
            android.R.layout.simple_spinner_dropdown_item
        )

        binding.spinnerRatingUlasan.adapter = adapter
    }
    private fun formatTanggal(tanggal: String): String {
        return try {
            val formatDatabase = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            val formatTampilan = SimpleDateFormat("dd MMMM yyyy", Locale("id", "ID"))

            val hasil = formatDatabase.parse(tanggal)
            hasil?.let { formatTampilan.format(it) } ?: tanggal
        } catch (e: Exception) {
            tanggal
        }
    }

    private fun tampilkanDetailPesanan() {
        with(binding) {
            txtDetailPesananNamaTukang.text = pesanan.nama_tukang
            txtDetailPesananKategori.text = pesanan.nama_kategori

            txtDetailPesananTanggal.text = formatTanggal(pesanan.tanggal_mulai)
            txtDetailPesananDurasi.text = "${pesanan.estimasi_durasi_hari} Hari"

            txtDetailPesananDeskripsi.text = pesanan.deskripsi_pekerjaan
            txtDetailPesananMetodeBayar.text =
                "${when (pesanan.metode_pembayaran) {
                    "tunai" -> "Tunai"
                    "transfer" -> "Transfer"
                    else -> "Metode Tidak Diketahui"
                }} ${when (pesanan.status_pembayaran) {
                    "selesai" -> "(Lunas)"
                    "lunas" -> "(Lunas)"
                    "belum_bayar" -> "(Belum Lunas)"
                    else -> "(Status Pembayaran Tidak Diketahui)"
                }}"

            txtDetailPesananTotalBiaya.text = "Rp ${String.format("%,.0f", pesanan.total_biaya)}"

            txtDetailPesananStatus.text = when (pesanan.status_pesanan) {
                "pending" -> "Menunggu Konfirmasi"
                "rejected" -> "Ditolak"
                "in_progress" -> "Sedang Dikerjakan"
                "waiting_approval" -> "Menunggu Persetujuan"
                "done" -> "Selesai"
                else -> "Status Tidak Diketahui"
            }

            txtDetailPesananPersentase.text = pesanan.persentase_progres.toString() + "%"
            pbDetailPesananProgres.progress = pesanan.persentase_progres

            // Tombol Lunasi selalu muncul jika belum dibayar
            btnLunasiPesanan.visibility =
                if (pesanan.status_pembayaran == "belum_bayar")
                    View.VISIBLE else View.GONE

            // Sembunyikan komponen terlebih dahulu
            btnAccSelesai.visibility = View.GONE
            btnAccSelesai.isEnabled = false

            txtInfoMenungguPelunasan.visibility = View.GONE
            txtInfoMenungguSelesai.visibility = View.GONE
            txtInfoStatus.visibility = View.GONE

            cardFormUlasan.visibility = View.GONE
            cardUlasanTerkirim.visibility = View.GONE

            when (pesanan.status_pesanan) {

                "pending" -> {
                    // Menunggu konfirmasi tukang
                    txtInfoStatus.visibility = View.VISIBLE
                    txtJudulLaporan.visibility = View.GONE
                    binding.txtKosongLaporanHarian.visibility = View.GONE
                    rvLaporanHarianUser.visibility = View.GONE
                    cardProgress.visibility = View.GONE
                    btnLunasiPesanan.visibility = View.GONE
                    cardFormUlasan.visibility = View.GONE
                    cardUlasanTerkirim.visibility = View.GONE
                }

                "rejected" -> {
                    // Pesanan ditolak
                    txtInfoStatus.visibility = View.VISIBLE
                    txtInfoStatus.text = "Mohon maaf. Pesanan anda ditolak."
                    rvLaporanHarianUser.visibility = View.GONE
                    cardProgress.visibility = View.GONE
                    btnLunasiPesanan.visibility = View.GONE
                    cardFormUlasan.visibility = View.GONE
                    cardUlasanTerkirim.visibility = View.GONE
                }

                "in_progress" -> {
                    txtInfoStatus.visibility = View.GONE
                }

                "waiting_approval" -> {
                    when (pesanan.status_pembayaran) {

                        "belum_bayar" -> {
                            txtInfoMenungguPelunasan.visibility = View.VISIBLE
                        }

                        "lunas" -> {
                            txtInfoMenungguSelesai.visibility = View.VISIBLE
                        }

                        "selesai" -> {
                            // Tukang sudah mengonfirmasi, pelanggan bisa ACC
                            btnAccSelesai.visibility = View.VISIBLE
                            btnAccSelesai.isEnabled = true
                        }
                    }
                }

                "done" -> {
                    // Pesanan selesai, pelanggan bisa memberikan ulasan
                    if (sudahAdaUlasan) {
                        cardFormUlasan.visibility = View.GONE
                        cardUlasanTerkirim.visibility = View.VISIBLE
                    } else {
                        cardFormUlasan.visibility = View.VISIBLE
                        cardUlasanTerkirim.visibility = View.GONE
                    }
                }
            }

        }
    }

    private fun lunasiPesanan() {
        val url = "https://ubaya.fun/hybrid/160424077/nmp/lunasi_pesanan.php"
        val q = Volley.newRequestQueue(this)
        val stringRequest = object : StringRequest(
            Request.Method.POST, url,
            { response ->
                try {
                    Log.d("apiresult", response)

                    val obj = JSONObject(response)

                    if (obj.getString("result") == "success") {
                        Toast.makeText(
                            this,
                            "Pembayaran berhasil dikonfirmasi",
                            Toast.LENGTH_SHORT
                        ).show()

                        // Perbarui status pembayaran pada objek pesanan
                        // dan tampilan
                        binding.txtDetailPesananMetodeBayar.text =
                            "${when (pesanan.metode_pembayaran) {
                                "tunai" -> "Tunai"
                                "transfer" -> "Transfer"
                                else -> "Metode Tidak Diketahui"
                            }} (Lunas)"

                        binding.btnLunasiPesanan.visibility = View.GONE
                        binding.txtInfoMenungguPelunasan.visibility = View.GONE
                        if (pesanan.status_pesanan == "waiting_approval"){
                            binding.txtInfoMenungguSelesai.visibility = View.VISIBLE
                        }
                    } else {
                        Toast.makeText(
                            this,
                            obj.optString("message", "Gagal memperbarui pembayaran"),
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                } catch (e: Exception) {
                    Log.e("apiresult", e.message.toString())
                }
            },
            { error ->
                Log.e("apiresult", error.message.toString())
                Toast.makeText(
                    this,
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

    private fun selesaikanPesanan() {
        val url = "https://ubaya.fun/hybrid/160424077/nmp/selesaikan_pesanan.php"
        val q = Volley.newRequestQueue(this)
        val stringRequest = object : StringRequest(
            Request.Method.POST, url,
            { response ->
                try {
                    Log.d("apiresult", response)

                    val obj = JSONObject(response)

                    if (obj.getString("result") == "success") {
                        Toast.makeText(
                            this,
                            "Pesanan berhasil diselesaikan",
                            Toast.LENGTH_SHORT
                        ).show()

                        binding.btnAccSelesai.visibility = View.GONE
                        binding.cardFormUlasan.visibility = View.VISIBLE
                        binding.cardUlasanTerkirim.visibility = View.GONE

                        binding.btnLunasiPesanan.visibility = View.GONE
                        binding.txtInfoMenungguPelunasan.visibility = View.GONE
                        binding.txtInfoMenungguSelesai.visibility = View.GONE

                        binding.txtDetailPesananStatus.text = "Selesai"
                    } else {
                        Toast.makeText(
                            this,
                            obj.optString("message", "Gagal menyelesaikan pesanan"),
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                } catch (e: Exception) {
                    Log.e("apiresult", e.message.toString())
                }
            },
            { error ->
                Log.e("apiresult", error.message.toString())
                Toast.makeText(
                    this,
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

    private fun cekUlasan() {
        val url = "https://ubaya.fun/hybrid/160424077/nmp/cek_ulasan.php"
        val q = Volley.newRequestQueue(this)
        val stringRequest = object : StringRequest(
            Request.Method.POST, url,
            { response ->
                try {
                    Log.d("apiresult", response)

                    val obj = JSONObject(response)

                    if (obj.getString("result") == "success") {
                        sudahAdaUlasan = obj.getBoolean("sudah_ada")

                        if (sudahAdaUlasan) {
                            val data = obj.getJSONObject("data")

                            binding.txtHasilUlasanRating.text =
                                "${data.getInt("rating")}"

                            binding.txtHasilUlasanKomentar.text = data.getString("komentar")
                            if (pesanan.status_pesanan == "done") {
                                binding.cardFormUlasan.visibility = View.GONE
                                binding.cardUlasanTerkirim.visibility = View.VISIBLE
                            }
                        } else {
                            if (pesanan.status_pesanan == "done") {
                                binding.cardFormUlasan.visibility = View.VISIBLE
                                binding.cardUlasanTerkirim.visibility = View.GONE
                            }
                        }
                    }
                } catch (e: Exception) {
                    Log.e("apiresult", e.message.toString())
                }
            },
            { error ->
                Log.e("apiresult", error.message.toString())
                Toast.makeText(
                    this,
                    "Gagal mengecek ulasan",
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

    private fun kirimUlasan() {
        val rating = binding.spinnerRatingUlasan.selectedItemPosition

        if (rating == 0) {
            Toast.makeText(this, "Silakan pilih rating", Toast.LENGTH_SHORT).show()
            return
        }

        val komentar = binding.etUlasanKomentar.text.toString().trim()

        if (komentar.isEmpty()) {
            binding.etUlasanKomentar.error = "Komentar tidak boleh kosong"
            return
        }

        val url = "https://ubaya.fun/hybrid/160424077/nmp/kirim_ulasan.php"
        val q = Volley.newRequestQueue(this)
        val stringRequest = object : StringRequest(
            Request.Method.POST, url,
            { response ->
                try {
                    Log.d("apiresult", response)

                    val obj = JSONObject(response)

                    if (obj.getString("result") == "success") {
                        Toast.makeText(
                            this,
                            "Ulasan berhasil dikirim",
                            Toast.LENGTH_SHORT
                        ).show()

                        binding.cardFormUlasan.visibility = View.GONE
                        binding.cardUlasanTerkirim.visibility = View.VISIBLE

                        binding.txtHasilUlasanRating.text = "$rating"
                        binding.txtHasilUlasanKomentar.text = komentar

                        sudahAdaUlasan = true
                    } else {
                        Toast.makeText(
                            this,
                            obj.optString("message", "Gagal mengirim ulasan"),
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                } catch (e: Exception) {
                    Log.e("apiresult", e.message.toString())
                }
            },
            { error ->
                Log.e("apiresult", error.message.toString())
                Toast.makeText(
                    this,
                    "Gagal menghubungi server",
                    Toast.LENGTH_SHORT
                ).show()
            }
        ) {
            override fun getParams(): MutableMap<String, String> {
                return hashMapOf(
                    "id_pesanan" to pesanan.id.toString(),
                    "id_pelanggan" to pesanan.id_pelanggan.toString(),
                    "id_tukang" to pesanan.id_tukang.toString(),
                    "rating" to rating.toString(),
                    "komentar" to komentar
                )
            }
        }
        q.add(stringRequest)
    }

    private fun setupRecyclerView() {
        binding.rvLaporanHarianUser.layoutManager = LinearLayoutManager(this)
        binding.rvLaporanHarianUser.setHasFixedSize(true)

        tampilkanLaporanHarian()
    }

    private fun tampilkanLaporanHarian() {
        if (pesanan.status_pesanan == "pending" ||
            pesanan.status_pesanan == "rejected"
        ) {
            binding.txtJudulLaporan.visibility = View.GONE
            binding.txtKosongLaporanHarian.visibility = View.GONE
            binding.rvLaporanHarianUser.visibility = View.GONE
            return
        }

        if (listLaporanHarian.isEmpty()) {
            binding.txtKosongLaporanHarian.visibility = View.VISIBLE
            binding.rvLaporanHarianUser.visibility = View.GONE
        } else {
            binding.txtKosongLaporanHarian.visibility = View.GONE
            binding.rvLaporanHarianUser.visibility = View.VISIBLE
            binding.rvLaporanHarianUser.adapter =
                LaporanHarianAdapter(listLaporanHarian)
        }
    }

    private fun ambilLaporanHarian() {
        val url = "https://ubaya.fun/hybrid/160424077/nmp/ambil_laporan_harian.php"
        val q = Volley.newRequestQueue(this)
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
                }
            },
            { error ->
                Log.e("apiresult", error.message.toString())
                Toast.makeText(
                    this,
                    "Gagal mengambil laporan harian",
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