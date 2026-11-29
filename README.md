# AURORA Trading Analyzer

Aplikasi Android sederhana untuk membaca data pasar publik Deriv dan menampilkan analisis teknikal awal.

## Fitur beta
- WebView Android yang memuat dashboard AURORA lokal.
- Mengambil daftar instrumen Synthetic dari Deriv.
- Candle 1 menit, EMA 20/50, RSI 14, ATR 14.
- Status sinyal BUY / SELL / WAIT berdasarkan aturan teknikal sederhana.
- Tidak melakukan transaksi dan tidak meminta kredensial Deriv.

## Build APK
GitHub Actions akan membangun APK debug setiap push ke branch `main` atau melalui tombol **Run workflow**.

1. Buka tab **Actions**.
2. Pilih **Build AURORA Android APK**.
3. Jalankan workflow bila belum berjalan otomatis.
4. Unduh artifact `aurora-debug-apk`.
5. Ekstrak ZIP artifact dan pasang `app-debug.apk` di Android.

## Catatan
Ini prototipe beta. Strategi saat ini hanya EMA/RSI/ATR dan candle confirmation; belum mengimplementasikan keseluruhan SMC/ICT, belum diuji profitabilitas, dan bukan nasihat investasi. Data pasar memerlukan internet dan koneksi dapat berhenti saat Android membatasi aktivitas aplikasi di latar belakang.

Lisensi: MIT.
