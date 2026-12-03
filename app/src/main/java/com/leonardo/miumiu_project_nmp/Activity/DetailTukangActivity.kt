package com.leonardo.miumiu_project_nmp.Activity

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.android.volley.Response
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.leonardo.miumiu_project_nmp.Adapter.PortofolioAdapter
import com.leonardo.miumiu_project_nmp.Adapter.UlasanAdapter
import com.leonardo.miumiu_project_nmp.Class.Pengguna
import com.leonardo.miumiu_project_nmp.Class.Portofolio
import com.leonardo.miumiu_project_nmp.Class.Tukang
import com.leonardo.miumiu_project_nmp.Class.Ulasan
import com.leonardo.miumiu_project_nmp.R
import com.leonardo.miumiu_project_nmp.databinding.ActivityDetailTukangBinding
import org.json.JSONObject

class DetailTukangActivity : AppCompatActivity() {
    private lateinit var binding: ActivityDetailTukangBinding
    private lateinit var tukang: Tukang
    private lateinit var user: Pengguna
    var listPortofolio: ArrayList<Portofolio> = ArrayList()
    var listUlasan: ArrayList<Ulasan> = ArrayList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        binding = ActivityDetailTukangBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        tukang = intent.getParcelableExtra("EXTRA_TUKANG")!!
        user = intent.getParcelableExtra("EXTRA_PENGGUNA")!!

        tampilkanDataTukang()
        ambilPortofolio()
        ambilUlasan()
        setupRecyclerView()
        setupButton()
    }

    private fun ambilPortofolio() {
        val url = "https://ubaya.fun/hybrid/160424077/nmp/ambil_portofolio.php"
        val q = Volley.newRequestQueue(this)
        val stringRequest = object : StringRequest(
            Method.POST, url,
            Response.Listener<String> {
                Log.d("apiresult", it)

                val obj = JSONObject(it)
                if (obj.getString("result") == "success") {
                    val data = obj.getJSONArray("data")
                    val sType = object : TypeToken<ArrayList<Portofolio>>() {}.type
                    listPortofolio = Gson().fromJson(data.toString(), sType)

                    Log.d("apiresult", listPortofolio.toString())
                    tampilkanPortofolio()
                }
            },
            Response.ErrorListener {
                Log.e("apiresult", it.message.toString())
                Toast.makeText(this, "Gagal mengambil data portofolio", Toast.LENGTH_SHORT).show()
            }
        ) {
            override fun getParams(): MutableMap<String, String> {
                return hashMapOf(
                    "id_profil_tukang" to tukang.id_tukang.toString()
                )
            }
        }
        q.add(stringRequest)
    }

    private fun ambilUlasan() {
        val url = "https://ubaya.fun/hybrid/160424077/nmp/ambil_ulasan.php"
        val q = Volley.newRequestQueue(this)
        val stringRequest = object : StringRequest(
            Method.POST, url,
            Response.Listener<String> {
                Log.d("apiresult", it)

                val obj = JSONObject(it)
                if (obj.getString("result") == "success") {
                    val data = obj.getJSONArray("data")
                    val sType = object : TypeToken<ArrayList<Ulasan>>() {}.type
                    listUlasan = Gson().fromJson(data.toString(), sType)

                    Log.d("apiresult", listUlasan.toString())
                    tampilkanUlasan()
                }
            },
            Response.ErrorListener {
                Log.e("apiresult", it.message.toString())
                Toast.makeText(this, "Gagal mengambil data ulasan", Toast.LENGTH_SHORT).show()
            }
        ) {
            override fun getParams(): MutableMap<String, String> {
                return hashMapOf(
                    "id_tukang" to tukang.id_pengguna.toString()
                )
            }
        }
        q.add(stringRequest)
    }

    private fun tampilkanDataTukang() {
        with(binding) {
            txtDetailTukangNama.text = tukang.nama
            txtDetailTukangKategori.text = tukang.nama_kategori
            txtDetailTukangBio.text = tukang.bio

            if (tukang.status_tersedia == 1) {
                txtDetailTukangStatus.text = "Tersedia"
                btnPesanTukang.isEnabled = true
            } else {
                txtDetailTukangStatus.text = "Tidak Tersedia"
                txtDetailTukangStatus.setTextColor(
                    ContextCompat.getColor(this@DetailTukangActivity, R.color.md_theme_error)
                )
                btnPesanTukang.isEnabled = false
            }

            txtDetailTukangRating.text = String.format("%.2f", tukang.rata_rata_rating)
            txtDetailTukangPengalaman.text = "${tukang.lama_pengalaman} Tahun"
            txtDetailTukangJarak.text = String.format("%.2f km", tukang.jarak_km)
            txtDetailTukangTarif.text = "Rp ${String.format("%,.0f", tukang.tarif_dasar)} / hari"
        }
    }

    private fun tampilkanPortofolio() {
        if (listPortofolio.isEmpty()) {
            binding.txtKosongPortofolio.visibility = View.VISIBLE
            binding.rvDetailPortofolio.visibility = View.GONE
        } else {
            binding.txtKosongPortofolio.visibility = View.GONE
            binding.rvDetailPortofolio.visibility = View.VISIBLE
            binding.rvDetailPortofolio.adapter = PortofolioAdapter(listPortofolio)
        }
    }

    private fun tampilkanUlasan() {
        if (listUlasan.isEmpty()) {
            binding.txtKosongUlasan.visibility = View.VISIBLE
            binding.rvDetailUlasan.visibility = View.GONE
        } else {
            binding.txtKosongUlasan.visibility = View.GONE
            binding.rvDetailUlasan.visibility = View.VISIBLE
            binding.rvDetailUlasan.adapter = UlasanAdapter(listUlasan)
        }
    }

    private fun setupRecyclerView() {
        binding.rvDetailPortofolio.layoutManager = LinearLayoutManager(this)
        binding.rvDetailUlasan.layoutManager = LinearLayoutManager(this)

        tampilkanPortofolio()
        tampilkanUlasan()
    }

    private fun setupButton() {
        binding.btnCekLokasiTukang.setOnClickListener {
            bukaGoogleMaps()
        }

        binding.btnPesanTukang.setOnClickListener {
            if (tukang.status_tersedia == 1) {
                val intent = Intent(this, BookingActivity::class.java)
                intent.putExtra("EXTRA_TUKANG", tukang)
                intent.putExtra("EXTRA_PENGGUNA", user)
                startActivity(intent)
            } else {
                Toast.makeText(
                    this,
                    "Tukang sedang tidak tersedia",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    private fun bukaGoogleMaps() {
        val uri = Uri.parse(tukang.alamat_url)

        val intent = Intent(Intent.ACTION_VIEW, uri)
        startActivity(intent)
    }
}