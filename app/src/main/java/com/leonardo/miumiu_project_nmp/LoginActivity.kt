package com.leonardo.miumiu_project_nmp.activity

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.android.volley.Request
import com.android.volley.Response
import com.android.volley.VolleyError
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import com.leonardo.miumiu_project_nmp.MainActivity
import com.leonardo.miumiu_project_nmp.RegisterTukangActivity
import com.leonardo.miumiu_project_nmp.RegisterUserActivity
import com.leonardo.miumiu_project_nmp.databinding.ActivityLoginBinding
import org.json.JSONException
import org.json.JSONObject


class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnLogin.setOnClickListener {
            val email = binding.etLoginEmail.text.toString().trim()
            val password = binding.etLoginPassword.text.toString().trim()

            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Email dan password wajib diisi", Toast.LENGTH_SHORT).show()
            }
            else {
                val q = Volley.newRequestQueue(this)
                val url = "https://ubaya.fun/hybrid/160424077/nmp/login.php"

                val stringRequest = object : StringRequest(
                    Request.Method.POST, url,
                    Response.Listener<String> {
                        Log.d("apiresult", it)
                        val obj = JSONObject(it)

                        if (obj.getString("result") == "success") {
                            if (obj.getString("peran") == "user") {
                                val intent = Intent(this, MainActivity::class.java)
                                intent.putExtra("peran", "kamu user")
                                startActivity(intent)
                                finish()
                            } else if (obj.getString("peran") == "tukang") {
                                val intent = Intent(this, MainActivity::class.java)
                                intent.putExtra("peran", "kamu tukang")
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