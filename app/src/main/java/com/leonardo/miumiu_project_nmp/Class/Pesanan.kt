package com.leonardo.miumiu_project_nmp.Class

import android.os.Parcel
import android.os.Parcelable

data class Pesanan(
    val id: Int,
    val id_pelanggan: Int,
    val id_tukang: Int,
    val id_kategori: Int,
    val tanggal_mulai: String,
    val estimasi_durasi_hari: Int,
    val alamat_kerja: String,
    val deskripsi_pekerjaan: String,
    val total_biaya: Double,
    val metode_pembayaran: String,
    val status_pembayaran: String,
    val persentase_progres: Int,
    val status_pesanan: String,
    val dibuat_pada: String,
    val nama_tukang: String,
    val nama_pelanggan: String,
    val nama_kategori: String,
    val no_hp_tukang: String,
    val no_hp_pelanggan: String,
    val jarak_km: Double
) : Parcelable {

    override fun describeContents(): Int {
        return 0
    }

    override fun writeToParcel(dest: Parcel, flags: Int) {
        dest.writeInt(id)
        dest.writeInt(id_pelanggan)
        dest.writeInt(id_tukang)
        dest.writeInt(id_kategori)
        dest.writeString(tanggal_mulai)
        dest.writeInt(estimasi_durasi_hari)
        dest.writeString(alamat_kerja)
        dest.writeString(deskripsi_pekerjaan)
        dest.writeDouble(total_biaya)
        dest.writeString(metode_pembayaran)
        dest.writeString(status_pembayaran)
        dest.writeInt(persentase_progres)
        dest.writeString(status_pesanan)
        dest.writeString(dibuat_pada)
        dest.writeString(nama_tukang)
        dest.writeString(nama_pelanggan)
        dest.writeString(nama_kategori)
        dest.writeString(no_hp_tukang)
        dest.writeString(no_hp_pelanggan)
        dest.writeDouble(jarak_km)
    }

    constructor(parcel: Parcel) : this(
        parcel.readInt(),
        parcel.readInt(),
        parcel.readInt(),
        parcel.readInt(),
        parcel.readString() ?: "",
        parcel.readInt(),
        parcel.readString() ?: "",
        parcel.readString() ?: "",
        parcel.readDouble(),
        parcel.readString() ?: "",
        parcel.readString() ?: "",
        parcel.readInt(),
        parcel.readString() ?: "",
        parcel.readString() ?: "",
        parcel.readString() ?: "",
        parcel.readString() ?: "",
        parcel.readString() ?: "",
        parcel.readString() ?: "",
        parcel.readString() ?: "",
        parcel.readDouble()
    )

    companion object CREATOR : Parcelable.Creator<Pesanan> {
        override fun createFromParcel(parcel: Parcel): Pesanan {
            return Pesanan(parcel)
        }

        override fun newArray(size: Int): Array<Pesanan?> {
            return arrayOfNulls(size)
        }
    }
}