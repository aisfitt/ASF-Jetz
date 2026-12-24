
package com.example.asf_jets.auth

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.asf_jets.BaseActivity
import com.example.asf_jets.data.api.SupabaseApiClient
import com.example.asf_jets.databinding.ActivityLoginBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.launch

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnLogin.setOnClickListener {
            val username = binding.etUsername.text.toString().trim()
            val password = binding.etPassword.text.toString()

            if (username.isEmpty()) {
                binding.etUsername.error = "Username tidak boleh kosong!"
                return@setOnClickListener
            }

            if (password.isEmpty()) {
                binding.etPassword.error = "Password tidak boleh kosong!"
                return@setOnClickListener
            }

            binding.btnLogin.isEnabled = false

            lifecycleScope.launch {
                try {
                    // Cari akun berdasarkan username di Supabase
                    val akun = SupabaseApiClient.apiService
                        .getUserByUsername("eq.$username")
                        .firstOrNull()

                    // Periksa password akun yang ditemukan
                    if (akun == null || akun.password != password) {
                        tampilkanErrorLogin()
                        return@launch
                    }

                    // Simpan sesi dan identitas akun
                    getSharedPreferences(
                        "UserPref",
                        MODE_PRIVATE
                    ).edit().apply {
                        putBoolean("isLoggedIn", true)
                        putString("username", akun.username)
                        putString("nama", akun.nama)
                        putString("email", akun.email)
                        apply()
                    }

                    Toast.makeText(
                        this@LoginActivity,
                        "Login berhasil",
                        Toast.LENGTH_SHORT
                    ).show()

                    val intent = Intent(
                        this@LoginActivity,
                        BaseActivity::class.java
                    )

                    intent.putExtra("EXTRA_USERNAME", akun.username)
                    startActivity(intent)
                    finish()

                } catch (e: Exception) {
                    Toast.makeText(
                        this@LoginActivity,
                        "Tidak dapat terhubung ke server",
                        Toast.LENGTH_SHORT
                    ).show()
                } finally {
                    binding.btnLogin.isEnabled = true
                }
            }
        }

        binding.btnRegisterGmail.setOnClickListener {
            startActivity(
                Intent(this, RegisterEmailActivity::class.java)
            )
        }

        binding.tvSignUpLink.setOnClickListener {
            startActivity(
                Intent(this, RegisterEmailActivity::class.java)
            )
        }
    }

    private fun tampilkanErrorLogin() {
        MaterialAlertDialogBuilder(this)
            .setTitle("Login Gagal")
            .setMessage(
                "Username atau password salah. " +
                        "Silakan periksa kembali data akunmu."
            )
            .setPositiveButton("OK", null)
            .show()
    }
}
