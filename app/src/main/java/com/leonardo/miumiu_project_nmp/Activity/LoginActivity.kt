package com.leonardo.miumiu_project_nmp.activity

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.android.volley.Request
import com.android.volley.Response
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import com.leonardo.miumiu_project_nmp.Class.Pengguna
import com.leonardo.miumiu_project_nmp.Activity.RegisterTukangActivity
import com.leonardo.miumiu_project_nmp.Activity.RegisterUserActivity
import com.leonardo.miumiu_project_nmp.Activity.TukangMainActivity
import com.leonardo.miumiu_project_nmp.Activity.UserMainActivity
import com.leonardo.miumiu_project_nmp.Class.Tukang
import com.leonardo.miumiu_project_nmp.databinding.ActivityLoginBinding
import com.leonardo.miumiu_project_nmp.helper.ValidasiHelper
import org.json.JSONObject


class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        binding.btnLogin.setOnClickListener {
            val email = binding.etLoginEmail.text.toString().trim()
            val password = binding.etLoginPassword.text.toString().trim()

            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Email dan password wajib diisi", Toast.LENGTH_SHORT).show()
            } else if (!ValidasiHelper.isEmailValid(email)) {
                Toast.makeText(this, "Format email tidak valid", Toast.LENGTH_SHORT).show()
            } else {
                val q = Volley.newRequestQueue(this)
                val url = "https://ubaya.fun/hybrid/160424077/nmp/login.php"
                val stringRequest = object : StringRequest(
                    Request.Method.POST, url,
                    Response.Listener<String> {
                        Log.d("apiresult", it)
                        val obj = JSONObject(it)
                        if (obj.getString("result") == "success") {
                            val pengguna = Pengguna(
                                obj.getInt("id"),
                                obj.getString("nama"),
                                obj.getString("email"),
                                obj.getString("no_hp"),
                                obj.getString("peran"),
                                obj.getString("alamat_url"),
                                obj.getDouble("lng"),
                                obj.getDouble("lat")
                            )
                            if (pengguna.peran == "user") {
                                Toast.makeText(this, "Login berhasil sebagai User", Toast.LENGTH_SHORT).show()
                                // TODO: Arahkan ke UserMainActivity setelah logika POV User dibuat
                                val intent = Intent(this, UserMainActivity::class.java)
                                intent.putExtra("EXTRA_PENGGUNA", pengguna)
                                startActivity(intent)
                                finish()
                            } else if (pengguna.peran == "tukang") {
                                val objTukang = obj.getJSONObject("profil_tukang")
                                val tukang = Tukang(
                                    pengguna.id,
                                    objTukang.getInt("id_tukang"),
                                    objTukang.getInt("kategori_id"),
                                    pengguna.nama,
                                    pengguna.email,
                                    pengguna.no_hp,
                                    pengguna.alamat_url,
                                    pengguna.lng,
                                    pengguna.lat,
                                    objTukang.getString("bio"),
                                    objTukang.getInt("lama_pengalaman"),
                                    objTukang.getDouble("tarif_dasar"),
                                    objTukang.getInt("status_tersedia"),
                                    objTukang.getDouble("rata_rata_rating"),
                                    objTukang.getInt("kategori_id"),
                                    objTukang.getString("nama_kategori"),
                                    0.0
                                )

                                Toast.makeText(
                                    this,
                                    "Login berhasil sebagai Tukang",
                                    Toast.LENGTH_SHORT
                                ).show()

                                val intent = Intent(this, TukangMainActivity::class.java)
                                intent.putExtra("EXTRA_PENGGUNA", pengguna)
                                intent.putExtra("EXTRA_TUKANG", tukang)
                                startActivity(intent)
                                finish()
                            }
                        } else {
                            Toast.makeText(this, "Email atau password salah", Toast.LENGTH_SHORT).show()
                        }
                    },
                    Response.ErrorListener {
                        Log.e("apiresult", it.message.toString())
                        Toast.makeText(this, "Gagal menghubungi server", Toast.LENGTH_SHORT).show()
                    }
                ) {
                    override fun getParams(): MutableMap<String, String> {
                        return hashMapOf(
                            "email" to binding.etLoginEmail.text.toString().trim(),
                            "password" to binding.etLoginPassword.text.toString()
                        )
                    }
                }

                q.add(stringRequest)
            }
        }

        binding.btnToRegisterUser.setOnClickListener {
            val intent = Intent(this, RegisterUserActivity::class.java)
            startActivity(intent)
            finish()
        }

        binding.btnToRegisterTukang.setOnClickListener {
            val intent = Intent(this, RegisterTukangActivity::class.java)
            startActivity(intent)
            finish()
        }
    }
}