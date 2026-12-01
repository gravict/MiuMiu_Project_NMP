package com.leonardo.miumiu_project_nmp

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
import com.leonardo.miumiu_project_nmp.activity.LoginActivity
import com.leonardo.miumiu_project_nmp.databinding.ActivityLoginBinding
import com.leonardo.miumiu_project_nmp.databinding.ActivityRegisterTukangBinding
import com.android.volley.Request
import com.android.volley.Response
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import org.json.JSONObject

class RegisterTukangActivity : AppCompatActivity() {
    private lateinit var binding: ActivityRegisterTukangBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegisterTukangBinding.inflate(layoutInflater)
        setContentView(binding.root)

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

                val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, listKategori)
                adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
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
            val q = Volley.newRequestQueue(this)
            val url = "https://ubaya.fun/hybrid/160424077/nmp/register.php"

            val stringRequest = object : StringRequest(
                Request.Method.POST, url,
                Response.Listener<String> {
                    Log.d("apiresult", it)

                    val obj = JSONObject(it)

                    if (obj.getString("result") == "success") {
                        Toast.makeText(this, "Register tukang berhasil!", Toast.LENGTH_SHORT).show()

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
                        // Data pengguna
                        "nama" to binding.etRegTukangNama.text.toString(),
                        "email" to binding.etRegTukangEmail.text.toString(),
                        "no_hp" to binding.etRegTukangNoHp.text.toString(),
                        "password" to binding.etRegTukangPassword.text.toString(),
                        "peran" to "tukang",
                        "alamat_url" to binding.etRegTukangAlamatUrl.text.toString(),

                        // Data profil tukang
                        "bio" to binding.etRegTukangBio.text.toString(),
                        "lama_pengalaman" to binding.etRegTukangPengalaman.text.toString(),
                        "tarif_dasar" to binding.etRegTukangTarif.text.toString(),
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