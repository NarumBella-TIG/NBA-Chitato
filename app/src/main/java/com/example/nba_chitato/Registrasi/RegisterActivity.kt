package com.example.nba_chitato.Registrasi

import android.content.Intent
import android.os.Bundle
import android.view.MenuItem
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.nba_chitato.Data.Api.SupabaseApiClient
import com.example.nba_chitato.Data.Model.UserModel
import com.example.nba_chitato.R
import com.example.nba_chitato.databinding.ActivityRegisterBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.launch

class RegisterActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRegisterBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Toolbar dengan tombol back
        setSupportActionBar(binding.toolbar)
        supportActionBar?.apply {
            title = ""
            setDisplayHomeAsUpEnabled(true)
            setHomeAsUpIndicator(R.drawable.ic_arrow_back_gelap)
        }

        // Email dari halaman sebelumnya, tidak bisa diubah di sini
        val email = intent.getStringExtra("email").toString()
        binding.inputEmail.setText(email)

        binding.btnDaftar.setOnClickListener {
            val nama = binding.inputNama.text.toString().trim()
            val username = binding.inputUsername.text.toString()
            val password = binding.inputPassword.text.toString()

            if (nama.isEmpty() || username.isEmpty() || password.isEmpty()) {
                tampilkanError("Registrasi Gagal", "Semua isian wajib diisi")
            } else if (username.contains(" ")) {
                tampilkanError("Registrasi Gagal", "Username tidak boleh mengandung spasi")
            } else if (password.length < 6) {
                tampilkanError("Registrasi Gagal", "Password minimal 6 karakter")
            } else {
                // Insert akun baru ke tabel users di Supabase (POST)
                binding.btnDaftar.isEnabled = false
                lifecycleScope.launch {
                    try {
                        val user = UserModel(nama = nama, email = email, username = username, password = password)
                        val response = SupabaseApiClient.apiService.register(user)

                        if (response.isSuccessful) {
                            val intent = Intent(this@RegisterActivity, RegisterSuccessActivity::class.java)
                            intent.putExtra("nama", nama)
                            startActivity(intent)
                            finish()
                        } else if (response.code() == 409) {
                            // 409 Conflict: username sudah ada (kolom username unique)
                            tampilkanError("Registrasi Gagal", "Username sudah dipakai, coba yang lain")
                        } else {
                            tampilkanError("Registrasi Gagal", "Server menolak data (kode " + response.code() + ")")
                        }
                    } catch (e: Exception) {
                        tampilkanError("Registrasi Gagal", "Tidak bisa terhubung ke server. Periksa koneksi internet.")
                    }
                    binding.btnDaftar.isEnabled = true
                }
            }
        }
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            android.R.id.home -> {
                onBackPressedDispatcher.onBackPressed()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    private fun tampilkanError(judul: String, pesan: String) {
        MaterialAlertDialogBuilder(this)
            .setTitle(judul)
            .setMessage(pesan)
            .setPositiveButton("OK") { dialog, _ ->
                dialog.dismiss()
            }
            .show()
    }
}
