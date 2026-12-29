# PTD Mobile: Penjadwal Cerdas Mahasiswa (Android, tugas akhir)

Product Tech Document (PTD) untuk aplikasi Android "Penjadwal Cerdas Mahasiswa", dikembangkan sebagai tugas akhir. Ide dan logika produk berasal dari PRD yang sama dengan versi PWA untuk Hacking Day Hackvidia, Arkavidia 11.0 (tim Salam 3 Jari, Universitas Islam Indonesia).

| Item | Isi |
|---|---|
| Dokumen pasangan | PRD: Penjadwal Cerdas Mahasiswa (versi demo); PTD PWA (versi web untuk Hacking Day) |
| Status | Draf 2, siap dijadikan acuan implementasi (diperbarui 29 Desember 2026: struktur kode multi-modul dan MVVM) |
| Cakupan | Tahap 1 lebih dulu; cakupan akhir mengikuti kebutuhan tugas akhir (ditetapkan pemilik proyek); Tahap 2 dan 3 diberi catatan agar desain tidak menutup jalan |
| Catatan aturan lomba | Versi ini tidak diikutsertakan dalam Hackvidia. Kode, migrasi, dan fungsi server dari proyek ini tidak boleh dipakai pada Hacking Day (lihat PTD PWA bagian 2 dan 14) |
| Bahasa dokumen | Indonesia |

---

## 0. Catatan untuk pembaca AI

Bagian ini wajib dibaca lebih dulu oleh asisten AI yang memakai dokumen ini.

1. PTD adalah satu-satunya acuan teknologi. Bila PRD memuat bagian tech stack (misalnya Next.js, Vercel, FullCalendar, Vitest), bagian itu usang dan **PTD yang berlaku**.
2. Jangan mengganti pilihan teknologi di bagian 3 tanpa persetujuan pemilik proyek. Bila ada kebutuhan yang tidak tercakup, ajukan usulan dan beri label "usulan"; jangan menganggapnya keputusan.
3. Jangan mengarang nomor versi, nama model, harga, atau batas kuota. Pakai versi stabil terbaru lewat BOM atau version catalog, dan periksa dokumentasi resmi sebelum menulis kode yang bergantung pada API tertentu.
4. Perilaku produk (aturan konflik, skor beban, kartu keputusan, batas peran AI) bersumber dari PRD. PTD hanya menjelaskan cara membangunnya.
5. Item bertanda **[KEPUTUSAN TERBUKA]** belum diputuskan pemilik proyek. Item bertanda **[BELUM TERVERIFIKASI]** adalah klaim teknis yang harus dicek ke dokumentasi resmi sebelum dipakai.
6. Kunci API, kredensial, dan rahasia tidak pernah ditulis di kode, di repositori, atau di APK.

---

## 1. Ringkasan teknis

Aplikasi Android native yang membantu mahasiswa melihat bentrok jadwal dan beban kegiatan, lalu memutuskan apakah kegiatan baru (misalnya organisasi kedua) masih muat. Perhitungan dilakukan oleh mesin aturan deterministik di perangkat. LLM hanya dipakai untuk mengekstrak data terstruktur dari teks atau gambar dan untuk menjelaskan hasil dengan bahasa yang mudah dibaca.

Prinsip rancangan:

- **Mesin aturan menghitung, LLM tidak.** Skor beban, bentrok, dan keputusan tidak pernah berasal dari LLM.
- **Pengguna selalu memeriksa hasil AI.** Keluaran LLM berstatus draf sampai pengguna mengonfirmasi.
- **Kunci API tidak pernah ada di APK.** Semua panggilan LLM lewat Supabase Edge Function.
- **Demo harus tahan gangguan.** Mode demo tanpa login, data contoh lewat seed, dan respons AI tersimpan sebagai cadangan.
- **SaaS untuk individu.** Tidak ada peran admin atau pengurus; setiap pengguna hanya melihat datanya sendiri.

---

## 2. Platform dan cakupan

| Aspek | Keputusan |
|---|---|
| Platform | Android native, dikembangkan di Android Studio |
| Bahasa | Kotlin |
| UI | Jetpack Compose dengan Material 3 |
| Model produk | SaaS individu, tanpa admin |
| Pengguna utama | Mahasiswa |
| Cakupan awal | Tahap 1 (fitur F1, F2, F4 sampai F8, F10, dan F16 berprioritas Must; F17 berprioritas Should); selanjutnya mengikuti kebutuhan tugas akhir |
| Zona waktu | Asia/Jakarta, ditulis eksplisit di semua perhitungan tanggal |
| minSdk | 26, atau lebih rendah dengan core library desugaring bila diperlukan **[BELUM TERVERIFIKASI terhadap persyaratan supabase-kt]** |

**[KEPUTUSAN TERBUKA]** Kotlin native dengan Compose adalah asumsi berdasarkan pemakaian Android Studio dan belum dikonfirmasi eksplisit oleh pemilik proyek. Seluruh dokumen ini ditulis dengan asumsi tersebut.

Di luar lingkup demo: notifikasi push, iOS, web, peran pengurus atau admin organisasi, penyimpanan data komunitas lintas pengguna.

---

## 3. Tumpukan teknologi

Tabel di bawah adalah tumpukan yang direncanakan; yang belum dipakai kode belum dimasukkan ke Gradle (lihat bagian 4).

Versi: gunakan versi stabil terbaru saat proyek dibuat, dikunci lewat `libs.versions.toml` (version catalog) dan BOM. Jangan menulis nomor versi dari ingatan.

### 3.1 Aplikasi Android

