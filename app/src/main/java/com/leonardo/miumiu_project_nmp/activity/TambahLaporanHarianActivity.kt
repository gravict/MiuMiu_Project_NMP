package com.leonardo.miumiu_project_nmp.Activity

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.leonardo.miumiu_project_nmp.databinding.ActivityTambahLaporanHarianBinding

class TambahLaporanHarianActivity : AppCompatActivity() {

    private lateinit var binding: ActivityTambahLaporanHarianBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityTambahLaporanHarianBinding.inflate(layoutInflater)
        setContentView(binding.root)
    }
}
