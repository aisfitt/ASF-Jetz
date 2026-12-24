package com.example.asf_jets.ulasan

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.asf_jets.data.model.UlasanModel
import com.example.asf_jets.databinding.ItemUlasanBinding

class UlasanAdapter(
    private val usernameSaatIni: String,
    private val onUbah: (UlasanModel) -> Unit,
    private val onHapus: (UlasanModel) -> Unit
) : RecyclerView.Adapter<UlasanAdapter.UlasanViewHolder>() {

    private val daftarUlasan = ArrayList<UlasanModel>()

    // ViewHolder: memegang view satu item (lewat ViewBinding)
    class UlasanViewHolder(val binding: ItemUlasanBinding) :
        RecyclerView.ViewHolder(binding.root)

    // Membuat ViewHolder dari item_ulasan.xml
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): UlasanViewHolder {
        val binding = ItemUlasanBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return UlasanViewHolder(binding)
    }

    // Mengisi data ke view sesuai posisi
    override fun onBindViewHolder(holder: UlasanViewHolder, position: Int) {
        val ulasan = daftarUlasan[position]
        holder.binding.tvNama.text = ulasan.nama
        holder.binding.ratingItem.rating = ulasan.rating
        holder.binding.tvKomentar.text = ulasan.komentar

        // Ubah dan Hapus hanya untuk ulasan milik sendiri
        val milikSendiri = ulasan.nama == usernameSaatIni
        holder.binding.llAksi.visibility = if (milikSendiri) View.VISIBLE else View.GONE
        holder.binding.btnUbah.setOnClickListener { onUbah(ulasan) }
        holder.binding.btnHapus.setOnClickListener { onHapus(ulasan) }

        holder.binding.tvAvatar.text = ulasan.nama.take(1).uppercase()
        val nilai = String.format(java.util.Locale.forLanguageTag("id-ID"), "%.1f", ulasan.rating)
        holder.binding.tvBibit.text =
            listOfNotNull("★ $nilai", ulasan.nama_bibit).joinToString(" · ")
    }

    // Jumlah item
    override fun getItemCount(): Int = daftarUlasan.size

    // Mengisi seluruh daftar (hasil GET dari Supabase)
    fun isiData(data: List<UlasanModel>) {
        daftarUlasan.clear()
        daftarUlasan.addAll(data)
        notifyDataSetChanged()
    }

    // Rata-rata rating semua ulasan (0 jika belum ada)
    fun hitungRataRata(): Float {
        if (daftarUlasan.isEmpty()) return 0f
        return daftarUlasan.map { it.rating }.average().toFloat()
    }
}