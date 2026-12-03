package com.leonardo.miumiu_project_nmp.Fragment

import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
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
import com.leonardo.miumiu_project_nmp.Adapter.PesananAdapter
import com.leonardo.miumiu_project_nmp.Adapter.TukangAdapter
import com.leonardo.miumiu_project_nmp.Class.Pengguna
import com.leonardo.miumiu_project_nmp.Class.Pesanan
import com.leonardo.miumiu_project_nmp.Class.Tukang
import com.leonardo.miumiu_project_nmp.R
import com.leonardo.miumiu_project_nmp.databinding.FragmentPesananUserBinding
import com.leonardo.miumiu_project_nmp.databinding.FragmentProfilUserBinding
import org.json.JSONObject

class PesananFragment : Fragment() {
    private lateinit var binding: FragmentPesananUserBinding
    var listPesanan: ArrayList<Pesanan> = ArrayList()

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
        binding = FragmentPesananUserBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onResume() {
        super.onResume()
        if (activity is UserMainActivity) {
            val mainActivity = activity as UserMainActivity
            user = mainActivity.user
            ambilDataPesanan()
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        ambilDataPesanan()

        binding.fabRefreshPesananUser.setOnClickListener {
            ambilDataPesanan()
        }
    }

    private fun ambilDataPesanan() {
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
                    listPesanan = Gson().fromJson(data.toString(), sType)

                    Log.d("apiresult", listPesanan.toString())
                    updateList()
                    if (listPesanan.isEmpty()) {
                        binding.txtKosongPesananUser.visibility = View.VISIBLE
                        binding.rvPesananUser.visibility = View.GONE
                    } else {
                        binding.txtKosongPesananUser.visibility = View.GONE
                        binding.rvPesananUser.visibility = View.VISIBLE
                    }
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
                    "id_pelanggan" to user.id.toString()
                )
                return params
            }
        }

        q.add(stringRequest)
    }

    fun updateList() {
        val lm = LinearLayoutManager(activity)
        with(binding.rvPesananUser) {
            layoutManager = lm
            setHasFixedSize(true)
            adapter = PesananAdapter(listPesanan)
        }
    }

    companion object {
        @JvmStatic
        fun newInstance(user: Pengguna) =
            PesananFragment().apply {
                arguments = Bundle().apply {
                    putParcelable("DATA_USER", user)
                }
            }
    }
}