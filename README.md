# A72 AI STUDIO — Android starter project

## Ringkasan
Aplikasi Android native untuk membuat prompt foto dan video secara offline.
Mesin prompt versi awal memakai pendekatan hybrid: template + aturan penyusunan teks.
Tidak memakai API eksternal, akun pengguna, server, atau biaya berlangganan.

## Persyaratan
- Android Studio (versi stabil terbaru)
- JDK 17
- Android SDK Platform 35
- Android device Android 6.0+ (API 23) atau emulator

## Cara membuka
1. Ekstrak ZIP.
2. Buka Android Studio → Open.
3. Pilih folder `A72_AI_STUDIO` (folder yang berisi `settings.gradle.kts`).
4. Tunggu Gradle Sync selesai.
5. Jika diminta, pasang Android SDK 35 dan gunakan JDK 17.
6. Hubungkan HP dengan USB debugging aktif atau jalankan emulator.
7. Tekan Run ▶.

## Membuat APK
Android Studio → Build → Build Bundle(s) / APK(s) → Build APK(s).
APK debug biasanya tersedia di:
`app/build/outputs/apk/debug/app-debug.apk`

## Fitur yang sudah ada
- Home screen A72 AI STUDIO
- Photo Prompt generator
- Video Prompt generator dengan durasi target 30/45/60 detik
- Pilihan gaya, bahasa, rasio, kamera, pencahayaan
- Negative prompt
- Storyboard 6 scene untuk video 60 detik
- Copy prompt dan share
- Penyimpanan riwayat lokal menggunakan Room
- Daftar favorit (kolom favorit sudah disediakan pada database; tombol favorit lanjutan dapat ditambahkan)

## Catatan penting
- Ini adalah starter project yang bisa dibuka dan dikembangkan di Android Studio, bukan APK yang sudah dikompilasi dan diuji pada perangkat.
- Mesin hybrid ini bukan LLM/ChatGPT. Ia merangkai prompt dari input, template, dan aturan lokal. Karena tidak ada API/model AI, hasilnya tidak memiliki pemahaman bebas seperti chatbot.
- Generator video hanya membuat prompt dan storyboard; tidak merender video.
- Tidak ada backend atau sinkronisasi cloud. Data tersimpan di perangkat.
