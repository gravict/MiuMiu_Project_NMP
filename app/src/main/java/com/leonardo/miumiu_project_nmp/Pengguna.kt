package com.leonardo.miumiu_project_nmp

import android.os.Parcel
import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class Pengguna(
    val nama: String,
    val email: String,
    val no_hp: String,
    val peran: String,
    val alamat_url: String,
    val lng: Double,
    val lat: Double
) : Parcelable {
    override fun describeContents(): Int {
        TODO("Not yet implemented")
    }

    override fun writeToParcel(dest: Parcel, flags: Int) {
        TODO("Not yet implemented")
    }
}
