package com.example.nba_chitato

import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.nba_chitato.Data.Api.SupabaseApiClient
import com.example.nba_chitato.Registrasi.InputEmailActivity
import com.example.nba_chitato.databinding.ActivityAuthBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.launch

class AuthActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAuthBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityAuthBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        binding.btnLogin.setOnClickListener {
            val username = binding.inputUsername.text.toString()
            val password = binding.inputPassword.text.toString()

            // Aturan 1: username = password (dari P6)
            val aturan1 = username.isNotEmpty() && username == password

            if (aturan1) {
                masuk(username)
            } else if (username.isEmpty() || password.isEmpty()) {
                loginGagal("Silahkan coba lagi")
            } else {
                // Aturan 2: cocok dengan akun di tabel users Supabase (GET dengan filter eq)
                lifecycleScope.launch {
                    try {
                        val hasil = SupabaseApiClient.apiService.login("eq.$username", "eq.$password")
                        if (hasil.isNotEmpty()) {
                            masuk(username)
                        } else {
                            loginGagal("Silahkan coba lagi")
                        }
                    } catch (e: Exception) {
                        loginGagal("Tidak bisa terhubung ke server. Periksa koneksi internet.")
                    }
                }
            }
        }

        // Ke halaman daftar dengan Gmail
        binding.btnRegisterGmail.setOnClickListener {
            val intent = Intent(this, InputEmailActivity::class.java)
            startActivity(intent)
        }
    }

    // Simpan status login lalu buka Beranda
    private fun masuk(username: String) {
        val sharedPref = getSharedPreferences("user_pref", MODE_PRIVATE)
        val editor = sharedPref.edit()
        editor.putBoolean("isLogin", true)
        editor.putString("username", username)
        editor.apply()

        val intent = Intent(this, BaseActivity::class.java)
        startActivity(intent)
        finish()
    }

    private fun loginGagal(pesan: String) {
        MaterialAlertDialogBuilder(this)
            .setTitle("Login Gagal")
            .setMessage(pesan)
            .setPositiveButton("OK") { dialog, _ ->
                dialog.dismiss()
            }
            .show()
    }
}