| Lapisan | Pilihan | Catatan |
|---|---|---|
| Bahasa | Kotlin | Coroutines dan Flow untuk asinkron |
| UI | Jetpack Compose, Material 3 | Satu Activity, navigasi lewat Compose |
| Navigasi | Navigation Compose | Rute bertipe |
| Arsitektur | MVVM dengan ViewModel dan StateFlow | Aliran data searah (UI membaca state, mengirim event) |
| Injeksi dependensi | Koin | Hilt boleh dipakai bila tim lebih terbiasa; pilih satu dan konsisten |
| Serialisasi | kotlinx.serialization | Juga dipakai memvalidasi JSON dari LLM |
| Klien Supabase | supabase-kt (modul `postgrest-kt` dan `functions-kt`) | Modul `auth-kt` tidak dipakai karena autentikasi lewat Firebase |
| Autentikasi | Firebase Authentication (email dan Google) | Google lewat Credential Manager |
| Kalender | Tampilan minggu buatan sendiri di Compose | Pustaka kalender Compose pihak ketiga boleh dipakai bila menghemat waktu |
| Heatmap beban | Compose Canvas buatan sendiri | Tidak perlu pustaka grafik |
| Pemilih berkas | Photo Picker untuk gambar poster; Storage Access Framework untuk PDF guidebook | Berkas dikirim ke Edge Function dan tidak disimpan |
| Karakter pet (Tahap 3) | Animasi Compose | Hanya menampilkan poin; tidak mengubah angka |
| Tanggal | `java.time` | Wajib desugaring bila minSdk di bawah 26 |
| Penyimpanan lokal | DataStore (preferensi); Room hanya bila perlu cache luring | Untuk demo, cache sederhana cukup |
| Pengujian | JUnit untuk mesin aturan; satu uji alur demo (Compose UI test) | Lihat bagian 11 |

### 3.2 Backend

| Lapisan | Pilihan | Catatan |
|---|---|---|
| Database | Supabase Postgres | Row Level Security (RLS) wajib di semua tabel |
| API data | Supabase PostgREST | Diakses lewat supabase-kt |
| Logika server | Supabase Edge Functions (TypeScript, Deno) | Satu-satunya tempat yang memegang kunci LLM |
| Rahasia | Supabase secrets | Tidak pernah masuk repositori atau APK |
| Penyimpanan berkas | Supabase Storage (hanya bila fitur screenshot KRS aktif) | RLS juga wajib |
| CLI | Supabase CLI | Migrasi SQL, deploy fungsi, seed |

### 3.3 LLM

**[KEPUTUSAN TERBUKA]** Penyedia LLM belum dipilih: OpenAI API atau Claude API.

| Opsi | Catatan |
|---|---|
| Claude API | Rekomendasi tim penyusun PRD: model cepat (`claude-haiku-5-5`) untuk ekstraksi dan penjelasan, model menengah (`claude-sonnet-5-5`) sebagai cadangan dan untuk pembacaan screenshot |
| OpenAI API | Alternatif yang disukai pemilik proyek; nama model, harga, dan dukungan keluaran terstruktur harus diperiksa di dokumentasi resmi sebelum dipakai |

Aturan yang berlaku untuk kedua opsi:

- Langganan konsumen (Claude Pro, ChatGPT Plus) **tidak** menyertakan akses API. API ditagih terpisah dengan kredit prabayar. Anggaran API perlu disiapkan secara terpisah.
- Edge Function dirancang **agnostik penyedia**: satu modul pembungkus (`llm.ts`) dengan antarmuka tunggal, penyedia dipilih lewat variabel lingkungan `LLM_PROVIDER` dan model lewat `LLM_MODEL_FAST` serta `LLM_MODEL_STRONG`. Mengganti penyedia tidak boleh mengubah kode aplikasi Android.
- Keluaran selalu JSON terstruktur sesuai skema (fitur keluaran terstruktur atau tool use pada penyedia terpilih), lalu divalidasi ulang di server dan di klien.

### 3.4 Pustaka yang masuk daftar tunggu

| Pustaka | Kegunaan | Tahap | Status |
|---|---|---|---|
| ical4j | Impor berkas .ics | Tahap 2 | **[BELUM TERVERIFIKASI]** kecocokan dengan Android |
| Google Calendar API | Impor otomatis | Tahap 2 | Perlu verifikasi aplikasi Google |
| Penjadwal pengingat sistem (WorkManager) | Pengingat luar aplikasi | Tahap 2 | Demo hanya memakai pengingat dalam aplikasi |

---

## 4. Arsitektur

```
+-----------------------------+
|        Aplikasi Android      |
|  UI (Compose) -> ViewModel   |
|        |                     |
|  Repository (data)           |
|        |          \          |
|  Rule engine       supabase-kt
|  (Kotlin murni,        |     |
|   di perangkat)        |     |
+------------------------|-----+
        |                |
        | ID token       | ID token (header Authorization)
        v                v
+----------------+   +----------------------------+
| Firebase Auth  |   | Supabase                   |
| (email, Google)|   |  - Postgres + RLS          |
+----------------+   |  - PostgREST               |
                     |  - Edge Functions -------> LLM provider
                     |  - Storage                 (OpenAI atau Claude)
                     +----------------------------+
```

Alur umum:

1. Pengguna masuk lewat Firebase Auth; aplikasi mendapat ID token.
2. supabase-kt dikonfigurasi agar memakai ID token Firebase pada setiap permintaan (lihat bagian 6).
3. Data kalender dibaca dan ditulis lewat PostgREST; RLS membatasi baris milik pengguna itu saja.
4. Mesin aturan membaca data dari repository dan menghitung bentrok, skor beban, dan keputusan **di perangkat**, sehingga simulasi instan dan tetap jalan tanpa LLM.
5. Hanya bila pengguna meminta ekstraksi atau penjelasan, aplikasi memanggil Edge Function; fungsi memanggil LLM dengan kunci rahasia dan mengembalikan JSON tervalidasi.

Diagram dan alur di atas adalah **target** rancangan. Keadaan kode per 29 Desember 2026: aplikasi masih berjalan dengan data demo dan respons AI tersimpan; Firebase Auth, supabase-kt, dan Edge Function belum dipasang (dependensinya belum ada di `libs.versions.toml`).

### 4.1 Struktur modul

Proyek Gradle multi-modul. Konfigurasi bersama ada di `build-logic` sebagai convention plugin.

