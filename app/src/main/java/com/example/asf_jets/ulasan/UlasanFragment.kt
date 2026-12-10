package com.example.asf_jets.ulasan

import android.content.Context
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.asf_jets.data.api.SupabaseApiClient
import com.example.asf_jets.data.model.UlasanModel
import com.example.asf_jets.databinding.FragmentUlasanBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.launch

class UlasanFragment : Fragment() {

    private var _binding: FragmentUlasanBinding? = null
    private val binding get() = _binding!!

    private lateinit var ulasanAdapter: UlasanAdapter

    private val api = SupabaseApiClient.apiService
    private var username = ""

    // null = mode tambah, berisi = sedang mengubah ulasan tersebut
    private var sedangDiubah: UlasanModel? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _binding = FragmentUlasanBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        (requireActivity() as AppCompatActivity).setSupportActionBar(binding.toolbar)
        (requireActivity() as AppCompatActivity).supportActionBar?.apply {
            title = "Ulasan"
        }

        // Nama ulasan diambil dari username yang disimpan saat login
        val sharedPref = requireContext().getSharedPreferences("UserPref", Context.MODE_PRIVATE)
        username = sharedPref.getString("username", "Pengguna") ?: "Pengguna"

        // Daftar ulasan: adapter + RecyclerView
        ulasanAdapter = UlasanAdapter(
            usernameSaatIni = username,
            onUbah = { ulasan -> mulaiUbah(ulasan) },
            onHapus = { ulasan -> konfirmasiHapus(ulasan) }
        )
        binding.rvUlasan.layoutManager = LinearLayoutManager(requireContext())
        binding.rvUlasan.adapter = ulasanAdapter

        // Tombol kirim: tambah ulasan baru atau simpan perubahan
        binding.btnKirimUlasan.setOnClickListener {
            // baca jumlah bintang dan rating yang dipilih pengguna
            val totStar = binding.ratingBar.numStars
            val getRating = binding.ratingBar.rating
            val komentar = binding.etUlasan.text.toString().trim()

            // Validasi
            if (getRating == 0f) {
                Toast.makeText(requireContext(), "Pilih rating terlebih dahulu", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (komentar.isEmpty()) {
                binding.etUlasan.error = "Ulasan tidak boleh kosong!"
                return@setOnClickListener
            }

            Log.d("UlasanFragment", "Rating: $getRating/$totStar, Ulasan: $komentar")
            simpanUlasan(getRating, komentar)
        }

        muatUlasan()
    }

    // === READ: ambil semua ulasan, terbaru di atas ===
    private fun muatUlasan() {
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val hasil = api.getUlasan("created_at.desc")
                ulasanAdapter.isiData(hasil)
                perbaruiTampilanKosong()
            } catch (e: Exception) {
                Toast.makeText(requireContext(), "Gagal memuat ulasan", Toast.LENGTH_SHORT).show()
            }
        }
    }

    // === CREATE atau UPDATE ===
    private fun simpanUlasan(rating: Float, komentar: String) {
        val diubah = sedangDiubah
        binding.btnKirimUlasan.isEnabled = false // cegah klik dua kali

        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val ulasan = UlasanModel(nama = username, rating = rating, komentar = komentar)
                val response = if (diubah == null) {
                    api.tambahUlasan(ulasan)
                } else {
                    api.ubahUlasan("eq.${diubah.id}", ulasan)
                }

                if (response.isSuccessful) {
                    Toast.makeText(
                        requireContext(),
                        if (diubah == null) "Ulasan terkirim" else "Ulasan diperbarui",
                        Toast.LENGTH_SHORT
                    ).show()
                    kosongkanForm()
                    muatUlasan()
                } else {
                    Toast.makeText(
                        requireContext(),
                        "Gagal menyimpan (kode ${response.code()})",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            } catch (e: Exception) {
                Toast.makeText(requireContext(), "Tidak dapat terhubung ke server", Toast.LENGTH_SHORT).show()
            }
            _binding?.btnKirimUlasan?.isEnabled = true
        }
    }

    // Isi form dengan data lama, lalu ganti ke mode ubah
    private fun mulaiUbah(ulasan: UlasanModel) {
        sedangDiubah = ulasan
        binding.ratingBar.rating = ulasan.rating
        binding.etUlasan.setText(ulasan.komentar)
        binding.btnKirimUlasan.text = "Simpan Perubahan"
    }

    private fun konfirmasiHapus(ulasan: UlasanModel) {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Hapus Ulasan")
            .setMessage("Apakah kamu yakin ingin menghapus ulasan ini?")
            .setPositiveButton("Ya") { dialog, _ ->
                hapusUlasan(ulasan)
                dialog.dismiss()
            }
            .setNegativeButton("Batal") { dialog, _ ->
                dialog.dismiss()
            }
            .show()
    }

    // === DELETE ===
    private fun hapusUlasan(ulasan: UlasanModel) {
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val response = api.hapusUlasan("eq.${ulasan.id}")
                if (response.isSuccessful) {
                    Toast.makeText(requireContext(), "Ulasan dihapus", Toast.LENGTH_SHORT).show()
                    muatUlasan()
                } else {
                    Toast.makeText(
                        requireContext(),
                        "Gagal menghapus (kode ${response.code()})",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            } catch (e: Exception) {
                Toast.makeText(requireContext(), "Tidak dapat terhubung ke server", Toast.LENGTH_SHORT).show()
            }
        }
    }

    // Kembalikan form ke mode tambah
    private fun kosongkanForm() {
        sedangDiubah = null
        binding.etUlasan.setText("")
        binding.ratingBar.rating = 0f
        binding.btnKirimUlasan.text = "Kirim Ulasan"
    }

    private fun perbaruiTampilanKosong() {
        binding.tvKosong.visibility =
            if (ulasanAdapter.itemCount == 0) View.VISIBLE else View.GONE
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}