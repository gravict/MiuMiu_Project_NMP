package com.leonardo.miumiu_project_nmp.Fragment

import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.core.os.BundleCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.android.volley.Request
import com.android.volley.Response
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.leonardo.miumiu_project_nmp.Activity.TukangMainActivity
import com.leonardo.miumiu_project_nmp.Activity.UserMainActivity
import com.leonardo.miumiu_project_nmp.Adapter.PesananMasukAdapter
import com.leonardo.miumiu_project_nmp.Adapter.TukangAdapter
import com.leonardo.miumiu_project_nmp.Class.Pengguna
import com.leonardo.miumiu_project_nmp.Class.Pesanan
import com.leonardo.miumiu_project_nmp.Class.Tukang
import com.leonardo.miumiu_project_nmp.R
import com.leonardo.miumiu_project_nmp.databinding.FragmentPesananMasukBinding
import org.json.JSONObject


class PesananMasukFragment : Fragment() {

    private lateinit var binding: FragmentPesananMasukBinding
    var listPesananMasuk: ArrayList<Pesanan> = ArrayList()
    var listUrutkan = arrayOf("Jarak Terdekat", "Tarif Termahal", "Tanggal Terdekat")

    lateinit var user: Pengguna
    private lateinit var tukang: Tukang
    private var adaPesanan: Boolean = false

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
        binding = FragmentPesananMasukBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        if (tukang.status_tersedia == 1) {
            binding.switchStatusTersedia.isChecked = true
            binding.txtStatusTersediaDesc.text = "Aktif menerima pesanan baru"
        } else {
            binding.switchStatusTersedia.isChecked = false
            binding.txtStatusTersediaDesc.text = "Tidak menerima pesanan baru"
        }