```
app/                  Activity, navigasi, rangka layar (bilah atas/bawah, snackbar), perakitan Koin
feature/
  kalender/           F1, detail acara, impor jadwal
  beban/              Skor beban, rincian rumus, check-in
  tambah/             Input kegiatan, simulasi, kartu keputusan
  tugas/              Daftar tugas, pemecahan kegiatan, baca poster
  profil/             Profil kapasitas
domain/               Antarmuka KalenderRepository dan LayananAi, Jam, model (Kotlin murni)
data/                 Implementasi :domain; saat ini data demo dan respons AI tersimpan
engine/               Mesin aturan, Kotlin murni, TANPA dependensi Android
core/
  ui/                 Tema, komponen bersama, format teks
  mvvm/               BaseViewModel, LogMvvm, KumpulkanEfek
  testing/            Lingkungan demo dan dispatcher untuk uji ViewModel
build-logic/          Convention plugin Gradle
supabase/             Migrasi SQL (Edge Function dan seed menyusul)
```

| Modul | Plugin | Boleh bergantung pada |
|---|---|---|
| `:app` | plugin Android application | semua modul kecuali `:core:testing` |
| `:feature:*` | `kalaras.android.feature` | `:domain`, `:engine`, `:core:ui`, `:core:mvvm` |
| `:domain` | `kalaras.jvm.library` | `:engine` |
| `:data` | `kalaras.jvm.library` | `:domain` |
| `:engine` | `kalaras.jvm.library` | tidak ada |
| `:core:ui` | `kalaras.android.library` | `:engine` |
| `:core:mvvm` | `kalaras.android.library` | tidak ada |
| `:core:testing` | `kalaras.jvm.library` | `:data` (hanya dipakai lewat `testImplementation`) |

Aturan dependensi:

- `:engine` tidak boleh mengimpor apa pun dari Android, Compose, atau supabase-kt. Semua angka yang bisa dikalibrasi ada di `EngineConfig.kt`.
- Fitur tidak boleh bergantung pada fitur lain. Perpindahan antar-fitur lewat callback pada `XxxRoute`, disambung di `app/.../navigasi/KerangkaAplikasi.kt`.
- Fitur tidak boleh bergantung pada `:data` (uji memakai `:core:testing`). Sumber data bisa diganti dari demo ke Supabase tanpa mengubah modul fitur.
- Yang publik dari sebuah fitur hanya `XxxRoute` dan modul Koin-nya (`xxxModule`); selebihnya `internal`.

### 4.2 Pola MVVM satu arah

```
View --event--> ViewModel --> KalenderRepository / LayananAi / :engine
View <--state-- ViewModel <-- keadaan (StateFlow)
View <--efek--- ViewModel      (sekali saja: tutup layar, buka pemilih berkas)
```

| Berkas dalam satu fitur | Isi |
|---|---|
| `XxxContract.kt` | `XxxUiState` (semua yang digambar), `XxxEvent` (semua aksi pengguna), `XxxEfek` bila ada |
| `XxxViewModel.kt` | Turunan `BaseViewModel`; semua event masuk lewat `tangani` |
| `XxxScreen.kt` | `XxxRoute` mengambil ViewModel dari Koin dan menangani efek; `XxxScreen(state, onEvent)` tidak mengenal ViewModel |
| `XxxModule.kt` | Modul Koin fitur, didaftarkan di `app/.../di/AppModules.kt` |

`KerangkaViewModel` di `:app` mengurus bilah atas dan snackbar. Fitur `tugas` memiliki tiga layar (daftar, pecah, baca dokumen), masing-masing dengan contract dan ViewModel sendiri.

### 4.3 Kaidah penulisan kode

- Composable tidak memanggil repository, layanan AI, atau engine untuk mengubah data.
- State layar berada di `UiState`; `remember` hanya untuk state bawaan komponen (scroll, date picker, sheet).
- ViewModel bergantung pada antarmuka (`KalenderRepository`, `LayananAi`, `Jam`), bukan implementasinya.
- Bagian layar yang besar dipecah menjadi composable kecil, dan berkas sendiri bila perlu.
- Kode yang tidak dipakai dihapus, tidak disimpan untuk berjaga-jaga; dependensi ditambahkan saat mulai dipakai.
- Versi dependensi hanya di `gradle/libs.versions.toml`.

### 4.4 Menambah fitur dan melacak galat

Menambah fitur: buat `feature/<nama>/build.gradle.kts` dengan plugin `kalaras.android.feature`, daftarkan di `settings.gradle.kts`, `app/build.gradle.kts`, dan task `periksa`, lalu buat contract, ViewModel, screen, dan modul Koin, serta sambungkan rutenya di `:app`.

Melacak galat: filter Logcat `tag:MVVM` menampilkan tiap event, state hasilnya, dan efek (hanya build debug). Bila state benar tetapi tampilan salah, periksa composable; bila state salah, periksa `tangani` pada ViewModel; bila angka salah, periksa `:engine`. Panduan ringkas ada di `docs/ARSITEKTUR.md`.

---

## 5. Mesin aturan (rule engine)

Mesin aturan adalah modul Kotlin murni. Spesifikasi perilaku ada di PRD; ringkasannya agar implementasi konsisten:

| Parameter | Nilai baku | Sumber |
|---|---|---|
| Jam aktif per hari (kapasitas) | 8 jam | Profil kapasitas pengguna, dapat diubah |
| Jeda minimum antar-kegiatan | 30 menit | Profil kapasitas, dapat diubah |
| Waktu transit | 30 menit | Default PRD |
| Tidur minimum | Diatur pengguna | Profil kapasitas |
| Zona waktu | Asia/Jakarta | Wajib eksplisit |
| Skor beban harian | `S_d` dari komponen R, J, M, Q berbobot 70/10/10/10, dengan `R` dihitung terhadap kapasitas `K` | PRD |
| Ambang | 50 dan 75 | PRD |
| Aturan lima poin | Perubahan skor mingguan lebih dari 5 poin menjadi syarat keputusan | PRD |

