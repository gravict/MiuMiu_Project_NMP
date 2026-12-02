package com.leonardo.miumiu_project_nmp.Fragment

import android.content.Context
import android.content.SharedPreferences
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
import com.leonardo.miumiu_project_nmp.Activity.UserMainActivity
import com.leonardo.miumiu_project_nmp.Adapter.TukangAdapter
import com.leonardo.miumiu_project_nmp.Class.Pengguna
import com.leonardo.miumiu_project_nmp.Class.Tukang
import com.leonardo.miumiu_project_nmp.databinding.FragmentBerandaBinding
import org.json.JSONObject

class BerandaFragment : Fragment() {
    private lateinit var binding: FragmentBerandaBinding
    var listTukang: ArrayList<Tukang> = ArrayList()
    var listKategori: ArrayList<String> = ArrayList()
    var listUrutkan = arrayOf("Jarak Terdekat", "Tarif Termurah", "Rating Tertinggi")

    lateinit var user: Pengguna

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        arguments?.let {
            user = BundleCompat.getParcelable(
                it,
                "DATA_USER",
                Pengguna::class.java
            ) as Pengguna
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentBerandaBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.txtNamaUser.text = "Halo, " + user.nama

        val adapterUrutkan = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_spinner_item,
            listUrutkan
        )
        adapterUrutkan.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerUrutkanTukang.adapter = adapterUrutkan

        listKategori.clear()
        listKategori.add("Semua Kategori")
        val adapterKategori = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_spinner_item,
            listKategori
        )
        adapterKategori.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerFilterKategori.adapter = adapterKategori

        ambilDataKategori()
        ambilDataTukang()

        binding.btnSearch.setOnClickListener {
            ambilDataTukang()
        }
    }

    override fun onResume() {
        super.onResume()
        if (activity is UserMainActivity) {
            val mainActivity = activity as UserMainActivity
            user.nama = mainActivity.user.nama
            binding.txtNamaUser.text = "Halo, " + user.nama
            ambilDataTukang()
        }
    }

    fun ambilDataKategori() {
        val q = Volley.newRequestQueue(activity)
        val url = "https://ubaya.fun/hybrid/160424077/nmp/ambil_kategori.php"

        val stringRequest = StringRequest(
            Request.Method.GET, url,
            {
                Log.d("apiresult", it)
                val obj = JSONObject(it)
                if (obj.getString("result") == "success") {
                    val arr = obj.getJSONArray("data")
                    listKategori.clear()
                    listKategori.add("Semua Kategori")

                    for (i in 0 until arr.length()) {
                        val kategori = arr.getJSONObject(i)
                        listKategori.add(kategori.getString("nama_kategori"))
                    }

                    if (context != null) {
                        val adapter = ArrayAdapter(
                            requireContext(),
                            android.R.layout.simple_spinner_item,
                            listKategori
                        )
                        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
                        binding.spinnerFilterKategori.adapter = adapter
                    }
                }
            },
            {
                Log.e("apiresult", it.message.toString())
                if (context != null) {
                    Toast.makeText(requireContext(), "Gagal mengambil kategori", Toast.LENGTH_SHORT).show()
                }
            }
        )
        q.add(stringRequest)
    }

    fun ambilDataTukang() {
        val filterNama = binding.etCariTukang.text.toString().trim()

        var filterKategori = ""
        val posisiKategori = binding.spinnerFilterKategori.selectedItemPosition
        if (posisiKategori > 0 && posisiKategori < listKategori.size) {
            filterKategori = listKategori[posisiKategori]
        }

        var urutkan = "jarak"
        val posisiUrutkan = binding.spinnerUrutkanTukang.selectedItemPosition
        if (posisiUrutkan == 1) {
            urutkan = "harga"
        } else if (posisiUrutkan == 2) {
            urutkan = "rating"
        }

        var statusTukang = "semua"
        if (binding.cbHanyaTersedia.isChecked) {
            statusTukang = "1"
        }

        val q = Volley.newRequestQueue(activity)
        val url = "https://ubaya.fun/hybrid/160424077/nmp/ambil_tukang.php"
        val stringRequest = object : StringRequest(
            Request.Method.POST,
            url,
            Response.Listener<String> {
                Log.d("apiresult", it)

                val obj = JSONObject(it)
                if (obj.getString("result") == "success") {
                    val data = obj.getJSONArray("data")
                    val sType = object : TypeToken<ArrayList<Tukang>>() {}.type
                    listTukang = Gson().fromJson(data.toString(), sType)

                    Log.d("apiresult", listTukang.toString())
                    updateList()
                }
            },
            Response.ErrorListener {
                Log.e("apiresult", it.message.toString())
                if (context != null) {
                    Toast.makeText(requireContext(), "Gagal mengambil data tukang", Toast.LENGTH_SHORT).show()
                }
            }
        ) {
            override fun getParams(): MutableMap<String, String> {
                val params = hashMapOf(
                    "filterKategori" to filterKategori,
                    "filterNama" to filterNama,
                    "urutkan" to urutkan,
                    "status" to statusTukang,
                    "lat_user" to user.lat.toString(),
                    "lng_user" to user.lng.toString()
                )
                return params
            }
        }

        q.add(stringRequest)
    }

    fun updateList() {
        val lm = LinearLayoutManager(activity)
        with(binding.rvTukang) {
            layoutManager = lm
            setHasFixedSize(true)
            adapter = TukangAdapter(listTukang, user)
        }
    }

    companion object {
        @JvmStatic
        fun newInstance(user: Pengguna) =
            BerandaFragment().apply {
                arguments = Bundle().apply {
                    putParcelable("DATA_USER", user)
                }
            }
    }
}
