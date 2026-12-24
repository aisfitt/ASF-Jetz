package com.example.asf_jets.profil

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.example.asf_jets.BaseActivity
import com.example.asf_jets.R
import com.example.asf_jets.auth.LoginActivity
import com.example.asf_jets.databinding.FragmentProfileBinding
import com.example.asf_jets.home.WebActivity
import com.example.asf_jets.info.FaqActivity
import com.example.asf_jets.info.InfoPerusahaanActivity
import com.example.asf_jets.pofile.MainActivityresult
import com.example.asf_jets.pofile.ProfileActivity
import com.example.asf_jets.pofile.ProyekActivity

class ProfileFragment : Fragment() {

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        (requireActivity() as AppCompatActivity).setSupportActionBar(binding.toolbar)
        (requireActivity() as AppCompatActivity).supportActionBar?.title = "Profil"

        tampilkanAkun()

        val utama = requireActivity() as BaseActivity
        binding.btnPesananSaya.setOnClickListener { utama.pindahTab(R.id.pesanan) }
        binding.btnUlasanSaya.setOnClickListener { utama.pindahTab(R.id.ulasan) }

        binding.btnPerusahaan.setOnClickListener { buka(InfoPerusahaanActivity::class.java) }
        binding.btnWeb.setOnClickListener { buka(WebActivity::class.java) }
        binding.btnFaq.setOnClickListener { buka(FaqActivity::class.java) }
        binding.btnWa.setOnClickListener { bukaWhatsApp() }

        binding.btnProjek.setOnClickListener { buka(MainActivityresult::class.java) }
        binding.btnProjekBerkah.setOnClickListener { buka(ProyekActivity::class.java) }
        binding.btnProfile.setOnClickListener { buka(ProfileActivity::class.java) }
        binding.btnLogout.setOnClickListener { konfirmasiKeluar() }
    }

    // Nama dan email diambil dari data register, kalau cocok dengan akun yang login
    private fun tampilkanAkun() {
        val username = requireContext()
            .getSharedPreferences("UserPref", Context.MODE_PRIVATE)
            .getString("username", "Pengguna") ?: "Pengguna"
        val daftar = requireContext()
            .getSharedPreferences("RegisterPref", Context.MODE_PRIVATE)
        val cocok = daftar.getString("username", null) == username

        val pref = requireContext().getSharedPreferences(
            "UserPref",
            Context.MODE_PRIVATE
        )

        val nama = pref.getString("nama", username) ?: username
        val email = pref.getString("email", "") ?: ""

        binding.tvAvatar.text = nama.take(1).uppercase()
        binding.tvNama.text = nama
        binding.tvEmail.text = email
    }

    private fun buka(tujuan: Class<*>) {
        startActivity(Intent(requireContext(), tujuan))
    }

    private fun bukaWhatsApp() {
        val pesan = Uri.encode("Halo Berkah Palma, saya ingin bertanya tentang bibit sawit.")
        try {
            startActivity(
                Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/$NOMOR_WA?text=$pesan"))
            )
        } catch (e: ActivityNotFoundException) {
            Toast.makeText(requireContext(), "WhatsApp tidak dapat dibuka", Toast.LENGTH_SHORT).show()
        }
    }

    private fun konfirmasiKeluar() {
        AlertDialog.Builder(requireContext())
            .setTitle("Konfirmasi")
            .setMessage("Apakah kamu yakin ingin keluar?")
            .setPositiveButton("Ya") { _, _ ->
                requireContext()
                    .getSharedPreferences("UserPref", Context.MODE_PRIVATE)
                    .edit().clear().apply()
                buka(LoginActivity::class.java)
                requireActivity().finish()
            }
            .setNegativeButton("Tidak", null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        // Ganti dengan nomor WhatsApp asli Berkah Palma (samakan dengan di HomeFragment)
        private const val NOMOR_WA = "6281269483931"
    }
}