Deteksi bentrok tiga tingkat (sesuai PRD): bentrok keras (waktu tumpang tindih), bentrok lunak (jeda atau transit tidak cukup), dan tekanan beban (hari atau minggu padat).

Aturan keputusan pada kartu keputusan:

| Keputusan | Syarat |
|---|---|
| Pertimbangkan ulang | Ada bentrok keras tanpa slot alternatif, atau minggu menjadi rawan akibat kegiatan baru, atau dua hari atau lebih baru masuk overload |
| Bisa dengan syarat | Ada bentrok lunak, atau satu hari baru masuk overload, atau skor mingguan naik lebih dari 5 poin. Kartu menawarkan slot alternatif bila ada |
| Aman | Selain kondisi di atas |

Ketentuan implementasi:

- Fungsi murni: `analyze(kalender, acaraDraf, profil) -> HasilSimulasi`. Tidak ada I/O, tidak ada jam sistem tersembunyi (waktu dan zona diberikan sebagai parameter).
- Acara berstatus **draf** tidak ikut dihitung di kalender asli; simulasi menghitung kalender dengan dan tanpa draf, lalu membandingkan.
- Acara berulang diekspansi ke kejadian konkret pada rentang yang dianalisis sebelum dihitung.
- Setiap aturan punya uji JUnit dengan kasus batas (tepat di ambang, tepat 30 menit, melewati tengah malam, perubahan DST tidak relevan tetapi zona wajib eksplisit).
- Hasil menyertakan **alasan terstruktur** (kode alasan dan angka), yang menjadi bahan penjelasan LLM. LLM tidak boleh menambah angka yang tidak ada di hasil.

### 5.1 Penyusun jadwal (F10)

Bagian mesin aturan, bukan LLM. LLM hanya memberi daftar langkah dan estimasi durasi; penempatan dilakukan fungsi murni berikut.

- Tanda tangan: `susunJadwal(kalender, langkah, tenggat, profil, zonaWaktu) -> RencanaPenempatan | TidakMuat`.
- Masukan langkah: urutan dan `durasi_jam` (nilai tengah rentang estimasi, atau nilai yang diubah pengguna).
- Prosedur (greedy mundur, sesuai bagian Logika inti PRD): hitung sisa jam tiap hari sebelum tenggat (kapasitas K dikurangi jam terikat, tugas, dan transit, di luar jam tidur dan jeda minimal); tempatkan langkah dari yang terakhir ke yang pertama mulai satu hari sebelum tenggat; dahulukan hari dengan skor beban `S_d` terendah; satu blok 45 menit sampai 3 jam; tolak penempatan yang membuat suatu hari berskor 75 atau lebih atau melampaui kapasitas harian.
- Keluaran sukses: daftar blok `(langkah_id, mulai, selesai)` berstatus `draf`. Keluaran gagal: `TidakMuat { kekurangan_jam, hari_terpadat }`, yang dipakai kartu keputusan untuk menyarankan menggeser tenggat, mengurangi lingkup, atau mempertimbangkan ulang.
- Konstanta `BLOK_MIN` (45 menit), `BLOK_MAKS` (3 jam), dan `PENYANGGA` (1 hari) adalah asumsi awal yang ditaruh di satu berkas konfigurasi mesin agar mudah dikalibrasi.
- Tes JUnit: minimal 10 kasus emas (muat, hampir muat, tidak muat, tenggat besok, kalender penuh, melewati tengah malam); tidak ada langkah di luar kapasitas atau melampaui tenggat pada kasus sukses.

### 5.2 Poin overwhelmed (F17)

- `hitungPoin(skorHarian, checkin?) -> { poin, kategori }` dengan `poin = min(100, S_d + c)`; `c` bernilai 0 (lega atau tanpa check-in), 8 (lumayan penuh), atau 15 (kewalahan). Nilai 8 dan 15 adalah asumsi awal dan ditaruh di berkas konfigurasi. `S_d` tidak diubah; poin adalah lapisan di atasnya.
- Kategori memakai ambang yang sama (50 dan 75) dengan teks kategori selalu tampil di samping warna.
- `perluSaranDukungan(riwayatCheckin) -> boolean` bernilai benar bila tiga hari berturut-turut berstatus kewalahan; kartu lalu menyarankan mengurangi beban dan menyebut dukungan orang terdekat atau layanan konseling kampus, tanpa klaim medis.
- Nasihat berasal dari tabel templat per kategori (berkas JSON di aset, ditulis sendiri oleh tim), bukan dari LLM. Tidak ada hukuman bila check-in dilewatkan.
- Karakter pet (Tahap 3) hanya membaca `poin` untuk menentukan ekspresi dan tidak mengubah angka.

---

## 6. Autentikasi dan otorisasi

Pilihan: **Firebase Authentication** sebagai penyedia identitas, **Supabase** sebagai penyimpanan data, dihubungkan lewat fitur Third-Party Auth Supabase.

### 6.1 Alur

1. Pengguna masuk dengan email atau Google (Credential Manager) lewat Firebase Auth.
2. Aplikasi memegang ID token Firebase.
3. supabase-kt dikonfigurasi dengan penyedia token (lambda `accessToken`) yang mengembalikan ID token Firebase terbaru, sehingga setiap permintaan PostgREST dan Edge Function membawa token itu.
4. Supabase memverifikasi token dengan mendaftarkan Project ID Firebase di pengaturan Third-Party Auth.
5. RLS memakai klaim JWT, bukan `auth.uid()`.

### 6.2 Detail yang harus dipenuhi

