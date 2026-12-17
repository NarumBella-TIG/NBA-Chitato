package com.example.nba_chitato.Nota

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.OptIn
import androidx.camera.core.CameraSelector
import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import com.example.nba_chitato.R
import com.example.nba_chitato.Transaksi.TransaksiFormActivity
import com.example.nba_chitato.databinding.FragmentTabScanBinding
import com.example.nba_chitato.formatRupiah
import com.google.mlkit.vision.barcode.BarcodeScannerOptions
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.common.InputImage
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

class TabScanFragment : Fragment() {
    private var _binding: FragmentTabScanBinding? = null
    private val binding get() = _binding!!

    private lateinit var cameraExecutor: ExecutorService

    // Khusus format QR Code
    private val scanner = BarcodeScanning.getClient(
        BarcodeScannerOptions.Builder()
            .setBarcodeFormats(Barcode.FORMAT_QR_CODE)
            .build()
    )

    // Menangani jawaban izin kamera
    private val permissionLauncher = registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
        if (isGranted) {
            startCamera()
        } else {
            Toast.makeText(requireContext(), "Izin kamera diperlukan", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _binding = FragmentTabScanBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        cameraExecutor = Executors.newSingleThreadExecutor()

        if (hasCameraPermission()) {
            startCamera()
        } else {
            permissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    // Hapus binding dan matikan scanner saat view dihancurkan
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
        scanner.close()
        cameraExecutor.shutdown()
    }

    private fun hasCameraPermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            requireContext(),
            Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED
    }

    @OptIn(ExperimentalGetImage::class)
    private fun startCamera() {
        val cameraProviderFuture = ProcessCameraProvider.getInstance(requireContext())
        cameraProviderFuture.addListener({
            // Halaman bisa saja sudah ditutup sebelum kamera siap
            if (_binding == null) return@addListener
            val cameraProvider = cameraProviderFuture.get()

            val preview = Preview.Builder().build().apply {
                setSurfaceProvider(binding.previewView.surfaceProvider)
            }

            val imageAnalyzer = ImageAnalysis.Builder()
                .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                .build()
                .apply {
                    setAnalyzer(cameraExecutor) { imageProxy ->
                        val mediaImage = imageProxy.image ?: return@setAnalyzer imageProxy.close()
                        val image = InputImage.fromMediaImage(mediaImage, imageProxy.imageInfo.rotationDegrees)

                        scanner.process(image)
                            .addOnSuccessListener { barcodes ->
                                if (barcodes.isNotEmpty() && _binding != null) {
                                    tampilkanHasil(barcodes[0].rawValue ?: "")
                                }
                            }
                            .addOnCompleteListener { imageProxy.close() }
                    }
                }

            try {
                cameraProvider.unbindAll()
                cameraProvider.bindToLifecycle(this, CameraSelector.DEFAULT_BACK_CAMERA, preview, imageAnalyzer)
            } catch (e: Exception) {
                Log.e("TabScan", "Gagal mulai kamera", e)
            }
        }, ContextCompat.getMainExecutor(requireContext()))
    }

    // Isi QR nota PalmSys: PALMSYS|keterangan|penerbit|nominal
    private fun tampilkanHasil(rawValue: String) {
        val isi = rawValue.split("|")
        val nominal = if (isi.size == 4) isi[3].toLongOrNull() else null

        if (isi[0] == "PALMSYS" && nominal != null) {
            binding.tvScanResult.text = isi[1] + "\n" + isi[2] + " · " + formatRupiah(nominal)
            binding.btnCatatNota.visibility = View.VISIBLE
            binding.btnCatatNota.setOnClickListener {
                // Form transaksi terisi otomatis dari isi QR
                val intent = Intent(requireContext(), TransaksiFormActivity::class.java)
                intent.putExtra("kategori", getString(R.string.kategori_jual_tbs))
                intent.putExtra("judul", isi[1])
                intent.putExtra("pihak", isi[2])
                intent.putExtra("nominal", nominal)
                startActivity(intent)
            }
        } else {
            binding.tvScanResult.text = "Bukan QR nota PalmSys: $rawValue"
            binding.btnCatatNota.visibility = View.GONE
        }
    }
}
