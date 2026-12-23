# PalmSys Finance Mobile

Aplikasi Android untuk mencatat keuangan kebun sawit: uang masuk dari jual TBS, uang keluar untuk pupuk, upah, dan alat, pembagian dana ke beberapa kantong, harga TBS dan pupuk, sampai nota jual yang bisa dipindai lewat QR.

Project Akhir Pemrograman Mobile, Politeknik Caltex Riau.

- **Nama:** M. Narum Bella
- **Kelas:** 3 TI F
- **Tools:** Android Studio, Kotlin, XML Layout + ViewBinding, Supabase

Repo ini awalnya berisi latihan Pertemuan 4 dengan topik snack, lalu dikembangkan tiap minggu menjadi project akhir. Riwayatnya bisa dilihat di halaman commit.

## Fitur

- **Akun:** daftar dengan Gmail, login ke tabel `users` di Supabase, status login disimpan di SharedPreferences. Transaksi dan saldo kantong terpisah untuk tiap akun
- **Kantong:** tiga kantong dana, pindah dana lewat Bottom Sheet
- **Transaksi:** tambah, lihat, ubah, hapus (CRUD) dengan filter pemasukan dan pengeluaran
- **Harga:** harga TBS minggu ini dan CRUD harga pupuk
- **Laporan:** pemasukan, pengeluaran, dan rincian per kategori, bisa dibagikan
- **Kalkulator Jual TBS:** hitung uang yang diterima setelah potongan sortasi, hasilnya bisa langsung dicatat
- **Nota & QR:** foto nota timbang, buat QR nota, dan scan QR yang mengisi form transaksi otomatis

## 24 halaman

| | | | |
|:---:|:---:|:---:|:---:|
| ![Splash](docs/tldraw/layar/01_splash.webp)<br>1. Splash Screen | ![OnBoarding 1](docs/tldraw/layar/02_onboarding1.webp)<br>2. OnBoarding 1 | ![OnBoarding 2](docs/tldraw/layar/03_onboarding2.webp)<br>3. OnBoarding 2 | ![OnBoarding 3](docs/tldraw/layar/04_onboarding3.webp)<br>4. OnBoarding 3 |
| ![Login](docs/tldraw/layar/05_login.webp)<br>5. Login | ![Input Email](docs/tldraw/layar/06_input_email.webp)<br>6. Input Email | ![Registrasi](docs/tldraw/layar/07_register.webp)<br>7. Registrasi | ![Registrasi Berhasil](docs/tldraw/layar/08_register_berhasil.webp)<br>8. Registrasi Berhasil |
| ![Beranda](docs/tldraw/layar/09_beranda.webp)<br>9. Beranda | ![Kantong](docs/tldraw/layar/10_kantong.webp)<br>10. Kantong | ![Transaksi](docs/tldraw/layar/11_transaksi.webp)<br>11. Transaksi | ![Form Transaksi](docs/tldraw/layar/12_transaksi_form.webp)<br>12. Form Transaksi |
| ![Harga](docs/tldraw/layar/13_harga.webp)<br>13. Harga | ![Form Harga Pupuk](docs/tldraw/layar/14_harga_form.webp)<br>14. Form Harga Pupuk | ![Lainnya](docs/tldraw/layar/15_lainnya.webp)<br>15. Lainnya | ![Profil Developer](docs/tldraw/layar/16_profil.webp)<br>16. Profil Developer |
| ![Website BPDP](docs/tldraw/layar/17_webview_bpdp.webp)<br>17. Website BPDP | ![Foto Nota](docs/tldraw/layar/18_nota_foto.webp)<br>18. Nota: Foto | ![Scan QR](docs/tldraw/layar/19_nota_scan.webp)<br>19. Nota: Scan QR | ![Buat QR](docs/tldraw/layar/20_nota_buat_qr.webp)<br>20. Nota: Buat QR |
| ![Laporan Keuangan](docs/tldraw/layar/21_laporan.webp)<br>21. Laporan Keuangan | ![Kalkulator Jual TBS](docs/tldraw/layar/22_kalkulator.webp)<br>22. Kalkulator Jual TBS | ![Bantuan](docs/tldraw/layar/23_bantuan.webp)<br>23. Bantuan | ![Tentang Aplikasi](docs/tldraw/layar/24_tentang.webp)<br>24. Tentang Aplikasi |

## Komponen per pertemuan

| Pertemuan | Komponen | Dipakai di halaman |
|---|---|---|
| P2 | TextView, EditText, Button, Toast | semua halaman, form di 5 sampai 7 |
| P3 | ImageView, font, warna, Intent | 1, 5, 9, 15 |
| P4 | MaterialCardView, MaterialAlertDialog, Snackbar, putExtra | 9, 10, 11, 21, 23 |
| P5 | Toolbar, Option Menu, WebView, Vector Asset | 6, 7, 17, 21 |
| P6 | Splash Screen, SharedPreferences | 1, 5, 10 |
| P7 | Fragment, BottomNavigationView | 9, 10, 11, 13, 15 |
| P8 | Bottom Sheet, bagikan ke aplikasi lain | 9, 10 |
| P10 | ListView, GridLayout, TextInputLayout, Chip, Glide | 9, 11, 12, 13, 23 |
| P11 | RecyclerView, ViewPager2, DotsIndicator, TabLayout | 2 sampai 4, 9, 11, 18 sampai 20 |
| P12 | Retrofit, coroutine, Supabase | 5, 7, 11 sampai 14, 21 |
| P13 | FloatingActionButton, Room (kini diganti Supabase) | 11, 13 |
| P14 | Kamera, CameraX, ML Kit, ZXing | 18, 19, 20 |

## Struktur kode

```
app/src/main/java/com/example/nba_chitato/
├── SplashScreenActivity, AuthActivity, BaseActivity
├── OnBoarding/   3 slide pengenalan
├── Registrasi/   daftar dengan Gmail
├── Beranda/  Kantong/  Transaksi/  Harga/  Lainnya/   5 menu utama
├── Laporan/  Nota/   laporan keuangan, kamera dan QR
└── Data/
    ├── Api/      SupabaseApiClient, SupabaseApiService
    └── Model/    UserModel, TransaksiModel, HargaPupukModel
```

## Menjalankan

1. Buka folder ini di Android Studio, tunggu Gradle selesai sinkron.
2. Jalankan di HP atau emulator Android 10 ke atas dengan koneksi internet.
3. Daftar akun baru lewat tombol **Daftar dengan Gmail**, lalu masuk.
