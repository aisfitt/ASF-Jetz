package com.example.asf_jets.data.model

data class UlasanModel(
    val id: Long? = null,
    val nama: String,
    val rating: Float,
    val komentar: String,
    val pesanan_id: String? = null,
    val nama_bibit: String? = null
)