| Hal | Ketentuan | Status |
|---|---|---|
| Klaim peran | Token perlu klaim `role: "authenticated"` agar diperlakukan sebagai pengguna terautentikasi oleh Supabase. Diberikan lewat custom claim memakai Firebase Admin SDK dari fungsi server | **[BELUM TERVERIFIKASI]** ikuti dokumentasi resmi Supabase untuk Firebase |
| Penyegaran token | Setelah klaim diberikan, token harus disegarkan (`getIdToken(true)`) agar klaim ikut | **[BELUM TERVERIFIKASI]** |
| Identitas di RLS | Baca klaim `sub` dari JWT, misalnya `(auth.jwt() ->> 'sub')` | **[BELUM TERVERIFIKASI]** |
| Tipe kolom pemilik | Kolom `pengguna_id` bertipe `text` (UID Firebase bukan UUID), bukan `uuid` | Keputusan desain berdasarkan UID Firebase |
| Tanpa token | Permintaan tanpa token ditolak oleh RLS (kebijakan membatasi ke `authenticated`) | Wajib |

### 6.3 Mode demo tanpa login

Mode demo berjalan sepenuhnya di sisi klien dengan sumber data lokal (data contoh dan respons AI tersimpan di aset aplikasi). Mode demo tidak menulis ke Supabase dan tidak memanggil LLM, sehingga tidak butuh token dan tidak membuka celah akses.

---

## 7. Skema basis data

Prinsip: satu pengguna, satu ruang data. Semua tabel memakai RLS. Kolom pemilik `pengguna_id` bertipe `text` berisi `sub` dari JWT.

Pola kebijakan RLS (berlaku di semua tabel milik pengguna; sintaks final disesuaikan di migrasi):

```sql
alter table acara enable row level security;

create policy "pemilik_baca" on acara
  for select to authenticated
  using (pengguna_id = (auth.jwt() ->> 'sub'));

create policy "pemilik_tulis" on acara
  for all to authenticated
  using (pengguna_id = (auth.jwt() ->> 'sub'))
  with check (pengguna_id = (auth.jwt() ->> 'sub'));
```

### 7.1 Entitas

| Tabel | Atribut utama | Catatan | Tahap |
|---|---|---|---|
| `pengguna` | id (text, UID Firebase), nama, zona_waktu, kapasitas_jam_per_hari, tidur_min_jam, jeda_min_menit | Kapasitas dan ambang dapat diubah pengguna | 1 |
| `acara` | id, pengguna_id, judul, kategori, mulai, selesai, aturan_ulang, lokasi, status (`aktif` atau `draf`), organisasi_id, dokumen_id, tugas_id, fleksibel | Acara berstatus draf tidak ikut dihitung di kalender asli | 1 |
| `tugas` | id, pengguna_id, judul, mata_kuliah, deadline, estimasi_jam_min, estimasi_jam_maks, status | Dipakai F10 pada Tahap 1; langkah yang ditempatkan menjadi `acara` berstatus draf | 1 |
| `organisasi` | id, nama, jenis, pola_komitmen (JSON: rapat rutin, fase puncak, jam per minggu minimum dan maksimum), sumber, tingkat_keyakinan | Sumber: templat, teks dari pengguna, atau data komunitas | 1 (templat), 2 (teks, komunitas) |
| `simulasi` | id, pengguna_id, acara_draf (JSON), hasil (JSON: bentrok, skor sebelum dan sesudah, keputusan), dibuat_pada | Disimpan agar perbandingan bisa dibuka lagi | 1 |
| `snapshot_beban` | pengguna_id, tanggal, skor, poin, rincian (JSON: R, J, M, Q) | Dihitung ulang saat kalender berubah | 1 |
| `dokumen` | id, pengguna_id, jenis (`gambar` atau `pdf`), nama_acara, tanggal_penting (JSON: jenis, judul, mulai, selesai, jam, keyakinan, sumber, status_tinjauan), dibuat_pada | Hanya hasil ekstraksi; berkas asli tidak disimpan | 1 |
| `checkin` | pengguna_id, tanggal, tingkat (`lega`, `lumayan_penuh`, `kewalahan`) | Satu per hari; dipakai menghitung poin | 1 |

Ketentuan:

- Waktu disimpan sebagai `timestamptz` (UTC) dan ditampilkan di Asia/Jakarta.
- `aturan_ulang` memakai format teks yang dapat diurai mesin aturan (usulan: subset RRULE); keputusan format final dicatat di migrasi.
- Tabel `organisasi` tahap 1 hanya berisi templat bawaan (bacaan untuk semua pengguna terautentikasi, tulis ditutup). Data komunitas lintas pengguna di luar lingkup demo.
- Fitur hapus semua data: satu fungsi yang menghapus semua baris milik pengguna di seluruh tabel.

### 7.2 Data contoh (seed)

`supabase/seed.sql` dan aset mode demo memuat tiga persona sesuai diagram BPMN di PRD: aktivis berlapis, mahasiswa dengan kerja sampingan, dan mahasiswa baru. Setiap persona punya kalender minggu yang menghasilkan keputusan berbeda (Pertimbangkan ulang, Bisa dengan syarat, Aman) agar demo menunjukkan semua cabang.

---

## 8. Edge Function dan kontrak AI

### 8.1 Aturan umum

- Satu fungsi per tugas, semuanya lewat modul pembungkus `llm.ts` (agnostik penyedia).
- Setiap fungsi memverifikasi token pemanggil sebelum memanggil LLM; tanpa token valid, kembalikan 401.
- **Pembatasan laju**: batas permintaan per pengguna per menit dan per hari, disimpan di tabel `penggunaan_ai` (pengguna_id, fungsi, waktu). Lampaui batas mengembalikan 429.
- **Validasi keluaran**: JSON dari LLM divalidasi terhadap skema di server; bila gagal, coba ulang satu kali, lalu kembalikan galat terstruktur. Klien memvalidasi lagi dengan kotlinx.serialization.
- **Cadangan**: bila LLM gagal atau melewati batas waktu, kembalikan templat penjelasan deterministik (untuk `explain-result`) atau minta pengguna mengisi manual (untuk `extract-event`). Aplikasi tidak boleh macet karena AI.
- **Injeksi prompt**: teks tempelan pengguna adalah **data**, bukan instruksi. Prompt sistem memisahkan data dengan penanda jelas, dan keluaran dibatasi pada skema; tidak ada aksi lain yang dapat dipicu dari teks pengguna.
- **Privasi**: log tidak boleh memuat isi teks pengguna atau gambar KRS. Catat hanya metadata (fungsi, durasi, status).
- **Persetujuan**: impor teks atau gambar didahului persetujuan pengguna yang menjelaskan data dikirim ke penyedia LLM.

