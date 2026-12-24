package com.example.asf_jets.katalog

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.Menu
import android.view.MenuInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.SearchView
import androidx.core.content.ContextCompat
import androidx.core.content.res.ResourcesCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.GridLayoutManager
import com.example.asf_jets.R
import com.example.asf_jets.databinding.FragmentKatalogBinding
import com.google.android.material.chip.Chip
import kotlinx.coroutines.launch

class KatalogFragment : Fragment() {

    private var _binding: FragmentKatalogBinding? = null
    private val binding get() = _binding!!

    private lateinit var bibitAdapter: BibitAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Fragment ini ikut mengisi menu di Toolbar
        setHasOptionsMenu(true)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _binding = FragmentKatalogBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        (requireActivity() as AppCompatActivity).setSupportActionBar(binding.toolbar)
        (requireActivity() as AppCompatActivity).supportActionBar?.apply {
            title = "Katalog Bibit"
        }

        // 1. Pasang LayoutManager (grid 2 kolom) dan Adapter ke RecyclerView
        //    Daftar awal kosong, diisi setelah data selesai diunduh dari Supabase
        bibitAdapter = BibitAdapter(emptyList()) { bibit ->
            Log.d("KatalogFragment", "Kartu bibit dipilih: ${bibit.nama}")
            val intent = Intent(requireContext(), DetailBibitActivity::class.java)
            intent.putExtra(DetailBibitActivity.EXTRA_NAMA, bibit.nama)
            startActivity(intent)
        }
        binding.rvBibit.layoutManager = GridLayoutManager(requireContext(), 2)
        binding.rvBibit.adapter = bibitAdapter

        // 2. Tampilkan "tidak ditemukan" bila hasil filter kosong
        bibitAdapter.onHasilFilter = { jumlah ->
            _binding?.tvKosong?.text = "Bibit tidak ditemukan"
            _binding?.tvKosong?.visibility = if (jumlah == 0) View.VISIBLE else View.GONE
        }

        // 3. Chip filter varietas
        binding.chipGroupVarietas.setOnCheckedStateChangeListener { group, checkedIds ->
            val idDipilih = checkedIds.firstOrNull() ?: return@setOnCheckedStateChangeListener
            val chip = group.findViewById<Chip>(idDipilih)
            bibitAdapter.filterVarietas(
                if (idDipilih == R.id.chipSemua) "" else chip.text.toString()
            )
        }

        // 4. Ambil data bibit dari Supabase
        viewLifecycleOwner.lifecycleScope.launch {
            val berhasil = DataBibit.muat()
            if (berhasil) {
                bibitAdapter.isiData(DataBibit.semua)
            } else {
                binding.tvKosong.text = "Gagal memuat bibit. Periksa koneksi internet."
                binding.tvKosong.visibility = View.VISIBLE
            }
        }
    }

    // Membuat menu pencarian di Toolbar (sama seperti onCreateOptionsMenu di Activity)
    override fun onCreateOptionsMenu(menu: Menu, inflater: MenuInflater) {
        inflater.inflate(R.menu.menu_katalog, menu)

        val searchView = menu.findItem(R.id.action_cari_bibit).actionView as SearchView
        searchView.queryHint = "Cari bibit..."

        // Kolom cari memakai font Poppins dan warna palet
        val kolomCari = searchView.findViewById<EditText>(androidx.appcompat.R.id.search_src_text)
        kolomCari.typeface = ResourcesCompat.getFont(requireContext(), R.font.poppins_regular)
        kolomCari.textSize = 14f
        kolomCari.setTextColor(ContextCompat.getColor(requireContext(), R.color.white))
        kolomCari.setHintTextColor(ContextCompat.getColor(requireContext(), R.color.primary_shade_3))

        searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean {
                searchView.clearFocus()
                return true
            }

            override fun onQueryTextChange(newText: String?): Boolean {
                bibitAdapter.cari(newText.orEmpty())
                return true
            }
        })
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}