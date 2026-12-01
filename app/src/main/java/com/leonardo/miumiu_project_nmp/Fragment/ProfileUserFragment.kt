package com.leonardo.miumiu_project_nmp.Fragment

import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.os.BundleCompat
import com.leonardo.miumiu_project_nmp.Class.Pengguna
import com.leonardo.miumiu_project_nmp.R
import com.leonardo.miumiu_project_nmp.databinding.FragmentBerandaBinding
import com.leonardo.miumiu_project_nmp.databinding.FragmentProfilUserBinding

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

        binding.etProfilUserNama.setText(user.nama)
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