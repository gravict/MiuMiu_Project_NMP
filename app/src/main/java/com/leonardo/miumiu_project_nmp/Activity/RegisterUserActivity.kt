package com.leonardo.miumiu_project_nmp.Activity

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.android.volley.Response
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import com.leonardo.miumiu_project_nmp.activity.LoginActivity
import com.leonardo.miumiu_project_nmp.databinding.ActivityRegisterUserBinding
import com.leonardo.miumiu_project_nmp.helper.ValidasiHelper
import org.json.JSONObject

class RegisterUserActivity : AppCompatActivity() {
    private lateinit var binding: ActivityRegisterUserBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityRegisterUserBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        binding.btnToLoginFromUser.setOnClickListener {
            val intent = Intent(this, LoginActivity::class.java)
            startActivity(intent)
            finish()
        }

        binding.btnRegisterUser.setOnClickListener {
            val nama = binding.etRegUserNama.text.toString().trim()
            val email = binding.etRegUserEmail.text.toString().trim()
            val noHp = binding.etRegUserNoHp.text.toString().trim()
            val password = binding.etRegUserPassword.text.toString()
            val alamatUrl = binding.etRegUserAlamatUrl.text.toString().trim()

            if (nama.isEmpty() || email.isEmpty() || noHp.isEmpty() || password.isEmpty() || alamatUrl.isEmpty()) {
                Toast.makeText(this, "Semua data wajib diisi", Toast.LENGTH_SHORT).show()
            } else if (!ValidasiHelper.isEmailValid(email)) {
                Toast.makeText(this, "Format email tidak valid", Toast.LENGTH_SHORT).show()
            } else if (!ValidasiHelper.isLinkGoogleMaps(alamatUrl)) {
                Toast.makeText(
                    this,
                    "Alamat harus berupa link Google Maps (contoh: https://maps.app.goo.gl/...)",
                    Toast.LENGTH_LONG
                ).show()
            } else {
                val q = Volley.newRequestQueue(this)
                val url = "https://ubaya.fun/hybrid/160424077/nmp/register.php"

                val stringRequest = object : StringRequest(
                    Method.POST, url,
                    Response.Listener<String> {
                        Log.d("apiresult", it)

                        val obj = JSONObject(it)

                        if (obj.getString("result") == "success") {
                            Toast.makeText(this, "Register berhasil! Harap Login Kembali", Toast.LENGTH_LONG).show()

                            val intent = Intent(this, LoginActivity::class.java)
                            startActivity(intent)
                            finish()

                        } else {
                            Toast.makeText(this, obj.getString("message"), Toast.LENGTH_SHORT).show()
                        }
                    },
                    Response.ErrorListener {
                        Log.e("apiresult", it.message.toString())
                        Toast.makeText(this, "Gagal menghubungi server", Toast.LENGTH_SHORT).show()
                    }
                ) {
                    override fun getParams(): MutableMap<String, String> {
                        return hashMapOf(
                            "nama" to nama,
                            "email" to email,
                            "no_hp" to noHp,
                            "password" to password,
                            "peran" to "user",
                            "alamat_url" to alamatUrl
                        )
                    }
                }

                q.add(stringRequest)
            }
        }
    }

}