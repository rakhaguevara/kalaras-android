# Kalaras: konteks terbaru (diperbarui 2 Januari 2027)

Ringkasan satu halaman supaya chat lain di project Arka langsung tahu keadaan terakhir. Rincian lengkap ada di dokumen yang ditautkan di bawah.

## Proyek
- Nama produk: **Kalaras** (nama kerja awal: Penjadwal Cerdas Mahasiswa). Tim **Salam 3 Jari**, Universitas Islam Indonesia, Hackvidia Arkavidia 11.0, subtema AI for Daily Living.
- Dua produk dari satu ide:
  - **PWA**: untuk Hacking Day final (29 sampai 31 Januari 2027, 24 jam, area ITB, hanya bila tim masuk 10 besar).
  - **Aplikasi Android native**: untuk tugas akhir pengguna, tidak diikutkan lomba.
- Status berkas Hackvidia per 6 Desember 2026: proposal, Lean Canvas, dan video **belum dikumpulkan** (jendela pengumpulan 1 sampai 6 Desember).

## Keputusan eksplisit pengguna (6 Desember 2026)
- Kegiatan yang dicatat harus bisa dipecah. Bentuknya: **pecah jadi langkah, lalu taruh di kalender**.
- Energi ditampilkan sebagai **poin** dulu (makin merah makin overwhelmed), karakter pet menyusul nanti. Sumber poin: **jadwal + check-in perasaan harian**.
- Tambah fitur **baca guidebook dan poster/flyer** menjadi daftar tanggal penting.
- Fitur pemecahan/penjadwalan dan pembacaan poster boleh langsung dikerjakan (keduanya Must); poin lebih ringan.

## Android per 2 Januari 2027
- Berjalan dengan data demo dan respons AI tersimpan. Login (email, Google, nomor HP) sudah dipasang; penyimpanan data akun, Supabase, dan panggilan AI nyata belum.
- Sudah ada: Beranda berlanskap, Beban (minggu, semester, review), Tugas dan baca poster contoh, Grup dan ajakan, widget, pengingat deadline lokal, tema terang dan gelap.
- Keputusan pemilik (2 Januari 2027, menggantikan aset 3D di hari yang sama): seluruh tampilan Android mengikuti gaya maskot Laras. Aturannya di DESIGN-ANDROID.
- Keadaan tiap fitur F1 sampai F17 ada di PRD, bagian "Keadaan versi Android".

## Fitur yang berubah
| ID | Fitur | Prioritas | Tahap |
|---|---|---|---|
| F10 | Pemecahan kegiatan dan penyusunan jadwal (AI memecah, mesin aturan menempatkan) | Must | 1 |
| F16 | Baca poster (gambar) dan guidebook (PDF) menjadi tanggal penting berlabel keyakinan dan sumber; pengguna meninjau sebelum masuk kalender | Must | 1 (PDF panjang boleh dipotong) |
| F17 | Poin overwhelmed, check-in harian, nasihat berbasis templat | Should | 1 (poin, check-in, nasihat); pet di Tahap 3 |

Sembilan fitur Must kini: F1, F2, F4 sampai F8, F10, F16.

## Logika inti
- Mesin aturan menghitung dan menempatkan; LLM hanya membaca dan memecah. Nasihat F17 dari templat, bukan LLM, tanpa klaim medis.
- Skor harian S_d = min(100, 70R + 10J + 10M + 10Q), R = jam/K, K = kapasitas (baku 8 jam). Ambang 50 dan 75 (ringan, padat, overload). Jeda baku 30 menit.
- Poin P_d = min(100, S_d + c_d); c = 0 (lega atau tidak check-in), +8 (lumayan penuh), +15 (kewalahan). S_d tidak diubah.
- Penjadwalan: tempatkan mundur dari tenggat, sisakan buffer 1 hari, pilih hari dengan S_d terendah dulu, blok 45 menit sampai 3 jam, tolak penempatan yang membuat hari mana pun ≥75 atau melebihi kapasitas. Bila tidak muat: tampilkan kekurangan jam dan saran, bukan penempatan paksa. Hasil berstatus draf sampai dikonfirmasi pengguna.
- Tiga hari berturut-turut "kewalahan" memicu saran mengurangi beban dan menyebut dukungan orang terdekat atau konseling kampus.

## Asumsi dan usulan (belum diputuskan pengguna)
- Angka +8, +15, 45 menit, 3 jam, buffer 1 hari adalah asumsi awal yang perlu dikalibrasi.
- Urutan pemotongan bila 24 jam tidak cukup (usulan): F17, tombol koreksi F7, F16 untuk PDF panjang (poster gambar tetap), lalu F3 dan F9. PWA juga memotong login Firebase, riwayat simulasi, pengelolaan profil kapasitas, impor organisasi/KRS, dan heatmap mingguan.
- Notasi kapasitas dirapikan dari W menjadi K di kedua PTD (dilakukan tanpa menunggu persetujuan eksplisit; pengguna boleh membatalkan).
- Tumpukan teknologi PWA (Angular, Tailwind, FullCalendar, Supabase, Firebase Auth) dan Android (Kotlin/Compose) masih asumsi.

## Pertanyaan terbuka
- Penyedia LLM (OpenAI atau Claude) dan model multimodal untuk membaca poster/PDF, termasuk batas ukuran berkas; keputusan sampai Technical Meeting 18 Januari 2027.
- Tanyakan ke panitia: proyek tugas akhir paralel dan materi apa yang boleh dibawa ke Hacking Day (produk harus dikembangkan hanya selama sesi).
- Frekuensi check-in yang paling nyaman bagi pengguna.
- Hasil Stitch belum dibaca.

## Next actions (pemilik: pengguna)
1. Masukkan F10, F16, F17 ke proposal, Lean Canvas, dan skrip video sebelum dikumpulkan hari ini (6 Desember).
2. Kalibrasi angka asumsi lewat uji coba dengan penguji.
3. Hapus `claude/DESIGN.md` (sudah digantikan DESIGN-PWA dan DESIGN-Web) bila tidak diperlukan.
4. Perbarui DESIGN-PWA dan DESIGN-Web untuk layar F16 (tinjauan tanggal penting), F10 (draf jadwal), dan F17 (poin, check-in); keduanya belum memuat tiga fitur ini.

## Tanggal Hackvidia
1 sampai 6 Desember 2026 pengumpulan karya (Lean Canvas, proposal, video maks. 5 menit); 14 Desember sampai 8 Januari penilaian; 16 Januari seminar dan pengumuman finalis; 18 Januari Technical Meeting; 29 sampai 31 Januari Final; 31 Januari Awarding Night. Rubrik: fungsionalitas 25, AI 20, tema/dampak 15, bisnis 15, konsistensi 10, pitching 15.

## Dokumen terkait
- PRD final (Docs): https://claude.ai/artifact/1jzVyknVSU7ta1rV2PmpyM
- `claude/PTD-PWA.md`: teknologi, arsitektur, kontrak AI, rencana 24 jam untuk PWA (Draf 2).
- `claude/PTD-Mobile.md`: teknologi dan arsitektur untuk Android (Draf 2).
- `claude/DESIGN-PWA.md`, `claude/DESIGN-Web.md`: desain antarmuka.
- `docs/DESIGN-ANDROID.md`: desain versi Android.
- `Guidebook Hackvidia Arkavidia 11.0 1.pdf`: aturan dan jadwal lomba.
