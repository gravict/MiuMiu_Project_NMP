package com.leonardo.miumiu_project_nmp.Activity

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.Fragment
import androidx.viewpager2.widget.ViewPager2
import com.leonardo.miumiu_project_nmp.Adapter.ViewPagerAdapter
import com.leonardo.miumiu_project_nmp.Class.Pengguna
import com.leonardo.miumiu_project_nmp.Class.Tukang
import com.leonardo.miumiu_project_nmp.Fragment.PekerjaanAktifFragment
import com.leonardo.miumiu_project_nmp.Fragment.PesananMasukFragment
import com.leonardo.miumiu_project_nmp.Fragment.ProfileTukangFragment
import com.leonardo.miumiu_project_nmp.R
import com.leonardo.miumiu_project_nmp.databinding.ActivityTukangMainBinding

class TukangMainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityTukangMainBinding
    val fragments: ArrayList<Fragment> = ArrayList()
    lateinit var user: Pengguna
    lateinit var tukang: Tukang

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        binding = ActivityTukangMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0)
            insets
        }

        user = intent.getParcelableExtra("EXTRA_PENGGUNA")!!
        tukang = intent.getParcelableExtra("EXTRA_TUKANG")!!

        fragments.add(PesananMasukFragment.newInstance(user, tukang))
        fragments.add(PekerjaanAktifFragment.newInstance(user, tukang))
        fragments.add(ProfileTukangFragment.newInstance(user, tukang))

        binding.viewPager.adapter = ViewPagerAdapter(this, fragments)

        // Bottom Navigation diklik
        binding.bottomNav.setOnItemSelectedListener {
            binding.viewPager.currentItem = when (it.itemId) {
                R.id.itemPesananMasuk -> 0
                R.id.itemPekerjaan -> 1
                R.id.itemProfil -> 2
                else -> 0
            }
            true
        }

        // Handle jika ViewPager digeser
        binding.viewPager.registerOnPageChangeCallback(
            object : ViewPager2.OnPageChangeCallback() {
                override fun onPageSelected(position: Int) {
                    binding.bottomNav.menu.getItem(position).isChecked = true
                }
            }
        )
    }
}