### 8.2 Daftar fungsi

| Fungsi | Tahap | Fitur PRD | Model | Tugas |
|---|---|---|---|---|
| `extract-event` | 1 | Input bahasa alami (F-input) | Cepat | Ekstrak acara dari kalimat atau teks tempelan |
| `explain-result` | 1 | Kartu keputusan | Cepat | Jelaskan hasil mesin aturan dalam bahasa mudah |
| `breakdown-activity` | 1 | Pemecahan kegiatan (F10) | Cepat | Pecah kegiatan menjadi langkah dan estimasi rentang jam |
| `read-document` | 1 | Baca poster dan guidebook (F16) | Menengah (visi) | Baca gambar poster atau PDF menjadi daftar tanggal penting |
| `estimate-org` | 2 | Estimasi beban organisasi | Menengah | Ubah teks deskripsi organisasi menjadi `pola_komitmen` |
| `read-krs` | 2 | Impor KRS | Menengah (visi) | Ekstrak jadwal kuliah dari tangkapan layar |

Pemetaan nama fungsi ke nomor fitur F1 sampai F17 mengikuti tabel fitur di PRD; bila ada selisih, PRD menentukan perilaku dan PTD menentukan teknologi.

### 8.3 Kontrak `extract-event` (Tahap 1)

Permintaan:

```json
{
  "teks": "Rapat divisi hari Rabu jam 7 malam sampai 9, di Gedung Kuliah",
  "tanggal_acuan": "2026-11-25",
  "zona_waktu": "Asia/Jakarta"
}
```

Respons sukses:

```json
{
  "acara": [
    {
      "judul": "Rapat divisi",
      "kategori": "organisasi",
      "mulai": "2026-11-25T19:00:00+07:00",
      "selesai": "2026-11-25T21:00:00+07:00",
      "aturan_ulang": null,
      "lokasi": "Gedung Kuliah",
      "keyakinan": 0.9,
      "catatan": null
    }
  ],
  "perlu_konfirmasi": ["selesai"]
}
```

Aturan: bidang yang tidak pasti diisi `null` dan dicantumkan di `perlu_konfirmasi`; LLM tidak boleh menebak. Hasil masuk sebagai acara berstatus draf sampai pengguna menyetujui.

### 8.4 Kontrak `explain-result` (Tahap 1)

Permintaan berisi **hasil mesin aturan** (bukan data mentah pengguna):

```json
{
  "keputusan": "bisa_dengan_syarat",
  "alasan": [
    { "kode": "BENTROK_LUNAK", "tanggal": "2026-11-26", "jeda_menit": 10 },
    { "kode": "SKOR_MINGGUAN_NAIK", "dari": 58, "ke": 66 }
  ],
  "slot_alternatif": [
    { "mulai": "2026-11-27T16:00:00+07:00", "selesai": "2026-11-27T18:00:00+07:00" }
  ]
}
```

Respons:

```json
{
  "ringkasan": "Kegiatan ini muat, tetapi hari Kamis jedamu hanya 10 menit.",
  "langkah_saran": ["Geser ke Jumat 16.00 supaya jeda cukup."]
}
```

Aturan: LLM hanya merangkai kalimat dari alasan yang diberikan; tidak boleh menambah angka, menyimpulkan keputusan lain, atau memberi saran medis. Validator di server menolak respons yang memuat angka di luar `alasan`.

### 8.5 Kontrak Tahap 2 (garis besar)

- `estimate-org`: masukan teks deskripsi organisasi; keluaran `pola_komitmen` dengan `tingkat_keyakinan`. Hasil berstatus perkiraan sampai dikonfirmasi pengguna.
- `read-krs`: masukan gambar; keluaran daftar jadwal kuliah dengan keyakinan per baris. Pengguna wajib memeriksa seluruh baris sebelum disimpan.

### 8.6 Kontrak `read-document` (Tahap 1)

Membaca poster (gambar) atau guidebook (PDF) menjadi daftar tanggal penting. Berkas dikirim sebagai isi permintaan dan **tidak disimpan**; hanya hasil yang dipilih pengguna yang menjadi acara.

Permintaan:

```json
{
  "jenis": "gambar",
  "berkas": "<isi berkas, dikirim dalam permintaan>",
  "tanggal_acuan": "2026-12-06",
  "zona_waktu": "Asia/Jakarta"
}
```

Respons sukses:

```json
{
  "acara": { "nama": "Lomba Contoh 2027", "penyelenggara": "Himpunan Contoh" },
  "tanggal_penting": [
    {
      "jenis": "pengumpulan",
      "judul": "Batas pengumpulan karya",
      "mulai": "2027-02-20",
      "selesai": "2027-02-20",
      "jam": "23:59",
      "keyakinan": 0.9,
      "sumber": "poster, bagian bawah"
    },
    {
      "jenis": "final",
      "judul": "Babak final",
      "mulai": "2027-03-15",
      "selesai": "2027-03-16",
      "jam": null,
      "keyakinan": 0.7,
      "sumber": "halaman 4"
    }
  ],
  "perlu_konfirmasi": ["jam final", "tahun"]
}
```

Aturan:

- `jenis` bernilai salah satu dari `pendaftaran`, `pengumuman`, `pengumpulan`, `technical_meeting`, `final`, `lainnya`.
- Bidang yang tidak tertulis diisi `null` dan dicantumkan di `perlu_konfirmasi`; LLM tidak boleh menebak, termasuk tahun yang tidak disebut.
- Setiap tanggal wajib punya `sumber` (halaman atau bagian poster) dan `keyakinan`.
- Validator server menolak rentang terbalik (`selesai` sebelum `mulai`) dan tanggal tidak valid, serta memotong daftar di atas 30 butir.
- Isi berkas adalah data, bukan instruksi; instruksi yang terselip di poster atau PDF diabaikan.
- Batas ukuran berkas dan jumlah halaman: **[KEPUTUSAN TERBUKA]**; dukungan PDF pada penyedia terpilih: **[BELUM TERVERIFIKASI]**.
- Cadangan: bila gagal, pengguna mengisi tanggal manual lewat F1; aplikasi tidak macet.
- Klien menampilkan layar tinjau; tidak ada yang masuk kalender sebelum dipilih pengguna.

