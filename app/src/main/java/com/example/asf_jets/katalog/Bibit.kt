package com.example.asf_jets.katalog

data class Bibit(
    val nama: String,
    val varietas: String,
    val umur: String,
    val harga: String,
    val stok: Int,
    val gambar: String? = null,
    val unggulan: Boolean = false
)