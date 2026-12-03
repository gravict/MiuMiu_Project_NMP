package com.leonardo.miumiu_project_nmp.Activity

import android.content.Context
import android.content.SharedPreferences
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.Fragment
import androidx.viewpager2.widget.ViewPager2
import com.leonardo.miumiu_project_nmp.Adapter.ViewPagerAdapter
import com.leonardo.miumiu_project_nmp.Class.Pengguna
import com.leonardo.miumiu_project_nmp.Fragment.BerandaFragment
import com.leonardo.miumiu_project_nmp.Fragment.PesananFragment
import com.leonardo.miumiu_project_nmp.Fragment.ProfileUserFragment
import com.leonardo.miumiu_project_nmp.R
import com.leonardo.miumiu_project_nmp.databinding.ActivityUserMainBinding

class UserMainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityUserMainBinding
    val fragments: ArrayList<Fragment> = ArrayList()
    lateinit var user: Pengguna

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        binding = ActivityUserMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0)
            insets
        }

        user = intent.getParcelableExtra("EXTRA_PENGGUNA")!!

        fragments.add(BerandaFragment.newInstance(user))
        fragments.add(PesananFragment.newInstance(user))
        fragments.add(ProfileUserFragment.newInstance(user))

        binding.viewPager.adapter = ViewPagerAdapter(this, fragments)

        //handle jika pager diswipe
        //update state active dari bottomNav = posisi pager
        binding.viewPager.registerOnPageChangeCallback(
            object: ViewPager2.OnPageChangeCallback() {
                override fun onPageSelected(position: Int) {
                    val itemId = binding.bottomNav.menu.getItem(position).itemId
                    binding.bottomNav.selectedItemId = itemId
                }
            } )

        //handle jika bottom menu diklik
        //lalu update halaman viewpager sesuai posis menu aktif di bottom nav
        binding.bottomNav.setOnItemSelectedListener {
            binding.viewPager.currentItem = when(it.itemId) {
                R.id.itemBeranda -> 0
                R.id.itemPesanan -> 1
                R.id.itemProfil -> 2
                else -> 0 // default to home
            }
            true
        }






    }
}