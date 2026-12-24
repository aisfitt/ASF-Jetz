package com.example.asf_jets.pesanan

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.Menu
import android.view.MenuInflater
import android.view.MenuItem
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.ListView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.asf_jets.BaseActivity
import com.example.asf_jets.R
import com.example.asf_jets.data.AppDatabase
import com.example.asf_jets.data.api.SupabaseApiClient
import com.example.asf_jets.data.model.StatusRequest
import com.example.asf_jets.data.model.keTampilan
import com.example.asf_jets.databinding.FragmentPesananBinding
import com.example.asf_jets.katalog.DataBibit
import com.example.asf_jets.pesanan.tutorial.TutorialPesananActivity
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import com.google.android.material.tabs.TabLayout
import kotlinx.coroutines.launch

class PesananFragment : Fragment() {

    private var _binding: FragmentPesananBinding? = null
    private val binding get() = _binding!!

    private lateinit var statusAdapter: StatusAdapter
    private val api = SupabaseApiClient.apiService
    private val db by lazy { AppDatabase.getInstance(requireContext()) }

    private var semua: List<Pesanan> = emptyList()
    private var tabAktif = 0   // 0 = Semua, 1..3 = status 0..2

    private val scanLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == AppCompatActivity.RESULT_OK) {
                val id = result.data?.getStringExtra(ScanPesananActivity.EXTRA_HASIL).orEmpty()
                tampilkanHasilScan(id)
            }
        }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentPesananBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        (requireActivity() as AppCompatActivity).setSupportActionBar(binding.toolbar)
        (requireActivity() as AppCompatActivity).supportActionBar?.title = "Pesanan Saya"
        setHasOptionsMenu(true)

        statusAdapter = StatusAdapter(
            onAksi = { aksiPesanan(it) },
            onHapus = { konfirmasiHapus(it) },
            onQr = { tampilkanQr(it) }
        )
        binding.rvStatus.layoutManager = LinearLayoutManager(requireContext())
        binding.rvStatus.adapter = statusAdapter

        binding.tabStatus.getTabAt(tabAktif)?.select()
        binding.tabStatus.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab) {
                tabAktif = tab.position
                tampilkan()
            }
            override fun onTabUnselected(tab: TabLayout.Tab) {}
            override fun onTabReselected(tab: TabLayout.Tab) {}
        })

        binding.btnKatalog.setOnClickListener {
            (requireActivity() as BaseActivity).pindahTab(R.id.katalog)
        }
    }

    override fun onResume() {
        super.onResume()
        Log.d("PesananFragment", "onResume: memuat pesanan")
        muatPesanan()
    }

    // READ: ambil dari Supabase, simpan ke Room, tampilkan dari Room

    private fun muatPesanan() {
        val username = requireContext()
            .getSharedPreferences("UserPref", Context.MODE_PRIVATE)
            .getString("username", "") ?: ""

        viewLifecycleOwner.lifecycleScope.launch {
            try {
                // Ambil data terbaru dari Supabase
                val hasil = api.getPesanan(
                    "eq.$username",
                    "waktu.desc"
                )

                // Hapus salinan lama milik pengguna ini
                db.pesananDao().deleteByUsername(username)

                // Simpan data terbaru ke Room
                db.pesananDao().insertAll(hasil)

            } catch (e: Exception) {
                pesanSingkat(
                    "Tidak ada koneksi, menampilkan data tersimpan"
                )
            }

            // Baca data dari Room
            DataBibit.muat()

            semua = db.pesananDao()
                .getByUsername(username)
                .map { keTampilan(it) }
                .sortedByDescending { it.waktu }

            statusAdapter.sudahDiulas = try {
                api.getUlasan("created_at.desc")
                    .mapNotNull { it.pesanan_id }
                    .toSet()
            } catch (e: Exception) {
                emptySet()
            }

            tampilkan()
        }
    }


    private fun tampilkan() {
        val b = _binding ?: return
        val hasil = if (tabAktif == 0) semua else semua.filter { it.status == tabAktif - 1 }
        statusAdapter.isiData(hasil)
        b.layoutKosong.visibility = if (hasil.isEmpty()) View.VISIBLE else View.GONE
    }

    private fun aksiPesanan(pesanan: Pesanan) {
        // Pesanan selesai: masuk ke proses ulasan
        if (pesanan.status == Pesanan.SELESAI) {
            val tujuan = if (
                pesanan.id in statusAdapter.sudahDiulas
            ) {
                Intent(
                    requireContext(),
                    com.example.asf_jets.ulasan.UlasanActivity::class.java
                )
            } else {
                Intent(
                    requireContext(),
                    com.example.asf_jets.ulasan.TulisUlasanActivity::class.java
                ).apply {
                    putExtra("extra_id_pesanan", pesanan.id)
                    putExtra("extra_nama_bibit", pesanan.namaBibit)
                }
            }
            startActivity(tujuan)
            return
        }

        // Customer hanya boleh mengonfirmasi pesanan yang dikirim
        if (pesanan.status != Pesanan.DIKIRIM) return
        val statusBaru = Pesanan.SELESAI
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val response = api.ubahStatusPesanan(
                    "eq.${pesanan.id}",
                    StatusRequest(statusBaru)
                )

                if (response.isSuccessful) {
                    db.pesananDao().updateStatus(
                        pesanan.id,
                        statusBaru
                    )

                    semua = semua.map {
                        if (it.id == pesanan.id) {
                            it.copy(status = statusBaru)
                        } else {
                            it
                        }
                    }

                    tampilkan()
                    pesanSingkat("Pesanan berhasil diterima")

                } else {
                    pesanSingkat(
                        "Gagal mengubah status (${response.code()})"
                    )
                }

            } catch (e: Exception) {
                pesanSingkat("Tidak dapat terhubung ke server")
            }
        }
    }

    private fun konfirmasiHapus(pesanan: Pesanan) {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Hapus Pesanan")
            .setMessage("Hapus pesanan ${pesanan.id}? Tindakan ini tidak bisa dibatalkan.")
            .setPositiveButton("Ya") { _, _ -> hapusPesanan(pesanan) }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun hapusPesanan(pesanan: Pesanan) {
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val response = api.hapusPesanan("eq.${pesanan.id}")
                if (response.isSuccessful) {
                    db.pesananDao().deleteById(pesanan.id)
                    semua = semua.filter { it.id != pesanan.id }
                    tampilkan()
                    pesanSingkat("Pesanan dihapus")
                } else {
                    pesanSingkat("Gagal menghapus (kode ${response.code()})")
                }
            } catch (e: Exception) {
                pesanSingkat("Tidak dapat terhubung ke server")
            }
        }
    }

    private fun pesanSingkat(teks: String) {
        _binding?.let { Snackbar.make(it.root, teks, Snackbar.LENGTH_SHORT).show() }
    }

    private fun tampilkanQr(pesanan: Pesanan) {
        val gambar = ImageView(requireContext()).apply {
            setImageBitmap(QrHelper.createQR(pesanan.id))
            adjustViewBounds = true
        }
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(pesanan.id)
            .setView(gambar)
            .setPositiveButton("Tutup", null)
            .show()
    }

    private fun tampilkanHasilScan(id: String) {
        val p = semua.firstOrNull { it.id == id }
        val pesan = if (p == null) {
            "Pesanan tidak ditemukan di akun ini"
        } else {
            "${p.id}\n${p.namaBibit}\n${p.jumlah} bibit\nStatus: ${Pesanan.labelStatus(p.status)}"
        }
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Hasil Scan")
            .setMessage(pesan)
            .setPositiveButton("OK", null)
            .show()
    }

    // Alur pemesanan: ListView + custom adapter di dalam dialog
    private fun tampilkanAlur() {
        val daftarAlur = listOf(
            AlurModel(1, "Katalog Bibit", "Melihat varietas, harga, umur, dan stok.", null),
            AlurModel(2, "Detail Bibit", "Melihat informasi lengkap bibit sebelum memesan.", null),
            AlurModel(3, "Pemesanan Bibit", "Memilih bibit, jumlah, dan mengisi data pemesanan.", null),
            AlurModel(4, "Pesanan Dibuat", "Pesanan berhasil dibuat.", null),
            AlurModel(5, "Status Pesanan", "Melihat perkembangan pesanan.", null),
            AlurModel(6, "Ulasan Customer", "Memberikan rating dan ulasan setelah pembelian.", null)
        )
        val view = com.example.asf_jets.databinding.DialogAlurBinding.inflate(layoutInflater)
        view.lvAlur.adapter = AlurAdapter(requireContext(), daftarAlur)
        val dialog = MaterialAlertDialogBuilder(requireContext()).setView(view.root).create()
        dialog.window?.setBackgroundDrawable(
            android.graphics.drawable.ColorDrawable(android.graphics.Color.TRANSPARENT)
        )
        view.btnMengerti.setOnClickListener { dialog.dismiss() }
        view.btnTutorial.setOnClickListener {
            dialog.dismiss()
            startActivity(Intent(requireContext(), TutorialPesananActivity::class.java))
        }
        dialog.show()
    }

    override fun onCreateOptionsMenu(menu: Menu, inflater: MenuInflater) {
        inflater.inflate(R.menu.pesanan_toolbar_menu, menu)
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_scan -> {
                scanLauncher.launch(Intent(requireContext(), ScanPesananActivity::class.java))
                true
            }
            R.id.action_tutorial -> {
                tampilkanAlur()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}