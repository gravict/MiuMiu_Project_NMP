package com.leonardo.miumiu_project_nmp.Activity

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.os.Bundle
import android.provider.MediaStore
import android.util.Base64
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.android.volley.Response
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import com.leonardo.miumiu_project_nmp.Class.Pesanan
import com.leonardo.miumiu_project_nmp.databinding.ActivityTambahLaporanHarianBinding
import org.json.JSONObject
import java.io.ByteArrayOutputStream

class TambahLaporanHarianActivity : AppCompatActivity() {

    private lateinit var binding: ActivityTambahLaporanHarianBinding
    lateinit var pesananAktif: Pesanan
    val REQUEST_IMAGE_CAPTURE = 1
    var imageBitmap: Bitmap? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityTambahLaporanHarianBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        pesananAktif = intent.getParcelableExtra("EXTRA_PESANAN")!!

        binding.btnAmbilFotoLaporan.setOnClickListener {
            if (ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.CAMERA
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                ActivityCompat.requestPermissions(
                    this,
                    arrayOf(Manifest.permission.CAMERA),
                    REQUEST_IMAGE_CAPTURE
                )
            } else {
                takePicture()
            }
        }

        binding.btnKirimLaporan.setOnClickListener {
            val deskripsi = binding.etLaporanDeskripsi.text.toString().trim()

            if (deskripsi.isEmpty() || imageBitmap == null) {
                Toast.makeText(this, "Lengkapi deskripsi dan foto laporan", Toast.LENGTH_SHORT).show()
            } else {
                val bitmap = imageBitmap!!
                Thread {
                    val stream = ByteArrayOutputStream()
                    bitmap.compress(Bitmap.CompressFormat.JPEG, 90, stream)
                    val base64Foto = Base64.encodeToString(stream.toByteArray(), Base64.NO_WRAP)

                    runOnUiThread {
                        val q = Volley.newRequestQueue(this)
                        val request = object : StringRequest(
                            Method.POST,
                            "https://ubaya.fun/hybrid/160424077/nmp/tambah_laporan.php",
                            Response.Listener { response ->
                                val obj = JSONObject(response)

                                if (obj.getString("result") == "success") {
                                    Toast.makeText(this, "Laporan berhasil dikirim", Toast.LENGTH_SHORT).show()
                                    finish()
                                } else {
                                    Toast.makeText(this, obj.getString("message"), Toast.LENGTH_SHORT).show()
                                }
                            },
                            Response.ErrorListener { error ->
                                Log.e("LAPORAN_ERROR", error.message.toString())
                                Toast.makeText(this, "Gagal menghubungi server", Toast.LENGTH_SHORT).show()
                            }
                        ) {
                            override fun getParams(): MutableMap<String, String> {
                                return hashMapOf(
                                    "id_pesanan" to pesananAktif.id.toString(),
                                    "deskripsi" to deskripsi,
                                    "foto_progres" to base64Foto
                                )
                            }
                        }

                        q.add(request)
                    }
                }.start()
            }
        }
    }

    fun takePicture() {
        val i = Intent()
        i.action = MediaStore.ACTION_IMAGE_CAPTURE
        startActivityForResult(i, REQUEST_IMAGE_CAPTURE)
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)

        when (requestCode) {
            REQUEST_IMAGE_CAPTURE -> {
                if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                    takePicture()
                } else {
                    Toast.makeText(
                        this,
                        "Anda harus memberikan izin untuk mengakses kamera.",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == REQUEST_IMAGE_CAPTURE && resultCode == Activity.RESULT_OK && data != null) {
            val extras = data.extras
            if (extras != null) {
                val bitmap = extras.get("data") as? Bitmap
                if (bitmap != null) {
                    imageBitmap = bitmap
                    binding.imgPreviewLaporan.setImageBitmap(imageBitmap)
                    binding.imgPreviewLaporan.visibility = View.VISIBLE
                }
            }
        }
    }
}
