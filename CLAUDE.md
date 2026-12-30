# Kalaras (Android, tugas akhir)

Aplikasi Android native untuk Kalaras (Penjadwal Cerdas Mahasiswa). Acuan di `docs/`:
- `PTD-Mobile.md`: satu-satunya acuan teknologi. Bila PRD menyebut tech stack lain, PTD yang berlaku.
- `PRD Penjadwal Cerdas Mahasiswa (versi demo).md`: perilaku produk, rumus skor, aturan keputusan.
- `KALARAS-KONTEKS.md`: keputusan terbaru pemilik proyek.
- `DESIGN-PWA.md`: token desain PWA; tipografi, bentuk, dan warna statusnya juga dipakai di Android.
- `DESIGN-ANDROID.md`: warna Android, arah gaya, maskot, dan larangan AI slop. Baca sebelum mengubah tampilan atau teks layar.

Proyek ini **tidak boleh** dipakai untuk Hacking Day Hackvidia (versi lomba adalah PWA terpisah).

## Aturan
- Hanya dua modul: `:app` dan `:engine`; jangan menambah modul tanpa diminta. Susunan paket dan pola MVVM ada di `docs/ARSITEKTUR.md`.
- Gaya kode: `.editorconfig` (ktlint, baris maksimal 120). Nama bermakna (bukan satu huruf, kecuali notasi rumus PRD seperti R, J, M, Q); satu composable satu tugas.
- `:engine` adalah Kotlin murni: tidak boleh mengimpor Android, Compose, atau supabase-kt. Semua angka yang bisa dikalibrasi ada di `EngineConfig.kt`.
- Mesin aturan menghitung (bentrok, skor, poin, penempatan jadwal); LLM hanya mengekstrak dan menjelaskan. Hasil AI berstatus draf sampai dikonfirmasi pengguna.
- Versi dependensi hanya di `gradle/libs.versions.toml`; cek repositori Maven, jangan menulis versi dari ingatan.
- Kunci LLM hanya di Supabase secrets. Di klien hanya URL Supabase dan anon key, dibaca dari `local.properties` (`supabase.url`, `supabase.anonKey`) lewat `BuildConfig`.
- Zona waktu Asia/Jakarta selalu eksplisit; tidak ada jam sistem tersembunyi di engine.
- Item `[KEPUTUSAN TERBUKA]` di PTD belum diputuskan; ajukan sebagai usulan, jangan dianggap keputusan.

## Skill (di `.claude/skills`)
- `ponytail`: pakai setiap menulis atau mengubah kode. `ponytail-review`: sebelum commit perubahan besar.
- `unslop-anything`: sebelum menyebut sebuah layar selesai.
- `jetpack-compose-performance`, `testing-setup`, `edge-to-edge`: sesuai tugasnya.
- Bila saran skill berbeda dengan PTD (misalnya Hilt), PTD yang berlaku.

## Perintah
JDK: pakai JBR Android Studio (`C:/Program Files/Android/Android Studio/jbr`, Java 25).
- `./gradlew periksa`: semua uji dan build APK debug
- `./gradlew :engine:test`: uji mesin aturan (JVM, tanpa emulator)
- `./gradlew :app:assembleDebug`: build APK debug
