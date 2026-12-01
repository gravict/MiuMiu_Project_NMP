package com.leonardo.miumiu_project_nmp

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
import com.leonardo.miumiu_project_nmp.activity.LoginActivity
import com.leonardo.miumiu_project_nmp.databinding.ActivityRegisterUserBinding
import org.json.JSONObject

class RegisterUserActivity : AppCompatActivity() {
    private lateinit var binding: ActivityRegisterUserBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegisterUserBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnToLoginFromUser.setOnClickListener {
            val intent = Intent(this, LoginActivity::class.java)
            startActivity(intent)
            finish()
        }

        binding.btnRegisterUser.setOnClickListener {

            val q = Volley.newRequestQueue(this)
            val url = "https://ubaya.fun/hybrid/160424077/nmp/register.php"

            val stringRequest = object : StringRequest(
                Request.Method.POST, url,
                Response.Listener<String> {
                    Log.d("apiresult", it)

                    val obj = JSONObject(it)

                    if (obj.getString("result") == "success") {
                        Toast.makeText(this, "Register berhasil!", Toast.LENGTH_SHORT).show()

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
                        "nama" to binding.etRegUserNama.text.toString(),
                        "email" to binding.etRegUserEmail.text.toString(),
                        "no_hp" to binding.etRegUserNoHp.text.toString(),
                        "password" to binding.etRegUserPassword.text.toString(),
                        "peran" to "user",
                        "alamat_url" to binding.etRegUserAlamatUrl.text.toString()
                    )
                }
            }

            q.add(stringRequest)
        }
    }

}