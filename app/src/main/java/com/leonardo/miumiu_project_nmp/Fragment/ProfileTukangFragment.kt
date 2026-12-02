package com.leonardo.miumiu_project_nmp.Fragment

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AlertDialog
import androidx.core.content.ContextCompat
import androidx.core.os.BundleCompat
import com.leonardo.miumiu_project_nmp.Activity.EditProfileTukangActivity
import com.leonardo.miumiu_project_nmp.Activity.TukangMainActivity
import com.leonardo.miumiu_project_nmp.Class.Pengguna
import com.leonardo.miumiu_project_nmp.Class.Tukang
import com.leonardo.miumiu_project_nmp.R
import com.leonardo.miumiu_project_nmp.activity.LoginActivity
import com.leonardo.miumiu_project_nmp.databinding.FragmentProfilTukangBinding

class ProfileTukangFragment : Fragment() {
    private lateinit var binding: FragmentProfilTukangBinding
    lateinit var user: Pengguna
    private lateinit var tukang: Tukang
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

        binding.btnEditProfilTukang.setOnClickListener {
            val intent = Intent(requireContext(), EditProfileTukangActivity::class.java)
            intent.putExtra("EXTRA_PENGGUNA", user)
            intent.putExtra("EXTRA_TUKANG", tukang)
            startActivityForResult(intent, REQUEST_EDIT_PROFIL)
        }

        binding.btnLogoutTukang.setOnClickListener {
            konfirmasiLogout()
        }
    }

    override fun onResume() {
        super.onResume()
        if (activity is TukangMainActivity) {
            val mainActivity = activity as TukangMainActivity
            user = mainActivity.user
            tukang = mainActivity.tukang
            tampilkanProfil()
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

            if (tukang.status_tersedia == 1) {
                txtProfilTukangStatus.text = "Tersedia"
                txtProfilTukangStatus.setTextColor(
                    ContextCompat.getColor(requireContext(), R.color.md_theme_primary)
                )
            } else {
                txtProfilTukangStatus.text = "Tidak Tersedia"
                txtProfilTukangStatus.setTextColor(
                    ContextCompat.getColor(requireContext(), R.color.md_theme_error)
                )
            }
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