        val adapterUrutkan = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_spinner_item,
            listUrutkan
        )
        adapterUrutkan.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerUrutkanPesanan.adapter = adapterUrutkan

        binding.switchStatusTersedia.setOnCheckedChangeListener { _, isChecked ->
            if (binding.switchStatusTersedia.isEnabled && !adaPesanan) {
                val status = if (isChecked) 1 else 0
                updateStatusTukang(status)
            }
        }

        binding.btnFilterPesanan.setOnClickListener {
            ambilPesananMasuk()
        }

        binding.fabRefreshPesananMasuk.setOnClickListener {
            ambilPesananMasuk()
        }
    }

    override fun onResume() {
        super.onResume()
        if (activity is TukangMainActivity) {
            val mainActivity = activity as TukangMainActivity
            user = mainActivity.user
            binding.txtNamaTukang.text = "Halo, " + user.nama
            cekPesananAktif()
        }
    }

    fun cekPesananAktif() {
        val q = Volley.newRequestQueue(activity)
        val url = "https://ubaya.fun/hybrid/160424077/nmp/cek_pesanan_aktif.php"
        val stringRequest = object : StringRequest(
            Request.Method.POST,
            url,
            Response.Listener<String> {
                Log.d("apiresult", it)
                val obj = JSONObject(it)
                if (obj.getString("result") == "success") {
                    val statusAda = obj.get("ada_pesanan").toString()
                    adaPesanan = (statusAda == "1" || statusAda == "true")
                    if (adaPesanan) {
                        binding.switchStatusTersedia.isEnabled = false
                        binding.switchStatusTersedia.isChecked = false
                        binding.txtStatusTersediaDesc.text = "Tidak menerima pesanan baru"
                        binding.txtKosongPesananMasuk.visibility = View.VISIBLE
                        binding.txtKosongPesananMasuk.text = "Anda sudah memiliki pesanan aktif."
                        binding.rvPesananMasuk.visibility = View.GONE
                        binding.cardFilterPesananMasuk.visibility = View.GONE
                    } else {
                        binding.switchStatusTersedia.isEnabled = true
                        binding.txtKosongPesananMasuk.text = "Belum ada pesanan masuk."
                        ambilPesananMasuk()
                    }
                }
            },
            Response.ErrorListener {
                Log.e("apiresult", it.message.toString())
                Toast.makeText(
                    activity,
                    "Gagal cek pesanan aktif",
                    Toast.LENGTH_SHORT
                ).show()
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

    fun updateStatusTukang(status: Int){
        val q = Volley.newRequestQueue(activity)
        val url = "https://ubaya.fun/hybrid/160424077/nmp/update_status_tukang.php"
        val stringRequest = object : StringRequest(
            Request.Method.POST,
            url,
            Response.Listener<String> {
                Log.d("apiresult", it)
                val obj = JSONObject(it)
                if (obj.getString("result") == "success") {
                    Toast.makeText(requireContext(), "Berhasil mengganti status", Toast.LENGTH_SHORT).show()
                    if (obj.getInt("status_tersedia") == 1) {
                        binding.switchStatusTersedia.isChecked = true
                        binding.txtStatusTersediaDesc.text = "Aktif menerima pesanan baru"
                    } else {
                        binding.switchStatusTersedia.isChecked = false
                        binding.txtStatusTersediaDesc.text = "Tidak menerima pesanan baru"
                    }
                }
            },
            Response.ErrorListener {
                Log.e("apiresult", it.message.toString())
                if (context != null) {
                    Toast.makeText(requireContext(), "Gagal mengganti status", Toast.LENGTH_SHORT).show()
                }
            }
        ) {
            override fun getParams(): MutableMap<String, String> {
                val params = hashMapOf(
                    "id_tukang" to user.id.toString(),
                    "status_tersedia" to status.toString()
                )
                return params
            }
        }

        q.add(stringRequest)

    }

    fun ambilPesananMasuk() {
        var urutkan = "jarak_terdekat"
        val posisiUrutkan = binding.spinnerUrutkanPesanan.selectedItemPosition
        if (posisiUrutkan == 1) {
            urutkan = "tarif_termahal"
        } else if (posisiUrutkan == 2) {
            urutkan = "tanggal_terdekat"
        }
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
                    listPesananMasuk = Gson().fromJson(data.toString(), sType)

                    Log.d("apiresult", listPesananMasuk.toString())
                    updateList()

                    if (listPesananMasuk.size == 0) {
                        binding.txtKosongPesananMasuk.visibility = View.VISIBLE
                        binding.rvPesananMasuk.visibility = View.GONE
                        binding.cardFilterPesananMasuk.visibility = View.GONE
                    } else {
                        binding.txtKosongPesananMasuk.visibility = View.GONE
                        binding.rvPesananMasuk.visibility = View.VISIBLE
                        binding.cardFilterPesananMasuk.visibility = View.VISIBLE
                    }
                }
            },
            Response.ErrorListener {
                Log.e("apiresult", it.message.toString())
                if (context != null) {
                    Toast.makeText(requireContext(), "Gagal mengambil data pesanan masuk", Toast.LENGTH_SHORT).show()
                }
            }
        ) {
            override fun getParams(): MutableMap<String, String> {
                val params = hashMapOf(
                    "id_tukang" to user.id.toString(),
                    "status_pesanan" to "pending",
                    "lat_tukang" to user.lat.toString(),
                    "lng_tukang" to user.lng.toString(),
                    "sortBy" to urutkan
                )
                return params
            }
        }

        q.add(stringRequest)
    }
    fun updateList() {
        val lm = LinearLayoutManager(activity)
        with(binding.rvPesananMasuk) {
            layoutManager = lm
            setHasFixedSize(true)
            adapter = PesananMasukAdapter(listPesananMasuk,
                binding.rvPesananMasuk,
                binding.txtKosongPesananMasuk,
                binding.switchStatusTersedia,
                binding.txtStatusTersediaDesc,
                binding.cardFilterPesananMasuk)
        }
    }

    companion object {
        @JvmStatic
        fun newInstance(user: Pengguna, tukang: Tukang) =
            PesananMasukFragment().apply {
                arguments = Bundle().apply {
                    putParcelable("DATA_USER", user)
                    putParcelable("DATA_TUKANG", tukang)
                }
            }
    }
}