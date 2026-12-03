package com.leonardo.miumiu_project_nmp.Fragment

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.core.os.BundleCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.android.volley.Request
import com.android.volley.Response
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.leonardo.miumiu_project_nmp.Activity.EditProfileTukangActivity
import com.leonardo.miumiu_project_nmp.Activity.TambahPortofolioActivity
import com.leonardo.miumiu_project_nmp.Activity.TukangMainActivity
import com.leonardo.miumiu_project_nmp.Activity.UserMainActivity
import com.leonardo.miumiu_project_nmp.Adapter.PortofolioAdapter
import com.leonardo.miumiu_project_nmp.Adapter.RiwayatPekerjaanAdapter
import com.leonardo.miumiu_project_nmp.Class.Pengguna
import com.leonardo.miumiu_project_nmp.Class.Pesanan
import com.leonardo.miumiu_project_nmp.Class.Portofolio
import com.leonardo.miumiu_project_nmp.Class.Tukang
import com.leonardo.miumiu_project_nmp.Class.Ulasan
import com.leonardo.miumiu_project_nmp.activity.LoginActivity
import com.leonardo.miumiu_project_nmp.databinding.FragmentProfilTukangBinding
import org.json.JSONObject

class ProfileTukangFragment : Fragment() {
    private lateinit var binding: FragmentProfilTukangBinding
    lateinit var user: Pengguna
    private lateinit var tukang: Tukang
    var listPortofolio: ArrayList<Portofolio> = ArrayList()
    var listRiwayat: ArrayList<Pesanan> = ArrayList()
    var listUlasan: ArrayList<Ulasan> = ArrayList()
    val REQUEST_EDIT_PROFIL = 1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        arguments?.let {
            user = BundleCompat.getParcelable(
                it,
                "DATA_USER",
                Pengguna::class.java
            ) as Pengguna

            tukang = BundleCompat.getParcelable(
                it,
                "DATA_TUKANG",
                Tukang::class.java
            ) as Tukang
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentProfilTukangBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        tampilkanProfil()
        ambilPortofolio()
        ambilRiwayatPekerjaan()
        ambilUlasan()

        binding.btnEditProfilTukang.setOnClickListener {
            val intent = Intent(requireContext(), EditProfileTukangActivity::class.java)
            intent.putExtra("EXTRA_PENGGUNA", user)
            intent.putExtra("EXTRA_TUKANG", tukang)
            startActivityForResult(intent, REQUEST_EDIT_PROFIL)
        }

        binding.btnLogoutTukang.setOnClickListener {
            konfirmasiLogout()
        }

        binding.btnTambahPortofolio.setOnClickListener {
            var intent = Intent(activity, TambahPortofolioActivity::class.java)
            intent.putExtra("EXTRA_TUKANG", tukang)
            startActivity(intent)
        }
    }

