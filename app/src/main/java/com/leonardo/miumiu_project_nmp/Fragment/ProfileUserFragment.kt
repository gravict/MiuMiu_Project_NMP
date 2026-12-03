package com.leonardo.miumiu_project_nmp.Fragment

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
import com.android.volley.Request
import com.android.volley.Response
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import com.leonardo.miumiu_project_nmp.Activity.TukangMainActivity
import com.leonardo.miumiu_project_nmp.Activity.UserMainActivity
import com.leonardo.miumiu_project_nmp.Class.Pengguna
import com.leonardo.miumiu_project_nmp.activity.LoginActivity
import com.leonardo.miumiu_project_nmp.databinding.FragmentProfilUserBinding
import com.leonardo.miumiu_project_nmp.helper.ValidasiHelper
import org.json.JSONObject

class ProfileUserFragment : Fragment() {
    private lateinit var binding: FragmentProfilUserBinding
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
        binding = FragmentProfilUserBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        tampilkanProfil()

        binding.btnSimpanProfilUser.setOnClickListener {
            simpanProfil()
        }

        binding.btnLogoutUser.setOnClickListener {
            konfirmasiLogout()
        }
    }

    override fun onResume() {
        super.onResume()
        if (activity is UserMainActivity) {
            val mainActivity = activity as UserMainActivity
            user = mainActivity.user
            tampilkanProfil()
        }
    }

    fun tampilkanProfil() {
        binding.txtProfilUserNama.text = user.nama
        binding.txtProfilUserEmail.text = user.email
        binding.etProfilUserNama.setText(user.nama)
        binding.etProfilUserNoHp.setText(user.no_hp)
        binding.etProfilUserAlamatUrl.setText(user.alamat_url)

    }

    fun simpanProfil() {
        val namaBaru = binding.etProfilUserNama.text.toString().trim()
        val noHpBaru = binding.etProfilUserNoHp.text.toString().trim()
        val alamatUrlBaru = binding.etProfilUserAlamatUrl.text.toString().trim()

        if (namaBaru.isEmpty() || noHpBaru.isEmpty() || alamatUrlBaru.isEmpty()) {
            Toast.makeText(requireContext(), "Semua data wajib diisi", Toast.LENGTH_SHORT).show()
            return
        }

        if (!ValidasiHelper.isLinkGoogleMaps(alamatUrlBaru)) {
            Toast.makeText(
                requireContext(),
                "Alamat harus berupa link Google Maps (contoh: https://maps.app.goo.gl/...)",
                Toast.LENGTH_LONG
            ).show()
            return
        }

        val q = Volley.newRequestQueue(activity)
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

                    if (activity is UserMainActivity) {
                        val mainActivity = activity as UserMainActivity
                        mainActivity.user.nama = namaBaru
                        mainActivity.user.no_hp = noHpBaru
                        mainActivity.user.alamat_url = alamatUrlBaru
                        mainActivity.user.lat = obj.getDouble("new_lat")
                        mainActivity.user.lng = obj.getDouble("new_lng")
                    }

                    binding.txtProfilUserNama.text = namaBaru
                    Toast.makeText(requireContext(), obj.getString("message"), Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(requireContext(), obj.getString("message"), Toast.LENGTH_SHORT).show()
                }
            },
            Response.ErrorListener {
                Log.e("apiresult", it.message.toString())
                if (context != null) {
                    Toast.makeText(requireContext(), "Gagal menghubungi server", Toast.LENGTH_SHORT).show()
                }
            }
        ) {
            override fun getParams(): MutableMap<String, String> {
                val params = hashMapOf(
                    "id" to user.id.toString(),
                    "nama" to namaBaru,
                    "no_hp" to noHpBaru,
                    "alamat_url" to alamatUrlBaru,
                    "peran" to user.peran
                )
                return params
            }
        }

        q.add(stringRequest)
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
        fun newInstance(user: Pengguna) =
            ProfileUserFragment().apply {
                arguments = Bundle().apply {
                    putParcelable("DATA_USER", user)
                }
            }
    }
}
