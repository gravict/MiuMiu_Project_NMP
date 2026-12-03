package com.leonardo.miumiu_project_nmp.Activity

import android.app.DatePickerDialog
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.KeyEvent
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
import com.leonardo.miumiu_project_nmp.Class.Tukang
import com.leonardo.miumiu_project_nmp.databinding.ActivityBookingBinding
import com.leonardo.miumiu_project_nmp.helper.ValidasiHelper
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class BookingActivity : AppCompatActivity() {
    private lateinit var binding: ActivityBookingBinding
    lateinit var user: Pengguna
    lateinit var tukang: Tukang
    var tanggalMulai = ""
    var alamat = ""
    var deskripsi = ""
    var durasi = ""
    var metodeBayar = ""
    var totalBiaya = 0.0
    fun showDatePickerDialog() {
        val calendar: Calendar = Calendar.getInstance()
        val year: Int = calendar.get(Calendar.YEAR)
        val month: Int = calendar.get(Calendar.MONTH)
        val day: Int = calendar.get(Calendar.DAY_OF_MONTH)

        val dp = DatePickerDialog(
            this,
            {_,selYear,selMonth,selDay ->
                val selDate = Calendar.getInstance()
                selDate.set(selYear,selMonth, selDay)
                val format = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                val display = format.format(selDate.time)
                binding.etBookingTanggalMulai.setText(display)
            },
            year,
            month,
            day
        )
        dp.show()
    }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityBookingBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        user = intent.getParcelableExtra("EXTRA_PENGGUNA")!!
        tukang = intent.getParcelableExtra("EXTRA_TUKANG")!!

        binding.txtBookingNamaTukang.text = tukang.nama
        binding.txtBookingKategori.text = tukang.nama_kategori
        binding.txtBookingTarifDasar.text = "Tarif Dasar: Rp ${String.format("%,.0f", tukang.tarif_dasar)} / hari"
        hitungTotalBiaya()

        binding.etBookingTanggalMulai.setOnClickListener {
            showDatePickerDialog()
        }

        binding.etBookingDurasi.setOnKeyListener { v, keyCode, event ->
            if (keyCode == KeyEvent.KEYCODE_ENTER && event.action == KeyEvent.ACTION_UP) {
                hitungTotalBiaya()
            }
            false
        }

        binding.btnHitungBiaya.setOnClickListener {
            hitungTotalBiaya()
        }

        binding.btnKonfirmasiPesanan.setOnClickListener {
            tanggalMulai = binding.etBookingTanggalMulai.text.toString().trim()
            alamat = binding.etBookingAlamatKerja.text.toString().trim()
            deskripsi = binding.etBookingDeskripsi.text.toString().trim()
            durasi = binding.etBookingDurasi.text.toString().trim()
            metodeBayar = if (binding.rbBookingTunai.isChecked) {
                "tunai"
            } else {
                "transfer"
            }

            if (tanggalMulai.isEmpty() || alamat.isEmpty() || deskripsi.isEmpty() || durasi.isEmpty() || metodeBayar.isEmpty()) {
                Toast.makeText(this, "Seluruh data pesanan wajib diisi", Toast.LENGTH_SHORT).show()
            } else if (!ValidasiHelper.isLinkGoogleMaps(alamat)) {
                Toast.makeText(
                    this,
                    "Alamat lokasi kerja harus berupa link Google Maps (contoh: https://maps.app.goo.gl/...)",
                    Toast.LENGTH_LONG
                ).show()
            } else if (durasi.toInt() <= 0) {
                Toast.makeText(this, "Durasi minimal 1 hari", Toast.LENGTH_SHORT).show()
            } else {
                hitungTotalBiaya()
                buatPesanan()
            }
        }
    }

    fun hitungTotalBiaya() {
        val durasiText = binding.etBookingDurasi.text.toString().trim()
        if (durasiText.isEmpty() || durasiText.toInt() <= 0) {
            totalBiaya = 0.0
            binding.txtBookingTotalBiaya.text = "Rp 0"
            Toast.makeText(this, "Masukkan durasi minimal 1 hari", Toast.LENGTH_SHORT).show()
        } else {
            totalBiaya = durasiText.toInt() * tukang.tarif_dasar
            binding.txtBookingTotalBiaya.text = "Rp ${String.format("%,.0f", totalBiaya)}"
        }
    }

    fun buatPesanan(){
        val q = Volley.newRequestQueue(this)
        val url = "https://ubaya.fun/hybrid/160424077/nmp/buat_pesanan.php"
        val stringRequest = object : StringRequest(
            Method.POST, url,
            Response.Listener<String> {
                Log.d("apiresult", it)

                val obj = JSONObject(it)

                if (obj.getString("result") == "success") {
                    Toast.makeText(this, "Pesanan berhasil dibuat!", Toast.LENGTH_LONG).show()

                    val intent = Intent(this, UserMainActivity::class.java)
                    intent.putExtra("EXTRA_PENGGUNA", user)
                    intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP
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
                    "id_pelanggan" to user.id.toString(),
                    "id_tukang" to tukang.id_pengguna.toString(),
                    "id_kategori" to tukang.id_kategori.toString(),
                    "tanggal_mulai" to tanggalMulai,
                    "estimasi_durasi_hari" to durasi,
                    "alamat_kerja" to alamat,
                    "deskripsi_pekerjaan" to deskripsi,
                    "total_biaya" to totalBiaya.toString(),
                    "metode_pembayaran" to metodeBayar
                )
            }
        }

        q.add(stringRequest)
    }
}