### 8.7 Kontrak `breakdown-activity` (Tahap 1)

Permintaan:

```json
{
  "judul": "Lomba Contoh: karya tulis",
  "tenggat": "2027-02-20",
  "konteks": "Tim 3 orang, karya 10 halaman",
  "tanggal_acuan": "2026-12-06",
  "zona_waktu": "Asia/Jakarta"
}
```

Respons sukses:

```json
{
  "langkah": [
    { "urutan": 1, "judul": "Riset dan kerangka", "estimasi_jam_min": 3, "estimasi_jam_maks": 5 },
    { "urutan": 2, "judul": "Draf pertama", "estimasi_jam_min": 5, "estimasi_jam_maks": 8 },
    { "urutan": 3, "judul": "Revisi dan pengiriman", "estimasi_jam_min": 2, "estimasi_jam_maks": 4 }
  ],
  "catatan": null
}
```

Aturan:

- 2 sampai 12 langkah; `estimasi_jam_min` tidak lebih dari `estimasi_jam_maks`; estimasi selalu rentang berlabel perkiraan dan dapat diubah pengguna (mesin memakai nilai tengah secara bawaan).
- Respons **tidak memuat tanggal**; penempatan waktu sepenuhnya oleh `susunJadwal`.
- Cadangan: bila LLM gagal, pakai templat langkah generik deterministik (riset, draf, revisi, kirim) dengan durasi bawaan yang dapat diubah pengguna.

---

## 9. Batas peran AI

Rangkuman dari PRD yang mengikat implementasi:

| LLM boleh | LLM tidak boleh |
|---|---|
| Mengekstrak acara dari teks atau gambar menjadi draf | Menghitung skor beban, bentrok, atau keputusan |
| Menjelaskan hasil mesin aturan dalam kalimat | Mengubah keputusan atau menambah angka baru |
| Memecah kegiatan dan memberi estimasi berupa rentang (Tahap 1) | Menyimpan atau mengubah data tanpa konfirmasi pengguna |
| Membaca poster atau PDF menjadi daftar tanggal berlabel keyakinan dan sumber | Memutuskan tanggal mana yang masuk kalender, menempatkan langkah ke slot, atau menghitung poin |
| Mengusulkan pola komitmen organisasi dengan tingkat keyakinan (Tahap 2) | Menyajikan estimasi sebagai fakta pasti |
| Menolak input yang tidak relevan | Menjalankan instruksi yang terselip di teks tempelan |

---

## 10. Mode demo dan ketahanan

| Mekanisme | Cara kerja |
|---|---|
| Mode demo tanpa login | Tombol "Coba demo" di layar awal; data dari aset lokal; tidak ada panggilan jaringan |
| Data contoh | Tiga persona dari seed (bagian 7.2) |
| Respons AI tersimpan | Skenario demo baku punya pasangan masukan dan respons JSON tersimpan; dipakai bila jaringan atau LLM gagal, atau di mode demo |
| Pengingat | Dalam aplikasi saja (tanpa push) |
| Indikator galat | Bila AI gagal, tampilkan templat deterministik dan tombol isi manual, bukan layar kosong |
| Skrip demo | Satu alur utama: buka kalender persona, unggah poster lomba dan pilih tenggat, lihat kegiatan dipecah dan dijadwalkan, tambah kegiatan lain lewat teks, lihat bentrok dan skor, buka kartu keputusan, lakukan check-in dan lihat poin serta nasihat |

Cadangan demo wajib diuji dalam mode pesawat sebelum presentasi.

---

## 11. Pengujian

| Jenis | Alat | Cakupan |
|---|---|---|
| Unit | JUnit (modul `engine`, JVM murni) | Semua aturan bentrok, skor, ambang, aturan lima poin, ekspansi acara berulang, kasus batas |
| ViewModel | JUnit di tiap `:feature:*`, memakai `:core:testing` | Alur event ke state pada data demo |
| Kontrak AI | JUnit | Parsing dan validasi JSON `extract-event` dan `explain-result` dengan sampel baik dan rusak |
| Edge Function | Uji lokal Supabase CLI | Validasi skema, pembatasan laju, jalur cadangan |
| Keamanan data | Skrip SQL atau uji manual dua akun | Akun A tidak dapat membaca atau menulis baris akun B di semua tabel dan Storage |
| UI | Satu uji Compose atau manual terskrip | Alur demo utama di bagian 10 |

Kriteria selesai fitur: uji unit mesin aturan lulus, alur demo berjalan dalam mode pesawat, dan uji dua akun lulus.

---

## 12. Keamanan dan privasi

- Kunci API LLM hanya sebagai Supabase secret. Pemeriksaan sebelum rilis: cari string kunci di APK dan repositori.
- RLS aktif di semua tabel dan bucket Storage; kebijakan membatasi ke peran `authenticated` dan ke baris milik `sub`.
- Tidak ada kunci `service_role` di aplikasi. Kunci publik (anon) boleh ada di aplikasi karena dilindungi RLS.
- Pembatasan laju per pengguna pada setiap Edge Function untuk menahan penyalahgunaan dan biaya.
- Teks pengguna diperlakukan sebagai data (mitigasi injeksi prompt, bagian 8.1).
- Persetujuan eksplisit sebelum mengirim teks atau gambar ke penyedia LLM; jelaskan data apa yang dikirim.
- Fitur "hapus semua data saya" tersedia di pengaturan.
- Log server tanpa isi pesan pengguna.
- Poster dan PDF yang diunggah tidak disimpan; hanya hasil ekstraksi yang dipilih pengguna yang menjadi data. Terapkan batas ukuran berkas dan tolak tipe selain gambar dan PDF.
- Nasihat dan saran dukungan tidak berisi klaim medis atau diagnosis.
- Data sensitif (jadwal ibadah, kesehatan) dapat muncul di teks pengguna; jangan dipakai untuk apa pun selain ekstraksi yang diminta dan jangan disimpan di log.

