package com.example.asf_jets.katalog

import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.Filter
import android.widget.Filterable
import androidx.recyclerview.widget.RecyclerView
import com.example.asf_jets.databinding.ItemBibitBinding
import java.util.Locale

class BibitAdapter(
    dataAwal: List<Bibit>,
    private val onItemClick: (Bibit) -> Unit
) : RecyclerView.Adapter<BibitAdapter.BibitViewHolder>(), Filterable {

    // Daftar lengkap (sumber data) dan daftar yang sedang ditampilkan (hasil filter)
    private val semuaBibit = ArrayList(dataAwal)
    private var tampilBibit = ArrayList(dataAwal)

    private var varietasAktif = ""   // varietas dari Chip ("" = semua)
    private var kataCari = ""        // kata dari SearchView

    // Dipanggil setelah filter selesai, mengirim jumlah hasil
    var onHasilFilter: ((Int) -> Unit)? = null

    class BibitViewHolder(val binding: ItemBibitBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BibitViewHolder {
        val binding = ItemBibitBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return BibitViewHolder(binding)
    }

    override fun onBindViewHolder(holder: BibitViewHolder, position: Int) {
        val bibit = tampilBibit[position]
        val stok = String.format(Locale.forLanguageTag("id-ID"), "%,d", bibit.stok)

        holder.binding.tvNamaBibit.text = bibit.nama
        holder.binding.tvVarietas.text = bibit.varietas
        holder.binding.tvUmur.text = bibit.umur
        holder.binding.tvHarga.text = bibit.harga
        holder.binding.tvStok.text = "Stok $stok bibit"

        // Ketuk kartu -> Detail Bibit
        holder.binding.root.setOnClickListener { onItemClick(bibit) }
    }

    override fun getItemCount(): Int = tampilBibit.size

    // Titik masuk pencarian dari SearchView
    fun cari(kata: String) {
        kataCari = kata
        filter.filter(kata)
    }

    // Titik masuk filter dari ChipGroup
    fun filterVarietas(varietas: String) {
        varietasAktif = varietas
        filter.filter(kataCari)
    }

    override fun getFilter(): Filter = object : Filter() {
        override fun performFiltering(constraint: CharSequence?): FilterResults {
            val kata = constraint?.toString().orEmpty().trim().lowercase()
            val hasil = ArrayList<Bibit>()

            for (bibit in semuaBibit) {
                val cocokVarietas = varietasAktif.isEmpty() ||
                        bibit.varietas.contains(varietasAktif, ignoreCase = true)
                val cocokKata = kata.isEmpty() ||
                        bibit.nama.lowercase().contains(kata) ||
                        bibit.varietas.lowercase().contains(kata) ||
                        bibit.umur.lowercase().contains(kata)

                if (cocokVarietas && cocokKata) {
                    hasil.add(bibit)
                }
            }

            return FilterResults().apply {
                values = hasil
                count = hasil.size
            }
        }

        @Suppress("UNCHECKED_CAST")
        override fun publishResults(constraint: CharSequence?, results: FilterResults?) {
            tampilBibit = results?.values as? ArrayList<Bibit> ?: ArrayList()
            notifyDataSetChanged()
            onHasilFilter?.invoke(tampilBibit.size)
        }
    }
}