    override fun onResume() {
        super.onResume()

        if (activity is TukangMainActivity) {
            val mainActivity = activity as TukangMainActivity
            user = mainActivity.user
            tukang = mainActivity.tukang
            tampilkanProfil()
            ambilPortofolio()
            ambilRiwayatPekerjaan()
            ambilUlasan()
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (resultCode == Activity.RESULT_OK) {
            if (requestCode == REQUEST_EDIT_PROFIL) {
                val updatedUser = data?.getParcelableExtra<Pengguna>("EXTRA_PENGGUNA")
                val updatedTukang = data?.getParcelableExtra<Tukang>("EXTRA_TUKANG")

                if (updatedUser != null && updatedTukang != null) {
                    user = updatedUser
                    tukang = updatedTukang

                    if (activity is TukangMainActivity) {
                        val mainActivity = activity as TukangMainActivity
                        mainActivity.user = updatedUser
                        mainActivity.tukang = updatedTukang
                    }

                    tampilkanProfil()
                }
            }
        }
    }

    private fun ambilPortofolio() {
        val url = "https://ubaya.fun/hybrid/160424077/nmp/ambil_portofolio.php"
        val q = Volley.newRequestQueue(activity)
        val stringRequest = object : StringRequest(
            Method.POST, url,
            Response.Listener<String> {
                Log.d("apiresult", it)

                val obj = JSONObject(it)
                if (obj.getString("result") == "success") {
                    val data = obj.getJSONArray("data")
                    val sType = object : TypeToken<ArrayList<Portofolio>>() {}.type
                    listPortofolio = Gson().fromJson(data.toString(), sType)

                    Log.d("apiresult", listPortofolio.toString())
                    updateListPortofolio()
                }
            },
            Response.ErrorListener {
                Log.e("apiresult", it.message.toString())
                Toast.makeText(activity, "Gagal mengambil data portofolio", Toast.LENGTH_SHORT).show()
            }
        ) {
            override fun getParams(): MutableMap<String, String> {
                return hashMapOf(
                    "id_profil_tukang" to tukang.id_tukang.toString()
                )
            }
        }
        q.add(stringRequest)
    }

    fun updateListPortofolio() {
        if (listPortofolio.isEmpty()) {
            binding.txtKosongProfilPortofolio.visibility = View.VISIBLE
            binding.rvProfilPortofolio.visibility = View.GONE
        } else {
            binding.txtKosongProfilPortofolio.visibility = View.GONE
            binding.rvProfilPortofolio.visibility = View.VISIBLE

            val lm = LinearLayoutManager(activity)
            with(binding.rvProfilPortofolio) {
                layoutManager = lm
                setHasFixedSize(true)
                adapter = PortofolioAdapter(listPortofolio)
            }
        }
    }

    fun ambilRiwayatPekerjaan() {
        val q = Volley.newRequestQueue(activity)
        val url = "https://ubaya.fun/hybrid/160424077/nmp/ambil_pesanan.php"
        val stringRequest = object : StringRequest(
            Request.Method.POST,
            url,
            Response.Listener<String> {
                Log.d("apiresult", it)
                val obj = JSONObject(it)
                if (obj.getString("result") == "success") {
                    val data = obj.getJSONArray("data")
                    val sType = object : TypeToken<ArrayList<Pesanan>>() {}.type
                    listRiwayat = Gson().fromJson(data.toString(), sType)

                    var totalPendapatan = 0.0
                    for (pesanan in listRiwayat) {
                        totalPendapatan += pesanan.total_biaya
                    }

                    binding.txtTotalPendapatanTukang.text =
                        "Rp ${String.format("%,.0f", totalPendapatan)}"
                    binding.txtTotalPekerjaanSelesai.text =
                        "${listRiwayat.size} Pekerjaan"

                    updateListRiwayat()
                }
            },
            Response.ErrorListener {
                Log.e("apiresult", it.message.toString())
                if (context != null) {
                    Toast.makeText(
                        requireContext(),
                        "Gagal mengambil riwayat pekerjaan",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        ) {
            override fun getParams(): MutableMap<String, String> {
                return hashMapOf(
                    "id_tukang" to user.id.toString(),
                    "status_pesanan" to "done"
                )
            }
        }

        q.add(stringRequest)
    }

    fun ambilUlasan() {
        val q = Volley.newRequestQueue(activity)
        val url = "https://ubaya.fun/hybrid/160424077/nmp/ambil_ulasan.php"
        val stringRequest = object : StringRequest(
            Request.Method.POST,
            url,
            Response.Listener<String> {
                Log.d("apiresult", it)
                val obj = JSONObject(it)
                if (obj.getString("result") == "success") {
                    val data = obj.getJSONArray("data")
                    val sType = object : TypeToken<ArrayList<Ulasan>>() {}.type
                    listUlasan = Gson().fromJson(data.toString(), sType)

                    var totalRating = 0.0

                    listUlasan.forEach {
                        totalRating += it.rating
                    }

                    val rataRata = if (listUlasan.isNotEmpty()) {
                        totalRating / listUlasan.size
                    } else {
                        0.0
                    }

                    val tukangBaru = Tukang(
                        id_pengguna = tukang.id_pengguna,
                        id_tukang = tukang.id_tukang,
                        id_kategori = tukang.id_kategori,
                        nama = tukang.nama,
                        email = tukang.email,
                        no_hp = tukang.no_hp,
                        alamat_url = tukang.alamat_url,
                        lng = tukang.lng,
                        lat = tukang.lat,
                        bio = tukang.bio,
                        lama_pengalaman = tukang.lama_pengalaman,
                        tarif_dasar = tukang.tarif_dasar,
                        status_tersedia = tukang.status_tersedia,
                        rata_rata_rating = rataRata,
                        kategori_id = tukang.kategori_id,
                        nama_kategori = tukang.nama_kategori,
                        jarak_km = tukang.jarak_km
                    )

                    tukang = tukangBaru

                    if (activity is TukangMainActivity) {
                        val mainActivity = activity as TukangMainActivity
                        mainActivity.tukang = tukangBaru
                    }
                    tampilkanProfil()
                    updateListRiwayat()
                }
            },
            Response.ErrorListener {
                Log.e("apiresult", it.message.toString())
            }
        ) {
            override fun getParams(): MutableMap<String, String> {
                return hashMapOf(
                    "id_tukang" to user.id.toString()
                )
            }
        }

        q.add(stringRequest)
    }

    fun updateListRiwayat() {
        if (listRiwayat.isEmpty()) {
            binding.txtKosongRiwayatPekerjaan.visibility = View.VISIBLE
            binding.rvRiwayatPekerjaan.visibility = View.GONE
        } else {
            binding.txtKosongRiwayatPekerjaan.visibility = View.GONE
            binding.rvRiwayatPekerjaan.visibility = View.VISIBLE

            val lm = LinearLayoutManager(activity)
            with(binding.rvRiwayatPekerjaan) {
                layoutManager = lm
                setHasFixedSize(true)
                adapter = RiwayatPekerjaanAdapter(listRiwayat, listUlasan)
            }
        }
    }

    fun tampilkanProfil() {
        with(binding) {
            txtProfilTukangNama.text = user.nama
            txtProfilTukangEmail.text = user.email
            txtProfilTukangKategori.text = tukang.nama_kategori
            txtProfilTukangBio.text = tukang.bio
            txtProfilTukangRating.text = String.format("%.2f", tukang.rata_rata_rating)
            txtProfilTukangPengalaman.text = "${tukang.lama_pengalaman} Tahun"
            txtProfilTukangTarif.text = "Rp ${String.format("%,.0f", tukang.tarif_dasar)}"
            txtProfilTukangNoHp.text = user.no_hp
            txtProfilTukangAlamatUrl.text = user.alamat_url
        }
    }

    fun konfirmasiLogout() {
        val builder = AlertDialog.Builder(requireContext())
        builder.setTitle("Konfirmasi Keluar")
        builder.setMessage("Apakah Anda yakin ingin keluar dari akun?")
        builder.setPositiveButton("Keluar") { dialog, _ ->
            val intent = Intent(requireContext(), LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            activity?.finish()
            dialog.dismiss()
        }
        builder.setNegativeButton("Batal") { dialog, _ ->
            dialog.dismiss()
        }
        builder.create().show()
    }

    companion object {
        @JvmStatic
        fun newInstance(user: Pengguna, tukang: Tukang) =
            ProfileTukangFragment().apply {
                arguments = Bundle().apply {
                    putParcelable("DATA_USER", user)
                    putParcelable("DATA_TUKANG", tukang)
                }
            }
    }
}