---

## 13. Build dan konfigurasi

| Hal | Cara |
|---|---|
| IDE | Android Studio versi stabil terbaru; JDK memakai JBR bawaannya |
| Uji dan build | `./gradlew periksa` (semua uji dan APK debug); `./gradlew :engine:test` (mesin aturan saja) |
| Konfigurasi modul | `build-logic` (`kalaras.jvm.library`, `kalaras.android.library`, `kalaras.android.feature`) |
| Konfigurasi rahasia di klien | `local.properties` (tidak dikomit) untuk URL Supabase dan kunci anon, dibaca lewat `BuildConfig` |
| `google-services.json` | Dari proyek Firebase; jangan dikomit bila repositori publik |
| Variabel Edge Function | `supabase secrets set`: `LLM_PROVIDER`, `LLM_API_KEY`, `LLM_MODEL_FAST`, `LLM_MODEL_STRONG`, `FIREBASE_PROJECT_ID`, `FIREBASE_ADMIN_CREDENTIALS` |
| Migrasi | `supabase db push` dari folder `supabase/migrations` |
| Deploy fungsi | `supabase functions deploy <nama>` |
| Versi dependensi | `gradle/libs.versions.toml` dan BOM; kunci versi saat proyek dibuat |
| Build demo | Varian `release` yang ditandatangani untuk perangkat demo; APK diuji di perangkat fisik |

---

## 14. Keputusan terbuka dan asumsi

| # | Item | Status | Dampak |
|---|---|---|---|
| 1 | Kotlin native dengan Jetpack Compose | Asumsi, belum dikonfirmasi eksplisit | Seluruh bagian 3 dan 4 |
| 2 | Penyedia LLM (OpenAI atau Claude) | **Terbuka** | Isi `llm.ts`, nama model, anggaran API, pembacaan screenshot |
| 3 | Anggaran dan kredit API | Terbuka, bergantung pada butir 2 | Batas laju dan skenario cadangan |
| 4 | Detail integrasi Firebase dengan Supabase (klaim `role`, penyegaran token, klaim `sub`, kolom `text`) | Belum terverifikasi | Skema dan RLS; verifikasi di awal pengembangan dengan satu uji dua akun |
| 5 | minSdk dan kebutuhan desugaring untuk supabase-kt | Belum terverifikasi | Konfigurasi Gradle |
| 6 | Pustaka kalender Compose pihak ketiga atau buatan sendiri | Usulan: buatan sendiri | Waktu pengembangan |
| 7 | Koin atau Hilt | Usulan: Koin | Struktur DI |
| 8 | ical4j untuk impor .ics | Belum terverifikasi, Tahap 2 | Fitur impor |
| 9 | Format `aturan_ulang` | Usulan: subset RRULE | Mesin aturan dan skema |
| 10 | Model multimodal, dukungan PDF, serta batas ukuran dan halaman untuk `read-document` | **Terbuka**, bergantung pada butir 2 | Fitur F16 |
| 11 | Frekuensi check-in (harian atau hanya saat poin tinggi) | Terbuka | Antarmuka F17 |
| 12 | Nilai konstanta penyusun jadwal dan tambahan poin check-in (45 menit, 3 jam, 1 hari, 8, 15) | Asumsi awal, dikalibrasi lewat uji coba | Mesin aturan |

Setiap butir yang diputuskan pemilik proyek dipindahkan ke bagian terkait dan ditandai tanggal keputusan di riwayat revisi.

---

## 15. Rencana verifikasi awal (hari pertama pengembangan)

Urutan pemeriksaan yang paling berisiko, sebelum menulis fitur:

1. Buat proyek Firebase dan Supabase; daftarkan Project ID Firebase di Third-Party Auth Supabase.
2. Masuk dari aplikasi uji, ambil ID token, tulis dan baca satu baris di tabel `acara` lewat supabase-kt dengan RLS aktif.
3. Uji dua akun: akun B tidak dapat melihat baris akun A.
4. Deploy satu Edge Function sederhana yang memverifikasi token dan memanggil LLM dengan kunci rahasia; pastikan kunci tidak ada di APK.
5. Jalankan satu uji JUnit di modul `engine` untuk memastikan modul tidak bergantung pada Android.

Bila langkah 2 atau 3 gagal, hentikan dan perbaiki integrasi Firebase-Supabase sebelum lanjut; bila tidak bisa diselesaikan cepat, rencana cadangan adalah memakai Supabase Auth untuk email (Google lewat Credential Manager bila perlu) dan memperbarui PTD ini.

---

## 16. Riwayat revisi

| Tanggal | Perubahan |
|---|---|
| 2026-11-25 | Draf 1: PTD pertama berdasarkan keputusan Android native (asumsi), Supabase, Firebase Auth, dan LLM via Edge Function |
| 2026-11-25 | Dibingkai ulang sebagai PTD Mobile untuk tugas akhir; versi lomba dipindah ke PTD PWA. Berkas diganti nama menjadi PTD-Mobile.md |
| 2026-12-06 | Draf 2: F10 naik ke Tahap 1; F16 dan F17 ditambahkan; fungsi `read-document` dan `breakdown-activity`; tabel `dokumen` dan `checkin`; penyusun jadwal dan poin pada mesin aturan; notasi kapasitas `W` diperbaiki menjadi `K` |
| 2026-12-29 | Bagian 4 diperbarui sesuai kode: struktur multi-modul (4.1), pola MVVM satu arah (4.2), kaidah penulisan kode (4.3), cara menambah fitur dan melacak galat (4.4); bagian 3, 11, dan 13 disesuaikan |
