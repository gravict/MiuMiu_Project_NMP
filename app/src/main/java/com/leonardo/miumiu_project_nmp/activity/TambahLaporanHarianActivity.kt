package com.leonardo.miumiu_project_nmp.Activity

import android.Manifest
import android.app.Activity
import android.app.ComponentCaller
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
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
import android.util.Base64
import android.util.Log
import android.view.View
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.core.content.FileProvider
import com.android.volley.VolleyError
import java.io.File
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

class TambahLaporanHarianActivity : AppCompatActivity() {

    private lateinit var binding: ActivityTambahLaporanHarianBinding
    lateinit var pesananAktif: Pesanan
    val REQUEST_IMAGE_CAPTURE = 1
    private lateinit var imageCapture: ImageCapture
    private var fotoLaporan: Uri? = null
    private lateinit var cameraExecutor: ExecutorService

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

        cameraExecutor = Executors.newSingleThreadExecutor()

        binding.btnAmbilFotoLaporan.setOnClickListener {
            if (ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.CAMERA
                ) == PackageManager.PERMISSION_GRANTED
            ) {
                startCamera()
            } else {
                requestPermissions(
                    arrayOf(Manifest.permission.CAMERA),
                    100
                )
            }
        }

        binding.btnCaptureFoto.setOnClickListener {
            ambilFoto()
        }

        binding.btnKirimLaporan.setOnClickListener {
            val deskripsi = binding.etLaporanDeskripsi.text.toString()

            if (deskripsi.isEmpty() || fotoLaporan == null) {
                Toast.makeText(this, "Lengkapi deskripsi dan foto laporan", Toast.LENGTH_SHORT).show()
            }

            val base64Foto = contentResolver.openInputStream(fotoLaporan!!)?.use {
                Base64.encodeToString(it.readBytes(), Base64.NO_WRAP)
            }

            Log.d("FOTO", base64Foto!!)

            if (base64Foto == null) {
                Toast.makeText(this, "Gagal membaca foto", Toast.LENGTH_SHORT).show()
            }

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
                    val response = error.networkResponse
                    val pesan = response?.data?.let {
                        String(it, Charsets.UTF_8)
                    } ?: error.message ?: "Tidak diketahui"

                    Log.e("LAPORAN_ERROR", "Status: ${response?.statusCode}")
                    Log.e("LAPORAN_ERROR", "Pesan: $pesan")

                    Toast.makeText(this, "Gagal: $pesan", Toast.LENGTH_LONG).show()
                }
            ) {

                override fun getParams(): MutableMap<String, String> {
                    return hashMapOf(
                        "id_pesanan" to pesananAktif.id.toString(),
                        "deskripsi" to deskripsi,
                        "foto_progres" to base64Foto!!
                    )
                }
            }

            q.add(request)
        }
    }

    private fun startCamera() {
        binding.previewKamera.visibility = View.VISIBLE
        binding.imgPreviewLaporan.visibility = View.GONE
        binding.btnCaptureFoto.visibility = View.VISIBLE

        val cameraProviderFuture = ProcessCameraProvider.getInstance(this)

        cameraProviderFuture.addListener({
            val cameraProvider = cameraProviderFuture.get()

            val preview = Preview.Builder().build()
            preview.surfaceProvider = binding.previewKamera.surfaceProvider

            imageCapture = ImageCapture.Builder()
                .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
                .build()

            val cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA

            try {
                cameraProvider.unbindAll()

                cameraProvider.bindToLifecycle(
                    this,
                    cameraSelector,
                    preview,
                    imageCapture
                )

            } catch (e: Exception) {
                Toast.makeText(this, "Gagal membuka kamera", Toast.LENGTH_SHORT).show()
            }

        }, ContextCompat.getMainExecutor(this))
    }

    private fun ambilFoto() {
        val fotoFile = File(
            getExternalFilesDir("laporan"),
            "laporan_${System.currentTimeMillis()}.jpg"
        )

        val outputOptions = ImageCapture.OutputFileOptions.Builder(fotoFile).build()

        imageCapture.takePicture(
            outputOptions,
            ContextCompat.getMainExecutor(this),
            object : ImageCapture.OnImageSavedCallback {

                override fun onImageSaved(output: ImageCapture.OutputFileResults) {
                    fotoLaporan = Uri.fromFile(fotoFile)

                    binding.imgPreviewLaporan.setImageURI(fotoLaporan)
                    binding.imgPreviewLaporan.visibility = View.VISIBLE

                    binding.previewKamera.visibility = View.GONE
                    binding.btnCaptureFoto.visibility = View.GONE

                }

                override fun onError(exception: ImageCaptureException) {
                    TODO("Not yet implemented")
                }
            }
        )
    }

    override fun onActivityResult(
        requestCode: Int,
        resultCode: Int,
        data: Intent?
    ) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == REQUEST_IMAGE_CAPTURE &&
            resultCode == Activity.RESULT_OK &&
            fotoLaporan != null
        ) {
            binding.imgPreviewLaporan.setImageURI(fotoLaporan)
            binding.imgPreviewLaporan.visibility = View.VISIBLE
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)

        if (requestCode == 100) {
            if (grantResults.isNotEmpty() &&
                grantResults[0] == PackageManager.PERMISSION_GRANTED
            ) {
                startCamera()
            } else {
                Toast.makeText(this, "Izin kamera ditolak", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        cameraExecutor.shutdown()
    }


}
