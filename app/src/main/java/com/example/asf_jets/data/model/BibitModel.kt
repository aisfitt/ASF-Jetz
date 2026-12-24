package com.example.asf_jets.data.model

data class BibitModel(
    val nama: String,
    val varietas: String,
    val umur: String,
    val harga: Long,
    val stok: Int,
    val gambar: String? = null,
    val unggulan: Boolean = false
)