package com.example.asf_jets.ulasan

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.asf_jets.R
import com.example.asf_jets.data.api.SupabaseApiClient
import com.example.asf_jets.data.model.UlasanModel
import com.example.asf_jets.databinding.ActivityUlasanBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.launch
import java.util.Locale

class UlasanActivity : AppCompatActivity() {

    private lateinit var binding: ActivityUlasanBinding
    private lateinit var adapter: UlasanAdapter
    private val api = SupabaseApiClient.apiService

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityUlasanBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            insets
        }

        setSupportActionBar(binding.toolbar)
        supportActionBar?.apply {
            title = "Ulasan Customer"
            setDisplayHomeAsUpEnabled(true)
            setHomeAsUpIndicator(R.drawable.ic_back)
        }

        val username = getSharedPreferences("UserPref", Context.MODE_PRIVATE)
            .getString("username", "") ?: ""
        adapter = UlasanAdapter(username, { ubah(it) }, { konfirmasiHapus(it) })
        binding.rvUlasan.layoutManager = LinearLayoutManager(this)
        binding.rvUlasan.adapter = adapter
    }

    override fun onResume() {
        super.onResume()
        muat()
    }

    private fun muat() {
        val filter = intent.getStringExtra(EXTRA_NAMA_BIBIT)
        lifecycleScope.launch {
            try {
                val data = api.getUlasan("created_at.desc")
                    .filter { filter == null || it.nama_bibit == filter }
                adapter.isiData(data)
                val rata = adapter.hitungRataRata()
                binding.tvRata.text = String.format(Locale.forLanguageTag("id-ID"), "%.1f", rata)
                binding.rbRata.rating = rata
                binding.tvJumlah.text =
                    if (data.isEmpty()) "Belum ada ulasan" else "${data.size} ulasan pembeli"
            } catch (e: Exception) {
                Toast.makeText(this@UlasanActivity, "Gagal memuat ulasan", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun ubah(u: UlasanModel) {
        startActivity(
            Intent(this, TulisUlasanActivity::class.java)
                .putExtra(TulisUlasanActivity.EXTRA_ID_PESANAN, u.pesanan_id)
                .putExtra(TulisUlasanActivity.EXTRA_NAMA_BIBIT, u.nama_bibit)
                .putExtra(TulisUlasanActivity.EXTRA_ID_ULASAN, u.id ?: -1L)
                .putExtra(TulisUlasanActivity.EXTRA_RATING, u.rating)
                .putExtra(TulisUlasanActivity.EXTRA_KOMENTAR, u.komentar)
        )
    }

    private fun konfirmasiHapus(u: UlasanModel) {
        MaterialAlertDialogBuilder(this)
            .setTitle("Hapus Ulasan")
            .setMessage("Yakin ingin menghapus ulasan ini?")
            .setPositiveButton("Ya") { _, _ ->
                lifecycleScope.launch {
                    try {
                        if (api.hapusUlasan("eq.${u.id}").isSuccessful) muat()
                    } catch (e: Exception) {
                        Toast.makeText(this@UlasanActivity, "Gagal menghapus", Toast.LENGTH_SHORT).show()
                    }
                }
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }

    companion object {
        const val EXTRA_NAMA_BIBIT = "extra_nama_bibit"
    }
}