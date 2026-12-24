package com.example.asf_jets.katalog

import java.util.Locale

object DataBibit {

    val semua = listOf(
        Bibit("Bibit Sawit DxP Simalungun", "DxP Simalungun (PPKS)", "10-12 Bulan", "Rp 50.000", 1200, unggulan = true),
        Bibit("Bibit Sawit DxP PPKS 540", "DxP PPKS 540 (PPKS)", "10-12 Bulan", "Rp 50.000", 1000, unggulan = true),
        Bibit("Bibit Sawit DxP Yangambi", "DxP Yangambi (PPKS)", "10-12 Bulan", "Rp 50.000", 800),
        Bibit("Bibit Sawit DxP Socfindo", "DxP Socfindo", "10-12 Bulan", "Rp 50.000", 900),
        Bibit("Bibit Sawit DxP Lonsum", "DxP Lonsum", "10-12 Bulan", "Rp 50.000", 700),
        Bibit("Bibit Sawit DxP Dami Mas", "DxP Dami Mas", "10-12 Bulan", "Rp 50.000", 600)
    )

    fun cariByNama(nama: String): Bibit? = semua.firstOrNull { it.nama == nama }

    // "Rp 25.000" -> 25000
    fun hargaAngka(bibit: Bibit): Long = bibit.harga.filter { it.isDigit() }.toLong()

    // 25000 -> "Rp 25.000"
    fun formatRupiah(angka: Long): String =
        "Rp " + String.format(Locale.forLanguageTag("id-ID"), "%,d", angka)
}