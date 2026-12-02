package com.leonardo.miumiu_project_nmp.Fragment

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.os.BundleCompat
import com.leonardo.miumiu_project_nmp.Class.Pengguna
import com.leonardo.miumiu_project_nmp.Class.Pesanan
import com.leonardo.miumiu_project_nmp.Class.Tukang
import com.leonardo.miumiu_project_nmp.R
import com.leonardo.miumiu_project_nmp.databinding.FragmentPesananMasukBinding
import com.leonardo.miumiu_project_nmp.databinding.FragmentProfilTukangBinding
import com.leonardo.miumiu_project_nmp.databinding.FragmentProfilUserBinding

class ProfileTukangFragment : Fragment() {
    private lateinit var binding: FragmentProfilTukangBinding
    lateinit var user: Pengguna
    private lateinit var tukang: Tukang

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