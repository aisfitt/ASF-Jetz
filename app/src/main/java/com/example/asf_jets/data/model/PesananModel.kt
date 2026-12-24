package com.example.asf_jets.data.model

import com.example.asf_jets.pesanan.Pesanan
import androidx.room.Entity
import androidx.room.PrimaryKey

// Bentuk data pesanan di tabel Supabase
@Entity(tableName = "pesanan")
data class PesananModel(
    @PrimaryKey val id: String,
    val nama_bibit: String,
    val jumlah: Int,
    val total: Long,
    val penerima: String,
    val nomor_wa: String,
    val alamat: String,
    val catatan: String,
    val status: Int,
    val username: String,
    val waktu: Long
)

// Body untuk mengubah status saja (PATCH)
data class StatusRequest(
    val status: Int
)

// Data Supabase -> data yang dipakai tampilan
fun keTampilan(m: PesananModel): Pesanan {
    return Pesanan(
        id = m.id,
        namaBibit = m.nama_bibit,
        jumlah = m.jumlah,
        total = m.total,
        penerima = m.penerima,
        nomorWa = m.nomor_wa,
        alamat = m.alamat,
        catatan = m.catatan,
        status = m.status,
        waktu = m.waktu
    )
}

// Data tampilan -> data yang dikirim ke Supabase
fun keSupabase(p: Pesanan, username: String): PesananModel {
    return PesananModel(
        id = p.id,
        nama_bibit = p.namaBibit,
        jumlah = p.jumlah,
        total = p.total,
        penerima = p.penerima,
        nomor_wa = p.nomorWa,
        alamat = p.alamat,
        catatan = p.catatan,
        status = p.status,
        username = username,
        waktu = p.waktu
    )


}