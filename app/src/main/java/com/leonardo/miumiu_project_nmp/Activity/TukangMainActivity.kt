package com.leonardo.miumiu_project_nmp.Activity

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.leonardo.miumiu_project_nmp.databinding.ActivityTukangMainBinding
import com.leonardo.miumiu_project_nmp.databinding.ActivityUserMainBinding

class TukangMainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityTukangMainBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityTukangMainBinding.inflate(layoutInflater)
        setContentView(binding.root)



    }
}