package com.leonardo.miumiu_project_nmp.Class

class Ulasan(
    val id: Int,
    val id_pesanan: Int,
    val id_pelanggan: Int,
    val nama_pelanggan: String,
    val id_tukang: Int,
    val rating: Int,
    val komentar: String,
    val dibuat_pada: String,
    val deskripsi_pekerjaan: String
)