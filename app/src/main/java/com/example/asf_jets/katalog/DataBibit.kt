package com.example.asf_jets.katalog

import com.example.asf_jets.data.api.SupabaseApiClient
import kotlinx.coroutines.CancellationException
import java.util.Locale

object DataBibit {

    // Salinan data terakhir dari Supabase (dipakai Detail Bibit dan Pemesanan)
    var semua: List<Bibit> = emptyList()
        private set

    // Ambil data dari Supabase. Mengembalikan true kalau berhasil.
    suspend fun muat(): Boolean {
        return try {
            val hasil = SupabaseApiClient.apiService.getBibit("nama.asc")
            semua = hasil.map {
                Bibit(
                    nama = it.nama,
                    varietas = it.varietas,
                    umur = it.umur,
                    harga = formatRupiah(it.harga),
                    stok = it.stok,
                    gambar = it.gambar,
                    unggulan = it.unggulan
                )
            }
            true
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            false
        }
    }

    fun cariByNama(nama: String): Bibit? = semua.firstOrNull { it.nama == nama }

    // "Rp 50.000" -> 50000
    fun hargaAngka(bibit: Bibit): Long = bibit.harga.filter { it.isDigit() }.toLong()

    // 50000 -> "Rp 50.000"
    fun formatRupiah(angka: Long): String =
        "Rp " + String.format(Locale.forLanguageTag("id-ID"), "%,d", angka)
}