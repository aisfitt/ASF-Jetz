package com.example.asf_jets.ulasan

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.asf_jets.R
import com.example.asf_jets.data.api.SupabaseApiClient
import com.example.asf_jets.data.model.UlasanModel
import com.example.asf_jets.databinding.FragmentUlasanBinding
import com.google.android.material.chip.Chip
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.launch
import java.util.Locale

class UlasanFragment : Fragment() {

    private var _binding: FragmentUlasanBinding? = null
    private val binding get() = _binding!!
    private lateinit var ulasanAdapter: UlasanAdapter
    private val api = SupabaseApiClient.apiService
    private var semuaUlasan: List<UlasanModel> = emptyList()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentUlasanBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        (requireActivity() as AppCompatActivity).setSupportActionBar(binding.toolbar)
        (requireActivity() as AppCompatActivity).supportActionBar?.title = "Ulasan Customer"

        val username = requireContext()
            .getSharedPreferences("UserPref", Context.MODE_PRIVATE)
            .getString("username", "") ?: ""
        ulasanAdapter = UlasanAdapter(username, { ubah(it) }, { konfirmasiHapus(it) })
        binding.rvUlasan.layoutManager = LinearLayoutManager(requireContext())
        binding.rvUlasan.adapter = ulasanAdapter

        binding.chipGroupUlasan.setOnCheckedStateChangeListener { _, _ -> tampilkan() }
    }

    override fun onResume() {
        super.onResume()
        muatUlasan()
    }

    private fun muatUlasan() {
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                semuaUlasan = api.getUlasan("created_at.desc")
                tampilkan()
            } catch (e: Exception) {
                pesan("Gagal memuat ulasan")
            }
        }
    }

    // Saring sesuai chip, lalu hitung ulang rata-rata dan jumlahnya
    private fun tampilkan() {
        val b = _binding ?: return
        val idChip = b.chipGroupUlasan.checkedChipId
        val varietas = if (idChip == View.NO_ID || idChip == R.id.chipSemua) ""
        else b.chipGroupUlasan.findViewById<Chip>(idChip).text.toString()

        val hasil = semuaUlasan.filter {
            varietas.isEmpty() || it.nama_bibit.orEmpty().contains(varietas, ignoreCase = true)
        }
        ulasanAdapter.isiData(hasil)

        val rata = ulasanAdapter.hitungRataRata()
        b.tvRata.text = String.format(Locale.forLanguageTag("id-ID"), "%.1f", rata)
        b.rbRata.rating = rata
        b.tvJumlah.text = when {
            hasil.isNotEmpty() -> "${hasil.size} ulasan pembeli"
            varietas.isEmpty() -> "Belum ada ulasan"
            else -> "Belum ada ulasan untuk $varietas"
        }
    }

    private fun ubah(u: UlasanModel) {
        startActivity(
            Intent(requireContext(), TulisUlasanActivity::class.java)
                .putExtra(TulisUlasanActivity.EXTRA_ID_PESANAN, u.pesanan_id)
                .putExtra(TulisUlasanActivity.EXTRA_NAMA_BIBIT, u.nama_bibit)
                .putExtra(TulisUlasanActivity.EXTRA_ID_ULASAN, u.id ?: -1L)
                .putExtra(TulisUlasanActivity.EXTRA_RATING, u.rating)
                .putExtra(TulisUlasanActivity.EXTRA_KOMENTAR, u.komentar)
        )
    }

    private fun konfirmasiHapus(u: UlasanModel) {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Hapus Ulasan")
            .setMessage("Yakin ingin menghapus ulasan ini?")
            .setPositiveButton("Ya") { _, _ ->
                viewLifecycleOwner.lifecycleScope.launch {
                    try {
                        if (api.hapusUlasan("eq.${u.id}").isSuccessful) muatUlasan()
                    } catch (e: Exception) {
                        pesan("Gagal menghapus")
                    }
                }
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun pesan(teks: String) {
        context?.let { Toast.makeText(it, teks, Toast.LENGTH_SHORT).show() }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}