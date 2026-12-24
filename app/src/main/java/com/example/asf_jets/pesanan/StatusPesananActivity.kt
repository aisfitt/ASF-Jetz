package com.example.asf_jets.pesanan

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.MenuItem
import android.view.View
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.asf_jets.BaseActivity
import com.example.asf_jets.R
import com.example.asf_jets.data.api.SupabaseApiClient
import com.example.asf_jets.data.model.StatusRequest
import com.example.asf_jets.data.model.keTampilan
import com.example.asf_jets.databinding.ActivityStatusPesananBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.launch
import android.view.Menu
import android.widget.ImageView
import androidx.activity.result.contract.ActivityResultContracts
import com.example.asf_jets.data.AppDatabase
import com.google.android.material.snackbar.Snackbar

class StatusPesananActivity : AppCompatActivity() {

    private lateinit var binding: ActivityStatusPesananBinding
    private lateinit var statusAdapter: StatusAdapter

    private val api = SupabaseApiClient.apiService
    private lateinit var db: AppDatabase
    private var username = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        binding = ActivityStatusPesananBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        setSupportActionBar(binding.toolbar)
        supportActionBar?.apply {
            title = "Status Pesanan"
            setDisplayHomeAsUpEnabled(true)
            setDisplayShowHomeEnabled(true)
            setHomeAsUpIndicator(R.drawable.ic_back)
        }

        username = getSharedPreferences("UserPref", Context.MODE_PRIVATE)
            .getString("username", "") ?: ""

        statusAdapter = StatusAdapter(
            onAksi = { pesanan -> aksiPesanan(pesanan) },
            onHapus = { pesanan -> konfirmasiHapus(pesanan) },
            onQr = { pesanan -> tampilkanQr(pesanan) }
        )
        binding.rvStatus.layoutManager = LinearLayoutManager(this)
        binding.rvStatus.adapter = statusAdapter

        db = AppDatabase.getInstance(this)

        muatPesanan()
    }

    // === READ: ambil dari Supabase, simpan ke Room, lalu tampilkan dari Room ===
    private fun muatPesanan() {
        lifecycleScope.launch {
            try {
                val hasil = api.getPesanan("eq.$username", "waktu.desc")
                db.pesananDao().insertAll(hasil)   // simpan ke Room
            } catch (e: Exception) {
                Toast.makeText(
                    this@StatusPesananActivity,
                    "Gagal memuat pesanan",
                    Toast.LENGTH_SHORT
                ).show()
            }

            // Tampilkan data dari Room (seperti fetchNotes() di modul)
            val data = db.pesananDao().getByUsername(username)
            statusAdapter.isiData(data.map { keTampilan(it) })
            perbaruiTampilanKosong()
        }
    }

    private fun aksiPesanan(pesanan: Pesanan) {
        if (pesanan.status == Pesanan.SELESAI) {
            // Pesanan selesai -> buka tab Ulasan
            val intent = Intent(this, BaseActivity::class.java)
            intent.putExtra(BaseActivity.EXTRA_TAB, R.id.ulasan)
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
            startActivity(intent)
        } else {
            ubahStatus(pesanan)
        }
    }

    // === UPDATE: naikkan status (simulasi, belum ada admin) ===
    private fun ubahStatus(pesanan: Pesanan) {
        val statusBaru = pesanan.status + 1
        lifecycleScope.launch {
            try {
                val response = api.ubahStatusPesanan("eq.${pesanan.id}", StatusRequest(statusBaru))
                if (response.isSuccessful) {
                    db.pesananDao().updateStatus(pesanan.id, statusBaru)
                    statusAdapter.perbarui(pesanan.copy(status = statusBaru))
                } else {
                    Toast.makeText(
                        this@StatusPesananActivity,
                        "Gagal mengubah status (kode ${response.code()})",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            } catch (e: Exception) {
                Toast.makeText(
                    this@StatusPesananActivity,
                    "Tidak dapat terhubung ke server",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    private fun konfirmasiHapus(pesanan: Pesanan) {
        MaterialAlertDialogBuilder(this)
            .setTitle("Hapus Pesanan")
            .setMessage("Hapus pesanan ${pesanan.id}? Tindakan ini tidak bisa dibatalkan.")
            .setPositiveButton("Ya") { dialog, _ ->
                hapusPesanan(pesanan)
                dialog.dismiss()
            }
            .setNegativeButton("Batal") { dialog, _ ->
                dialog.dismiss()
            }
            .show()
    }

    // === DELETE ===
    private fun hapusPesanan(pesanan: Pesanan) {
        lifecycleScope.launch {
            try {
                val response = api.hapusPesanan("eq.${pesanan.id}")
                if (response.isSuccessful) {
                    db.pesananDao().deleteById(pesanan.id)
                    statusAdapter.hapus(pesanan.id)
                    perbaruiTampilanKosong()
                    Toast.makeText(
                        this@StatusPesananActivity,
                        "Pesanan dihapus",
                        Toast.LENGTH_SHORT
                    ).show()
                } else {
                    Toast.makeText(
                        this@StatusPesananActivity,
                        "Gagal menghapus (kode ${response.code()})",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            } catch (e: Exception) {
                Toast.makeText(
                    this@StatusPesananActivity,
                    "Tidak dapat terhubung ke server",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    private fun perbaruiTampilanKosong() {
        binding.tvKosong.visibility =
            if (statusAdapter.itemCount == 0) View.VISIBLE else View.GONE
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            android.R.id.home -> {
                onBackPressedDispatcher.onBackPressed()
                true
            }
            R.id.action_scan -> {
                scanLauncher.launch(Intent(this, ScanPesananActivity::class.java))
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    private val scanLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == RESULT_OK) {
                val id = result.data?.getStringExtra(ScanPesananActivity.EXTRA_HASIL).orEmpty()
                tampilkanHasilScan(id)
            }
        }
    private fun tampilkanHasilScan(id: String) {
        val p = statusAdapter.cari(id)
        val pesan = if (p == null) {
            "Pesanan tidak ditemukan di akun ini"
        } else {
            "${p.id}\n${p.namaBibit}\n${p.jumlah} bibit\nStatus: ${Pesanan.labelStatus(p.status)}"
        }
        MaterialAlertDialogBuilder(this)
            .setTitle("Hasil Scan")
            .setMessage(pesan)
            .setPositiveButton("OK", null)
            .show()
    }

    private fun tampilkanQr(pesanan: Pesanan) {
        val gambar = ImageView(this).apply {
            setImageBitmap(QrHelper.createQR(pesanan.id))
            adjustViewBounds = true
        }
        MaterialAlertDialogBuilder(this)
            .setTitle(pesanan.id)
            .setView(gambar)
            .setPositiveButton("Tutup", null)
            .show()
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.status_menu, menu)
        return true
    }
}