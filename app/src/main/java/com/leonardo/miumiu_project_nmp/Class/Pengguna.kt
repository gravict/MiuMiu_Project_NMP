package com.leonardo.miumiu_project_nmp.Class

import android.os.Parcel
import android.os.Parcelable

data class Pengguna(
    val id: Int,
    var nama: String,
    val email: String,
    var no_hp: String,
    val peran: String,
    var alamat_url: String,
    var lng: Double,
    var lat: Double
) : Parcelable {

    override fun describeContents(): Int {
        return 0
    }

    override fun writeToParcel(dest: Parcel, flags: Int) {
        dest.writeInt(id)
        dest.writeString(nama)
        dest.writeString(email)
        dest.writeString(no_hp)
        dest.writeString(peran)
        dest.writeString(alamat_url)
        dest.writeDouble(lng)
        dest.writeDouble(lat)
    }

    constructor(parcel: Parcel) : this(
        parcel.readInt(),
        parcel.readString() ?: "",
        parcel.readString() ?: "",
        parcel.readString() ?: "",
        parcel.readString() ?: "",
        parcel.readString() ?: "",
        parcel.readDouble(),
        parcel.readDouble()
    )

    companion object CREATOR : Parcelable.Creator<Pengguna> {
        override fun createFromParcel(parcel: Parcel) = Pengguna(parcel)
        override fun newArray(size: Int): Array<Pengguna?> = arrayOfNulls(size)
    }
}
