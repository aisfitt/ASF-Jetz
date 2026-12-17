package com.example.asf_jets.pesanan

import android.content.Intent
import android.os.Bundle
import androidx.activity.OnBackPressedCallback
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.asf_jets.BaseActivity
import com.example.asf_jets.databinding.ActivityPesananDibuatBinding
import com.example.asf_jets.katalog.DataBibit

class PesananDibuatActivity : AppCompatActivity() {

    private lateinit var binding: ActivityPesananDibuatBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        binding = ActivityPesananDibuatBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Data pesanan dikirim dari PemesananActivity lewat Intent
        val id = intent.getStringExtra(EXTRA_ID).orEmpty()
        val namaBibit = intent.getStringExtra(EXTRA_BIBIT).orEmpty()
        val jumlah = intent.getIntExtra(EXTRA_JUMLAH, 0)
        val total = intent.getLongExtra(EXTRA_TOTAL, 0L)
        val penerima = intent.getStringExtra(EXTRA_PENERIMA).orEmpty()
        val alamat = intent.getStringExtra(EXTRA_ALAMAT).orEmpty()

        if (id.isEmpty()) {
            finish()
            return
        }

        binding.tvIdPesanan.text = "No. Pesanan: $id"
        binding.ivQrCode.setImageBitmap(QrHelper.createQR(id))
        binding.tvRingkasan.text = "$namaBibit\n" +
                "$jumlah bibit · ${DataBibit.formatRupiah(total)}\n" +
                "Penerima: $penerima\n" +
                "Alamat: $alamat"

        binding.btnLihatStatus.setOnClickListener {
            startActivity(Intent(this, StatusPesananActivity::class.java))
            finish()
        }
        binding.btnHome.setOnClickListener { kembaliKeHome() }

        // Tombol Back diarahkan ke Home
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                kembaliKeHome()
            }
        })
    }

    private fun kembaliKeHome() {
        val intent = Intent(this, BaseActivity::class.java)
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
        startActivity(intent)
        finish()
    }

    companion object {
        const val EXTRA_ID = "extra_id"
        const val EXTRA_BIBIT = "extra_bibit"
        const val EXTRA_JUMLAH = "extra_jumlah"
        const val EXTRA_TOTAL = "extra_total"
        const val EXTRA_PENERIMA = "extra_penerima"
        const val EXTRA_ALAMAT = "extra_alamat"
    }
}