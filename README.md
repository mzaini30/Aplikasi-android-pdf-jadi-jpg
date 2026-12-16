# PDF ke JPG (Android)

Aplikasi Android (Kotlin) untuk mengonversi PDF menjadi gambar JPG, satu file per halaman.

## Cara install (APK)
1. Download rilis terbaru: `dist/PdfToJpg-v1.6-release.apk` (GitHub tidak menampilkan tombol download untuk file biner — klik **Code → Download ZIP** lalu ekstrak). Untuk Play Store: `dist/PdfToJpg-v1.6-release.aab`.
2. Salin ke HP, buka, dan install. Saat diminta, izinkan **Install dari sumber tidak dikenal** di pengaturan.
3. Buka aplikasi → **Pilih PDF** → hasil JPG tersimpan di **folder `Download/PdfToJpg`** (penyimpanan internal) — langsung terlihat di file manager & galeri.

> Rilis di `dist/` ditandatangani keystore produksi (`mzaini30`) — siap Play Store. Release build butuh `keystore/keystore.properties` + `keystore/mzaini30.key` (gitignored).

## Cara build sendiri
Butuh JDK 17 + Android SDK (platform 36).

```
./gradlew assembleRelease bundleRelease   # Linux/macOS
gradlew.bat assembleRelease bundleRelease # Windows
```

Hasil: `app/build/outputs/apk/release/app-release.apk` + `app/build/outputs/bundle/release/app-release.aab`

## Detail teknis
- `android.graphics.pdf.PdfRenderer`, render 2x resolusi, JPEG kualitas 95
- Pilihan file via SAF (`ACTION_OPEN_DOCUMENT`) — tanpa izin runtime
- minSdk 29 (Android 10 ke atas); target/compile 36 (syarat Play Store)
- Hasil JPG: `Download/PdfToJpg` — via `MediaStore.Downloads` (tanpa izin, minSdk selalu ≥ 29)
- Application ID: `com.mzaini30.pdfkejpg`
- Konversi di thread latar; bitmap di-recycle per halaman
