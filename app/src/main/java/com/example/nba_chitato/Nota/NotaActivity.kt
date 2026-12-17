package com.example.nba_chitato.Nota

import android.os.Bundle
import android.view.MenuItem
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.nba_chitato.R
import com.example.nba_chitato.databinding.ActivityNotaBinding
import com.google.android.material.tabs.TabLayoutMediator

class NotaActivity : AppCompatActivity() {

    private lateinit var binding: ActivityNotaBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityNotaBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        /** Toolbar **/
        setSupportActionBar(binding.toolbar)
        supportActionBar?.apply {
            title = "Nota & QR"
            setDisplayHomeAsUpEnabled(true)
            setHomeAsUpIndicator(R.drawable.ic_arrow_back)
        }

        // 3 tab: kamera, scan QR, dan buat QR
        binding.viewPager.adapter = NotaTabsAdapter(this)
        TabLayoutMediator(binding.tabLayout, binding.viewPager) { tab, position ->
            when (position) {
                0 -> {
                    tab.text = "Foto Nota"
                    tab.setIcon(R.drawable.ic_camera)
                }
                1 -> {
                    tab.text = "Scan QR"
                    tab.setIcon(R.drawable.ic_qr_scan)
                }
                2 -> {
                    tab.text = "Buat QR"
                    tab.setIcon(R.drawable.ic_qr_code)
                }
            }
        }.attach()
    }

    // Tombol back di toolbar
    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            android.R.id.home -> {
                onBackPressedDispatcher.onBackPressed()
                true
            }

            else -> super.onOptionsItemSelected(item)
        }
    }
}
