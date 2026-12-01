package com.leonardo.miumiu_project_nmp.Activity

import android.content.Context
import android.content.SharedPreferences
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.viewpager2.widget.ViewPager2
import com.leonardo.miumiu_project_nmp.Adapter.ViewPagerAdapter
import com.leonardo.miumiu_project_nmp.Class.Pengguna
import com.leonardo.miumiu_project_nmp.Fragment.BerandaFragment
import com.leonardo.miumiu_project_nmp.R
import com.leonardo.miumiu_project_nmp.databinding.ActivityUserMainBinding

class UserMainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityUserMainBinding
    val fragments: ArrayList<Fragment> = ArrayList()
    lateinit var user: Pengguna

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityUserMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        user = intent.getParcelableExtra("EXTRA_PENGGUNA")!!

        var sharedFile = "Tukangku"
        var shared: SharedPreferences = getSharedPreferences(sharedFile, Context.MODE_PRIVATE)
        var editor: SharedPreferences.Editor = shared.edit()

        editor.putString("USER_LAT", user.lat.toString())
        editor.putString("USER_LNG", user.lng.toString())
        editor.putString("USER_NAME", user.nama)
        editor.apply()


        fragments.add(BerandaFragment())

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