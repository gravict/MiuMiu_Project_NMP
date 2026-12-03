package com.leonardo.miumiu_project_nmp.Activity

import android.R
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.leonardo.miumiu_project_nmp.databinding.ActivityRegisterTukangBinding
import com.android.volley.Request
import com.android.volley.Response
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import com.leonardo.miumiu_project_nmp.Class.Pengguna
import com.leonardo.miumiu_project_nmp.activity.LoginActivity
import com.leonardo.miumiu_project_nmp.Activity.TukangMainActivity
import com.leonardo.miumiu_project_nmp.helper.ValidasiHelper
import org.json.JSONObject

class RegisterTukangActivity : AppCompatActivity() {
    private lateinit var binding: ActivityRegisterTukangBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityRegisterTukangBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val listKategori = ArrayList<String>()
        val listIdKategori = ArrayList<String>()

        val q = Volley.newRequestQueue(this)
        val url = "https://ubaya.fun/hybrid/160424077/nmp/ambil_kategori.php"

        val stringRequest = StringRequest(
            Request.Method.GET, url,
            {
                val obj = JSONObject(it)
                val arr = obj.getJSONArray("data")

                for (i in 0 until arr.length()) {
                    val kategori = arr.getJSONObject(i)
                    listIdKategori.add(kategori.getString("id"))
                    listKategori.add(kategori.getString("nama_kategori"))
                }

                val adapter = ArrayAdapter(this, R.layout.simple_spinner_item, listKategori)
                adapter.setDropDownViewResource(R.layout.simple_spinner_dropdown_item)
                binding.spinnerRegTukangKategori.adapter = adapter
            },
            {
                Toast.makeText(this, "Gagal mengambil kategori", Toast.LENGTH_SHORT).show()
            }
        )
        q.add(stringRequest)


        binding.btnToLoginFromTukang.setOnClickListener {
            val intent = Intent(this, LoginActivity::class.java)
            startActivity(intent)
            finish()
        }

        binding.btnRegisterTukang.setOnClickListener {
            val nama = binding.etRegTukangNama.text.toString().trim()
            val email = binding.etRegTukangEmail.text.toString().trim()
            val noHp = binding.etRegTukangNoHp.text.toString().trim()
            val password = binding.etRegTukangPassword.text.toString()
            val alamatUrl = binding.etRegTukangAlamatUrl.text.toString().trim()
            val bio = binding.etRegTukangBio.text.toString().trim()
            val pengalaman = binding.etRegTukangPengalaman.text.toString().trim()
            val tarif = binding.etRegTukangTarif.text.toString().trim()

            if (nama.isEmpty() || email.isEmpty() || noHp.isEmpty() || password.isEmpty() ||
                alamatUrl.isEmpty() || bio.isEmpty() || pengalaman.isEmpty() || tarif.isEmpty()
            ) {
                Toast.makeText(this, "Semua data wajib diisi", Toast.LENGTH_SHORT).show()
            } else if (!ValidasiHelper.isEmailValid(email)) {
                Toast.makeText(this, "Format email tidak valid", Toast.LENGTH_SHORT).show()
            } else if (!ValidasiHelper.isLinkGoogleMaps(alamatUrl)) {
                Toast.makeText(
                    this,
                    "Alamat harus berupa link Google Maps (contoh: https://maps.app.goo.gl/...)",
                    Toast.LENGTH_LONG
                ).show()
            } else if (listIdKategori.isEmpty()) {
                Toast.makeText(this, "Kategori belum termuat", Toast.LENGTH_SHORT).show()
            } else {
                val q = Volley.newRequestQueue(this)
                val url = "https://ubaya.fun/hybrid/160424077/nmp/register.php"

                val stringRequest = object : StringRequest(
                    Method.POST, url,
                    Response.Listener<String> {
                        Log.d("apiresult", it)

                        val obj = JSONObject(it)

                        if (obj.getString("result") == "success") {
                            Toast.makeText(this, "Register tukang berhasil! Harap Login Kembali", Toast.LENGTH_LONG).show()

                            val intent = Intent(this, LoginActivity::class.java)
                            startActivity(intent)
                            finish()
                        } else {
                            Toast.makeText(
                                this,
                                obj.getString("message"),
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    },
                    Response.ErrorListener {
                        Log.e("apiresult", it.message.toString())
                        Toast.makeText(
                            this,
                            "Gagal menghubungi server",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                ) {
                    override fun getParams(): MutableMap<String, String> {
                        return hashMapOf(
                            "nama" to nama,
                            "email" to email,
                            "no_hp" to noHp,
                            "password" to password,
                            "peran" to "tukang",
                            "alamat_url" to alamatUrl,
                            "bio" to bio,
                            "lama_pengalaman" to pengalaman,
                            "tarif_dasar" to tarif,
                            "status_tersedia" to "1",
                            "rata_rata_rating" to "0",
                            "kategori_id" to listIdKategori[binding.spinnerRegTukangKategori.selectedItemPosition]
                        )
                    }
                }

                q.add(stringRequest)
            }
        }
    }
}