package com.leonardo.miumiu_project_nmp.Class

import android.os.Parcel
import android.os.Parcelable

data class Tukang(
    val id_pengguna: Int,
    val id_tukang: Int,
    val id_kategori: Int,
    val nama: String,
    val email: String,
    val no_hp: String,
    val alamat_url: String,
    val lng: Double,
    val lat: Double,
    val bio: String,
    val lama_pengalaman: Int,
    val tarif_dasar: Double,
    val status_tersedia: Int,
    val rata_rata_rating: Double,
    val kategori_id: Int,
    val nama_kategori: String,
    val jarak_km: Double
) : Parcelable {

    override fun describeContents(): Int {
        return 0
    }

    override fun writeToParcel(dest: Parcel, flags: Int) {
        dest.writeInt(id_pengguna)
        dest.writeInt(id_tukang)
        dest.writeInt(id_kategori)
        dest.writeString(nama)
        dest.writeString(email)
        dest.writeString(no_hp)
        dest.writeString(alamat_url)
        dest.writeDouble(lng)
        dest.writeDouble(lat)
        dest.writeString(bio)
        dest.writeInt(lama_pengalaman)
        dest.writeDouble(tarif_dasar)
        dest.writeInt(status_tersedia)
        dest.writeDouble(rata_rata_rating)
        dest.writeInt(kategori_id)
        dest.writeString(nama_kategori)
        dest.writeDouble(jarak_km)
    }

    constructor(parcel: Parcel) : this(
        parcel.readInt(),
        parcel.readInt(),
        parcel.readInt(),
        parcel.readString() ?: "",
        parcel.readString() ?: "",
        parcel.readString() ?: "",
        parcel.readString() ?: "",
        parcel.readDouble(),
        parcel.readDouble(),
        parcel.readString() ?: "",
        parcel.readInt(),
        parcel.readDouble(),
        parcel.readInt(),
        parcel.readDouble(),
        parcel.readInt(),
        parcel.readString() ?: "",
        parcel.readDouble()
    )

    companion object CREATOR : Parcelable.Creator<Tukang> {
        override fun createFromParcel(parcel: Parcel) = Tukang(parcel)
        override fun newArray(size: Int): Array<Tukang?> = arrayOfNulls(size)
    }
}
