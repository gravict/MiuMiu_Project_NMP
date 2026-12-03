package com.leonardo.miumiu_project_nmp.Activity

import android.app.Activity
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
import com.leonardo.miumiu_project_nmp.Class.Tukang
import com.leonardo.miumiu_project_nmp.databinding.ActivityEditProfilTukangBinding
import com.leonardo.miumiu_project_nmp.helper.ValidasiHelper
import org.json.JSONObject

class EditProfileTukangActivity : AppCompatActivity() {

    private lateinit var binding: ActivityEditProfilTukangBinding
    lateinit var user: Pengguna
    lateinit var tukang: Tukang

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityEditProfilTukangBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        user = intent.getParcelableExtra("EXTRA_PENGGUNA")!!
        tukang = intent.getParcelableExtra("EXTRA_TUKANG")!!

        binding.etEditTukangNama.setText(user.nama)
        binding.etEditTukangNoHp.setText(user.no_hp)
        binding.etEditTukangAlamatUrl.setText(user.alamat_url)
        binding.etEditTukangBio.setText(tukang.bio)
        binding.etEditTukangTarif.setText(tukang.tarif_dasar.toInt().toString())

        binding.btnSimpanEditProfilTukang.setOnClickListener {
            simpanProfilTukang()
        }
    }

    fun simpanProfilTukang() {
        val namaBaru = binding.etEditTukangNama.text.toString().trim()
        val noHpBaru = binding.etEditTukangNoHp.text.toString().trim()
        val alamatUrlBaru = binding.etEditTukangAlamatUrl.text.toString().trim()
        val bioBaru = binding.etEditTukangBio.text.toString().trim()
        val tarifText = binding.etEditTukangTarif.text.toString().trim()

        if (namaBaru.isEmpty() || noHpBaru.isEmpty() || alamatUrlBaru.isEmpty() || bioBaru.isEmpty() || tarifText.isEmpty()) {
            Toast.makeText(this, "Semua data wajib diisi", Toast.LENGTH_SHORT).show()
            return
        }

        if (!ValidasiHelper.isLinkGoogleMaps(alamatUrlBaru)) {
            Toast.makeText(
                this,
                "Alamat harus berupa link Google Maps (contoh: https://maps.app.goo.gl/...)",
                Toast.LENGTH_LONG
            ).show()
            return
        }

        val tarifBaru = tarifText.toDouble()
        if (tarifBaru <= 0) {
            Toast.makeText(this, "Tarif dasar harus lebih dari 0", Toast.LENGTH_SHORT).show()
            return
        }

        val q = Volley.newRequestQueue(this)
        val url = "https://ubaya.fun/hybrid/160424077/nmp/edit_profile.php"

        val stringRequest = object : StringRequest(
            Request.Method.POST,
            url,
            Response.Listener<String> {
                Log.d("apiresult", it)
                val obj = JSONObject(it)

                if (obj.getString("result") == "success") {
                    user.nama = namaBaru
                    user.no_hp = noHpBaru
                    user.alamat_url = alamatUrlBaru
                    if (!obj.isNull("new_lat") && !obj.isNull("new_lng")) {
                        user.lat = obj.getDouble("new_lat")
                        user.lng = obj.getDouble("new_lng")
                    }

                    val tukangBaru = Tukang(
                        tukang.id_pengguna,
                        tukang.id_tukang,
                        tukang.id_kategori,
                        namaBaru,
                        tukang.email,
                        noHpBaru,
                        alamatUrlBaru,
                        user.lng,
                        user.lat,
                        bioBaru,
                        tukang.lama_pengalaman,
                        tarifBaru,
                        tukang.status_tersedia,
                        tukang.rata_rata_rating,
                        tukang.kategori_id,
                        tukang.nama_kategori,
                        tukang.jarak_km
                    )

                    Toast.makeText(this, obj.getString("message"), Toast.LENGTH_SHORT).show()

                    val intent = Intent()
                    intent.putExtra("EXTRA_PENGGUNA", user)
                    intent.putExtra("EXTRA_TUKANG", tukangBaru)
                    setResult(Activity.RESULT_OK, intent)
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
                val params = hashMapOf(
                    "id" to user.id.toString(),
                    "nama" to namaBaru,
                    "no_hp" to noHpBaru,
                    "alamat_url" to alamatUrlBaru,
                    "peran" to user.peran,
                    "bio" to bioBaru,
                    "tarif_dasar" to tarifBaru.toString()
                )
                return params
            }
        }

        q.add(stringRequest)
    }
}
