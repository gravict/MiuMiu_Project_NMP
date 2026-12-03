package com.leonardo.miumiu_project_nmp.Activity

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.view.View
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.viewbinding.ViewBinding
import com.leonardo.miumiu_project_nmp.R
import com.leonardo.miumiu_project_nmp.databinding.ActivityTambahPortofolioBinding
import java.io.ByteArrayOutputStream
import android.util.Base64
import android.util.Log
import com.android.volley.Response
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import com.leonardo.miumiu_project_nmp.Class.Tukang
import org.json.JSONObject

class TambahPortofolioActivity : AppCompatActivity() {
    private lateinit var binding: ActivityTambahPortofolioBinding
    var fotoSebelum: Uri? = null
    var fotoSesudah: Uri? = null
    val REQUEST_FOTO_SEBELUM = 1
    val REQUEST_FOTO_SESUDAH = 2
    lateinit var tukang: Tukang

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityTambahPortofolioBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        tukang = intent.getParcelableExtra("EXTRA_TUKANG")!!

        binding.btnFotoSebelum.setOnClickListener {
            val intent = Intent(Intent.ACTION_GET_CONTENT)
            intent.type = "image/*"
            startActivityForResult(intent, REQUEST_FOTO_SEBELUM)
        }

        binding.btnFotoSesudah.setOnClickListener {
            val intent = Intent(Intent.ACTION_GET_CONTENT)
            intent.type = "image/*"
            startActivityForResult(intent, REQUEST_FOTO_SESUDAH)
        }

        binding.btnSimpanPortofolio.setOnClickListener {
            val judul = binding.etPortofolioJudul.text.toString()
            val deskripsi = binding.etPortofolioDeskripsi.text.toString()
            val durasi = binding.etPortofolioDurasi.text.toString()
            val estimasiBiaya = binding.etPortofolioEstimasiBiaya.text.toString()

            if (judul.isEmpty() || fotoSebelum == null || fotoSesudah == null ||
                durasi.isEmpty() || estimasiBiaya.isEmpty()) {
                Toast.makeText(this, "Lengkapi semua data", Toast.LENGTH_SHORT).show()
            } else {
                val base64Sebelum = contentResolver.openInputStream(fotoSebelum!!)?.use {
                    Base64.encodeToString(it.readBytes(), Base64.NO_WRAP)
                }

                val base64Sesudah = contentResolver.openInputStream(fotoSesudah!!)?.use {
                    Base64.encodeToString(it.readBytes(), Base64.NO_WRAP)
                }

                if (base64Sebelum == null || base64Sesudah == null) {
                    Toast.makeText(this, "Gagal membaca foto", Toast.LENGTH_SHORT).show()
                } else {
                    val q = Volley.newRequestQueue(this)
                    val request = object : StringRequest(
                        Method.POST,
                        "https://ubaya.fun/hybrid/160424077/nmp/tambah_portofolio.php",
                        Response.Listener { response ->
                            Log.d("apiresult", response)

                            val obj = JSONObject(response)
                            if (obj.getString("result") == "success") {
                                Toast.makeText(this, "Portofolio berhasil ditambahkan", Toast.LENGTH_SHORT).show()
                                finish()
                            } else {
                                Toast.makeText(this, obj.getString("message"), Toast.LENGTH_SHORT).show()
                            }
                        },
                        Response.ErrorListener {
                            Log.e("apiresult", it.toString())
                            Toast.makeText(this, "Gagal mengirim data", Toast.LENGTH_SHORT).show()
                        }
                    ) {
                        override fun getParams(): MutableMap<String, String> {
                            val params = hashMapOf(
                                "id_profil_tukang" to tukang.id_tukang.toString(),
                                "judul" to judul,
                                "deskripsi" to deskripsi,
                                "durasi_hari" to durasi,
                                "estimasi_biaya" to estimasiBiaya,
                                "foto_sebelum" to base64Sebelum,
                                "foto_sesudah" to base64Sesudah
                            )
                            return params
                        }
                    }

                    q.add(request)
                }
            }
        }
    }
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (resultCode == Activity.RESULT_OK && data?.data != null) {
            val imageUri = data.data!!
            when (requestCode) {
                REQUEST_FOTO_SEBELUM -> {
                    fotoSebelum = imageUri
                    binding.imgPreviewSebelum.setImageURI(imageUri)
                    binding.imgPreviewSebelum.visibility = View.VISIBLE
                }
                REQUEST_FOTO_SESUDAH -> {
                    fotoSesudah = imageUri
                    binding.imgPreviewSesudah.setImageURI(imageUri)
                    binding.imgPreviewSesudah.visibility = View.VISIBLE
                }
            }
        }
    }

}