package com.leonardo.miumiu_project_nmp.Fragment

import android.content.Context
import android.content.SharedPreferences
import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.LinearLayoutManager
import com.android.volley.DefaultRetryPolicy
import com.android.volley.Request
import com.android.volley.Response
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import com.leonardo.miumiu_project_nmp.Class.Tukang
import com.leonardo.miumiu_project_nmp.databinding.FragmentBerandaBinding
import org.json.JSONObject
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.leonardo.miumiu_project_nmp.Adapter.TukangAdapter

class BerandaFragment : Fragment() {
    private lateinit var binding: FragmentBerandaBinding
    var listTukang: ArrayList<Tukang> = ArrayList()
    var lat_user: Double = 1.0
    var lng_user: Double = 1.0
    var nama: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ambilDataTukang()
    }

    fun ambilDataTukang() {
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
            }
        ) {
            override fun getParams(): MutableMap<String, String> {
                var params = hashMapOf(
                    "filter" to "",
                    "urutkan" to "jarak",
                    "status" to "semua",
                    "lat_user" to lat_user.toString(),
                    "lng_user" to lng_user.toString()
                )

                return params
            }
        }

        q.add(stringRequest)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        var sharedFile = "Tukangku"
        var shared: SharedPreferences? = context?.getSharedPreferences(
            sharedFile, Context.MODE_PRIVATE
        )
        lat_user = shared?.getString("USER_LAT", "0.0")?.toDouble() ?: 0.0
        lng_user = shared?.getString("USER_LNG", "0.0")?.toDouble() ?: 0.0
        nama = shared?.getString("USER_NAME", "0.0") ?: ""

        binding.txtNamaUser.text = "Halo, " + nama

        ambilDataTukang()
    }

    fun updateList() {
        val lm = LinearLayoutManager(activity)
        with(binding.rvTukang) {
            layoutManager = lm
            setHasFixedSize(true)
            adapter = TukangAdapter(listTukang)
        }
    }

    override fun onResume() {
        super.onResume()

    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentBerandaBinding.inflate(inflater, container, false)
        return binding.root
    }

    companion object {
        @JvmStatic
        fun newInstance(param1: String, param2: String) =
            BerandaFragment().apply {

            }
    }
}