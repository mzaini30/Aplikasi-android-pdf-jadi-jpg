# PDF ke JPG (Android)

Aplikasi Android (Kotlin) untuk mengonversi PDF menjadi gambar JPG, satu file per halaman.

## Cara install (APK)
1. Download APK terbaru: `dist/PdfToJpg-v1.4-debug.apk` (GitHub tidak menampilkan tombol download untuk file biner — klik **Code → Download ZIP** lalu ekstrak).
2. Salin ke HP, buka, dan install. Saat diminta, izinkan **Install dari sumber tidak dikenal** di pengaturan.
3. Buka aplikasi → **Pilih PDF** → hasil JPG tersimpan di **folder `Download/PdfToJpg`** (penyimpanan internal) — langsung terlihat di file manager & galeri.

> APK ini build debug (ttd debug key), untuk testing internal — bukan untuk Play Store.

## Cara build sendiri
Butuh JDK 17 + Android SDK (platform 36).

```
./gradlew assembleDebug        # Linux/macOS
gradlew.bat assembleDebug      # Windows
```

Hasil: `app/build/outputs/apk/debug/app-debug.apk`

## Detail teknis
- `android.graphics.pdf.PdfRenderer`, render 2x resolusi, JPEG kualitas 95
- Pilihan file via SAF (`ACTION_OPEN_DOCUMENT`) — tanpa izin runtime
- minSdk 36 (Android 16 ke atas); target/compile 36
- Hasil JPG: `Download/PdfToJpg` — via `MediaStore.Downloads` (tanpa izin, minSdk selalu ≥ 29)
- Application ID: `com.mzaini30.pdfkejpg`
- Konversi di thread latar; bitmap di-recycle per halaman
