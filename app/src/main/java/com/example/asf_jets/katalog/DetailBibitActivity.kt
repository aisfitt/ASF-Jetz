package com.example.asf_jets.katalog

import android.content.Intent
import android.os.Bundle
import android.view.MenuItem
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.asf_jets.R
import com.example.asf_jets.databinding.ActivityDetailBibitBinding
import com.example.asf_jets.pesanan.PemesananActivity
import kotlinx.coroutines.launch
import java.util.Locale

class DetailBibitActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDetailBibitBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        binding = ActivityDetailBibitBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        setSupportActionBar(binding.toolbar)
        supportActionBar?.apply {
            title = "Detail Bibit"
            setDisplayHomeAsUpEnabled(true)
            setDisplayShowHomeEnabled(true)
            setHomeAsUpIndicator(R.drawable.ic_back)
        }

        val bibit = DataBibit.cariByNama(intent.getStringExtra(EXTRA_NAMA).orEmpty())
        if (bibit == null) {
            finish()
            return
        }

        binding.ivBibit.muatGambarBibit(bibit, paddingDp = 48)
        binding.tvNama.text = bibit.nama
        lifecycleScope.launch {
            try {
                val u = com.example.asf_jets.data.api.SupabaseApiClient.apiService
                    .getUlasan("created_at.desc").filter { it.nama_bibit == bibit.nama }
                binding.tvRating.text = if (u.isEmpty()) "Belum ada ulasan" else
                    "★ %.1f · %d ulasan · Lihat semua".format(u.map { it.rating }.average(), u.size)
            } catch (e: Exception) {
                binding.tvRating.text = ""
            }
        }
        binding.tvRating.setOnClickListener {
            startActivity(
                Intent(this, com.example.asf_jets.ulasan.UlasanActivity::class.java)
                    .putExtra("extra_nama_bibit", bibit.nama)
            )
        }
        binding.tvVarietas.text = bibit.varietas
        binding.tvUmur.text = bibit.umur
        binding.tvHarga.text = bibit.harga
        binding.tvStok.text = "${String.format(Locale.forLanguageTag("id-ID"), "%,d", bibit.stok)} bibit"
        binding.tvDeskripsi.text = buatDeskripsi(bibit)

        binding.btnPesan.setOnClickListener {
            val intent = Intent(this, PemesananActivity::class.java)
            intent.putExtra(PemesananActivity.EXTRA_NAMA, bibit.nama)
            startActivity(intent)
        }
    }

    // Deskripsi sementara, bisa diganti dengan data asli dari web Berkah Palma
    private fun buatDeskripsi(bibit: Bibit): String {
        return "Bibit kelapa sawit varietas ${bibit.varietas} berumur ${bibit.umur}, " +
                "tersedia ${bibit.stok} bibit. Cocok untuk kebun sawit swadaya yang ingin " +
                "memulai penanaman atau peremajaan dengan bibit berkualitas.\n\n" +
                "Pilih jumlah bibit dan isi data pengiriman pada halaman pemesanan. " +
                "Status pesanan dapat dipantau di menu Pesanan."
    }

    override fun onResume() {
        super.onResume()
        lifecycleScope.launch {
            DataBibit.muat()
            val b = DataBibit.cariByNama(intent.getStringExtra(EXTRA_NAMA).orEmpty()) ?: return@launch
            binding.tvStok.text = "${String.format(Locale.forLanguageTag("id-ID"), "%,d", b.stok)} bibit"
            binding.tvDeskripsi.text = buatDeskripsi(b)
            binding.btnPesan.isEnabled = b.stok > 0
            binding.btnPesan.text = if (b.stok > 0) "Pesan Sekarang" else "Stok Habis"
        }
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            android.R.id.home -> {
                onBackPressedDispatcher.onBackPressed()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    companion object {
        const val EXTRA_NAMA = "extra_nama"
    }
}