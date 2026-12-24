package com.example.asf_jets.ulasan

import android.content.Context
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.asf_jets.R
import com.example.asf_jets.data.api.SupabaseApiClient
import com.example.asf_jets.data.model.UlasanModel
import com.example.asf_jets.databinding.ActivityTulisUlasanBinding
import kotlinx.coroutines.launch

class TulisUlasanActivity : AppCompatActivity() {

    private lateinit var binding: ActivityTulisUlasanBinding
    private val api = SupabaseApiClient.apiService

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityTulisUlasanBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            insets
        }

        val idUlasan = intent.getLongExtra(EXTRA_ID_ULASAN, -1L)
        setSupportActionBar(binding.toolbar)
        supportActionBar?.apply {
            title = if (idUlasan == -1L) "Beri Ulasan" else "Ubah Ulasan"
            setDisplayHomeAsUpEnabled(true)
            setHomeAsUpIndicator(R.drawable.ic_back)
        }

        val idPesanan = intent.getStringExtra(EXTRA_ID_PESANAN)
        val namaBibit = intent.getStringExtra(EXTRA_NAMA_BIBIT)
        binding.tvNamaBibit.text = namaBibit.orEmpty()
        binding.ratingBar.setOnRatingBarChangeListener { _, nilai, _ ->
            binding.tvNilai.text =
                String.format(java.util.Locale.forLanguageTag("id-ID"), "%.1f", nilai)
        }
        binding.ratingBar.rating = intent.getFloatExtra(EXTRA_RATING, 0f)
        binding.etUlasan.setText(intent.getStringExtra(EXTRA_KOMENTAR).orEmpty())

        binding.btnKirim.setOnClickListener {
            val rating = binding.ratingBar.rating
            val komentar = binding.etUlasan.text.toString().trim()
            if (rating == 0f) {
                pesan("Pilih rating terlebih dahulu")
                return@setOnClickListener
            }
            if (komentar.isEmpty()) {
                binding.etUlasan.error = "Ulasan tidak boleh kosong!"
                return@setOnClickListener
            }

            val username = getSharedPreferences("UserPref", Context.MODE_PRIVATE)
                .getString("username", "") ?: ""
            val ulasan = UlasanModel(
                nama = username, rating = rating, komentar = komentar,
                pesanan_id = idPesanan, nama_bibit = namaBibit
            )
            binding.btnKirim.isEnabled = false
            lifecycleScope.launch {
                try {
                    val response = if (idUlasan == -1L) api.tambahUlasan(ulasan)
                    else api.ubahUlasan("eq.$idUlasan", ulasan)
                    if (response.isSuccessful) {
                        pesan("Terima kasih atas ulasannya")
                        finish()
                        return@launch
                    }
                    pesan(
                        if (response.code() == 409) "Pesanan ini sudah diulas"
                        else "Gagal menyimpan (kode ${response.code()})"
                    )
                } catch (e: Exception) {
                    pesan("Tidak dapat terhubung ke server")
                }
                binding.btnKirim.isEnabled = true
            }
        }
    }

    private fun pesan(teks: String) = Toast.makeText(this, teks, Toast.LENGTH_SHORT).show()

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }

    companion object {
        const val EXTRA_ID_PESANAN = "extra_id_pesanan"
        const val EXTRA_NAMA_BIBIT = "extra_nama_bibit"
        const val EXTRA_ID_ULASAN = "extra_id_ulasan"
        const val EXTRA_RATING = "extra_rating"
        const val EXTRA_KOMENTAR = "extra_komentar"
    }
}