---
version: alpha
name: "Penjadwal Cerdas Mahasiswa (PWA)"
description: "Sistem desain PWA kalender mahasiswa untuk ponsel: aplikasi terpasang di layar utama, satu tangan, lembut dan berwarna pastel, status bentrok yang jelas."
colors:
  primary: "#2457D6"
  on-primary: "#FFFFFF"
  primary-container: "#DEE8FD"
  on-primary-container: "#0F2A6B"
  ink: "#14181D"
  on-ink: "#FFFFFF"
  sky: "#CFE8FF"
  on-sky: "#0B2E52"
  mint: "#C6F2C2"
  on-mint: "#12400F"
  ai: "#6740D0"
  on-ai: "#FFFFFF"
  ai-container: "#EFE9FD"
  on-ai-container: "#35208A"
  background: "#F6F7F9"
  surface: "#FFFFFF"
  surface-alt: "#EDF0F4"
  on-surface: "#14181D"
  on-surface-muted: "#586271"
  on-tint-muted: "#3E4756"
  outline: "#E2E6EC"
  outline-strong: "#7C8696"
  safe: "#1E7A4F"
  safe-container: "#E3F3EA"
  on-safe-container: "#124D31"
  caution: "#8A5300"
  caution-container: "#FFF0D1"
  on-caution-container: "#5C3700"
  alert: "#B3261E"
  alert-container: "#FBE4E1"
  on-alert-container: "#7A1812"
  now-line: "#C2410C"
  on-now-line: "#FFFFFF"
  tint-lavender-from: "#EDE7FF"
  tint-lavender-to: "#E2DAFB"
  tint-sky-from: "#E3F0FF"
  tint-sky-to: "#D7E8FB"
  tint-peach-from: "#FFE9DC"
  tint-peach-to: "#FBDCCB"
  tint-mint-from: "#DDF7EF"
  tint-mint-to: "#CFF1E6"
  tint-amber-from: "#FFF0D0"
  tint-amber-to: "#FCE5B5"
  cat-kuliah: "#2F6DB5"
  cat-kuliah-bg: "#E3EDF9"
  cat-organisasi: "#C2570C"
  cat-organisasi-bg: "#FBE9DC"
  cat-kerja: "#0F766E"
  cat-kerja-bg: "#DDF1EE"
  cat-pribadi: "#6B7A2A"
  cat-pribadi-bg: "#EEF1DC"
  cat-tugas: "#B83280"
  cat-tugas-bg: "#F8E3EE"
typography:
  display:
    fontFamily: Plus Jakarta Sans
    fontSize: 40px
    fontWeight: 800
    lineHeight: 1.1
    letterSpacing: -0.02em
  h1:
    fontFamily: Plus Jakarta Sans
    fontSize: 28px
    fontWeight: 800
    lineHeight: 1.2
    letterSpacing: -0.015em
  h2:
    fontFamily: Plus Jakarta Sans
    fontSize: 22px
    fontWeight: 700
    lineHeight: 1.3
    letterSpacing: -0.01em
  h3:
    fontFamily: Plus Jakarta Sans
    fontSize: 18px
    fontWeight: 700
    lineHeight: 1.4
  body-lg:
    fontFamily: Inter
    fontSize: 16px
    fontWeight: 400
    lineHeight: 1.5
  body-md:
    fontFamily: Inter
    fontSize: 14px
    fontWeight: 400
    lineHeight: 1.45
  body-sm:
    fontFamily: Inter
    fontSize: 12px
    fontWeight: 400
    lineHeight: 1.4
  label-lg:
    fontFamily: Inter
    fontSize: 14px
    fontWeight: 600
    lineHeight: 1.3
    letterSpacing: 0.01em
  label-sm:
    fontFamily: Inter
    fontSize: 12px
    fontWeight: 600
    lineHeight: 1.3
    letterSpacing: 0.02em
  number-lg:
    fontFamily: Plus Jakarta Sans
    fontSize: 32px
    fontWeight: 800
    lineHeight: 1.1
    fontFeature: "'tnum' 1"
rounded:
  sm: 8px
  md: 12px
  lg: 20px
  xl: 28px
  full: 9999px
spacing:
  xs: 4px
  sm: 8px
  md: 12px
  lg: 16px
  xl: 24px
  2xl: 32px
  3xl: 48px
motion:
  fast:
    duration: 120ms
    delay: 0ms
    timingFunction: ease-out
  base:
    duration: 200ms
    delay: 0ms
    timingFunction: ease-out
  slow:
    duration: 320ms
    delay: 0ms
    timingFunction: cubic-bezier(0.2, 0, 0, 1)
components:
  button-primary:
    backgroundColor: "{colors.primary}"
    textColor: "{colors.on-primary}"
    typography: "{typography.label-lg}"
    rounded: "{rounded.full}"
    height: 48px
    padding: 20px
  button-soft-sky:
    backgroundColor: "{colors.sky}"
    textColor: "{colors.on-sky}"
    typography: "{typography.label-lg}"
    rounded: "{rounded.full}"
    height: 48px
    padding: 20px
  button-soft-mint:
    backgroundColor: "{colors.mint}"
    textColor: "{colors.on-mint}"
    typography: "{typography.label-lg}"
    rounded: "{rounded.full}"
    height: 48px
    padding: 20px
  button-secondary:
    backgroundColor: "{colors.surface}"
    textColor: "{colors.on-surface}"
    typography: "{typography.label-lg}"
    rounded: "{rounded.full}"
    height: 44px
    padding: 16px
  fab:
    backgroundColor: "{colors.ink}"
    textColor: "{colors.on-ink}"
    typography: "{typography.label-lg}"
    rounded: "{rounded.full}"
    size: 56px
  segmented-control:
    backgroundColor: "{colors.surface-alt}"
    textColor: "{colors.on-surface-muted}"
    typography: "{typography.label-lg}"
    rounded: "{rounded.full}"
    height: 40px
    padding: 4px
  segmented-item-active:
    backgroundColor: "{colors.surface}"
    textColor: "{colors.on-surface}"
    typography: "{typography.label-lg}"
    rounded: "{rounded.full}"
    height: 32px
    padding: 12px
  day-today:
    backgroundColor: "{colors.primary}"
    textColor: "{colors.on-primary}"
    typography: "{typography.label-lg}"
    rounded: "{rounded.md}"
  day-circle-selected:
    backgroundColor: "{colors.primary}"
    textColor: "{colors.on-primary}"
    typography: "{typography.label-lg}"
    rounded: "{rounded.full}"
    size: 40px
  card:
    backgroundColor: "{colors.surface}"
    textColor: "{colors.on-surface}"
    typography: "{typography.body-md}"
    rounded: "{rounded.lg}"
    padding: 16px
  summary-card-lavender:
    backgroundColor: "{colors.tint-lavender-to}"
    textColor: "{colors.on-surface}"
    typography: "{typography.number-lg}"
    rounded: "{rounded.lg}"
    padding: 16px
  summary-card-sky:
    backgroundColor: "{colors.tint-sky-to}"
    textColor: "{colors.on-surface}"
    typography: "{typography.number-lg}"
    rounded: "{rounded.lg}"
    padding: 16px
  summary-card-peach:
    backgroundColor: "{colors.tint-peach-to}"
    textColor: "{colors.on-surface}"
    typography: "{typography.number-lg}"
    rounded: "{rounded.lg}"
    padding: 16px
  summary-card-mint:
    backgroundColor: "{colors.tint-mint-to}"
    textColor: "{colors.on-surface}"
    typography: "{typography.number-lg}"
    rounded: "{rounded.lg}"
    padding: 16px
  summary-card-amber:
    backgroundColor: "{colors.tint-amber-to}"
    textColor: "{colors.on-surface}"
    typography: "{typography.number-lg}"
    rounded: "{rounded.lg}"
    padding: 16px
  status-footer-aman:
    backgroundColor: "{colors.safe-container}"
    textColor: "{colors.on-safe-container}"
    typography: "{typography.label-lg}"
    rounded: "{rounded.md}"
    padding: 12px
  status-footer-padat:
    backgroundColor: "{colors.caution-container}"
    textColor: "{colors.on-caution-container}"
    typography: "{typography.label-lg}"
    rounded: "{rounded.md}"
    padding: 12px
  status-footer-bentrok:
    backgroundColor: "{colors.alert-container}"
    textColor: "{colors.on-alert-container}"
    typography: "{typography.label-lg}"
    rounded: "{rounded.md}"
    padding: 12px
  input-text:
    backgroundColor: "{colors.surface}"
    textColor: "{colors.on-surface}"
    typography: "{typography.body-lg}"
    rounded: "{rounded.md}"
    height: 48px
    padding: 12px
  chip-slot:
    backgroundColor: "{colors.surface}"
    textColor: "{colors.on-surface}"
    typography: "{typography.label-lg}"
    rounded: "{rounded.full}"
    height: 40px
    padding: 16px
  bottom-nav:
    backgroundColor: "{colors.surface}"
    textColor: "{colors.on-surface-muted}"
    typography: "{typography.label-sm}"
    height: 64px
  nav-item-active:
    backgroundColor: "{colors.primary-container}"
    textColor: "{colors.on-primary-container}"
    typography: "{typography.label-lg}"
    rounded: "{rounded.full}"
    padding: 12px
  event-kuliah:
    backgroundColor: "{colors.cat-kuliah-bg}"
    textColor: "{colors.on-surface}"
    typography: "{typography.label-lg}"
    rounded: "{rounded.md}"
    padding: 8px
  event-organisasi:
    backgroundColor: "{colors.cat-organisasi-bg}"
    textColor: "{colors.on-surface}"
    typography: "{typography.label-lg}"
    rounded: "{rounded.md}"
    padding: 8px
  event-kerja:
    backgroundColor: "{colors.cat-kerja-bg}"
    textColor: "{colors.on-surface}"
    typography: "{typography.label-lg}"
    rounded: "{rounded.md}"
    padding: 8px
  event-pribadi:
    backgroundColor: "{colors.cat-pribadi-bg}"
    textColor: "{colors.on-surface}"
    typography: "{typography.label-lg}"
    rounded: "{rounded.md}"
    padding: 8px
  event-tugas:
    backgroundColor: "{colors.cat-tugas-bg}"
    textColor: "{colors.on-surface}"
    typography: "{typography.label-lg}"
    rounded: "{rounded.md}"
    padding: 8px
  event-draf:
    backgroundColor: "{colors.surface}"
    textColor: "{colors.on-surface}"
    typography: "{typography.label-lg}"
    rounded: "{rounded.md}"
    padding: 8px
  now-label:
    backgroundColor: "{colors.now-line}"
    textColor: "{colors.on-now-line}"
    typography: "{typography.label-sm}"
    rounded: "{rounded.full}"
    padding: 8px
  decision-aman:
    backgroundColor: "{colors.safe-container}"
    textColor: "{colors.on-safe-container}"
    typography: "{typography.h2}"
    rounded: "{rounded.lg}"
    padding: 16px
  decision-bersyarat:
    backgroundColor: "{colors.caution-container}"
    textColor: "{colors.on-caution-container}"
    typography: "{typography.h2}"
    rounded: "{rounded.lg}"
    padding: 16px
  decision-pertimbangkan:
    backgroundColor: "{colors.alert-container}"
    textColor: "{colors.on-alert-container}"
    typography: "{typography.h2}"
    rounded: "{rounded.lg}"
    padding: 16px
  load-ringan:
    backgroundColor: "{colors.safe-container}"
    textColor: "{colors.on-safe-container}"
    typography: "{typography.label-sm}"
    rounded: "{rounded.full}"
    padding: 8px
  load-padat:
    backgroundColor: "{colors.caution-container}"
    textColor: "{colors.on-caution-container}"
    typography: "{typography.label-sm}"
    rounded: "{rounded.full}"
    padding: 8px
  load-overload:
    backgroundColor: "{colors.alert-container}"
    textColor: "{colors.on-alert-container}"
    typography: "{typography.label-sm}"
    rounded: "{rounded.full}"
    padding: 8px
  ai-note:
    backgroundColor: "{colors.ai-container}"
    textColor: "{colors.on-ai-container}"
    typography: "{typography.body-md}"
    rounded: "{rounded.md}"
    padding: 12px
  ai-badge:
    backgroundColor: "{colors.ai}"
    textColor: "{colors.on-ai}"
    typography: "{typography.label-sm}"
    rounded: "{rounded.full}"
    padding: 8px
  sheet-bottom:
    backgroundColor: "{colors.surface}"
    textColor: "{colors.on-surface}"
    typography: "{typography.body-md}"
    rounded: "{rounded.xl}"
    padding: 16px
  banner-install:
    backgroundColor: "{colors.primary-container}"
    textColor: "{colors.on-primary-container}"
    typography: "{typography.body-md}"
    rounded: "{rounded.lg}"
    padding: 12px
  banner-offline:
    backgroundColor: "{colors.caution-container}"
    textColor: "{colors.on-caution-container}"
    typography: "{typography.body-md}"
    rounded: "{rounded.lg}"
    padding: 12px
---

# Penjadwal Cerdas Mahasiswa: DESIGN-PWA.md (tampilan ponsel)

> **Catatan untuk pembaca AI dan alat desain.**
> 1. Dokumen ini mengatur **tampilan PWA di ponsel** (lebar 360 sampai 1023px): aplikasi yang dipasang di layar utama dan dipakai dengan satu tangan. Tampilan laptop dan desktop ada di **DESIGN-Web.md**. Keduanya memakai **token yang sama** (warna, tipografi, bentuk, spasi, gerak); bila satu token berubah, ubah di kedua berkas.
> 2. Format mengikuti DESIGN.md dari Google Stitch (token YAML sebagai nilai normatif, prosa sebagai konteks). Saat memakai Stitch, pilih jenis perangkat ponsel.
> 3. Pola visual diambil dari lima gambar referensi pemilik proyek (dasbor cuti Franfer, Coolander, kalender dengan status bentrok, Coretan, aplikasi catatan mobile). **Hasil proyek Stitch pemilik proyek belum dibaca**; setelah dibaca, dokumen ini direvisi.
> 4. Pilihan visual adalah **usulan** sampai disetujui pemilik proyek.
> 5. Alur layar dan perilaku bersumber dari PRD dan wireframe tahap awal (aspek Konsistensi Karya). Teknologi ada di PTD PWA.
> 6. Semua aset wajib berlisensi open source atau public domain. **Referensi hanya acuan gaya; jangan menyalin ilustrasi, logo, atau foto dari referensi.**

## Overview

Versi PWA adalah pengalaman utama mahasiswa: dibuka cepat dari layar utama, dipakai satu tangan, tetap bisa dilihat saat luring. Perasaan yang dituju: **lembut, jelas, dan berpihak pada pengguna**; seperti teman yang teliti, bukan alarm.

Pola referensi yang dipakai di ponsel:

| Referensi | Pola | Dipakai untuk |
|---|---|---|
| Aplikasi catatan mobile | Tombol pil biru muda dan mint; tombol aksi mengambang bulat berwarna tinta; kalender dengan rentang berpita dan lingkaran terpilih; chip jam dengan "isi manual" | Tombol, aksi tambah, pemilih tanggal, slot alternatif |
| Kalender dengan status bentrok | Kartu kegiatan dengan kaki status (ikon, kata, tautan aksi); tab dengan jumlah; kepala hari ini berwarna penuh; garis waktu-sekarang | Peringatan bentrok, filter, tampilan hari |
| Dasbor cuti (Franfer) | Kartu ringkasan pastel berlencana ikon bulat; kontrol segmen Hari, Minggu, Bulan | Ringkasan minggu, pemilih tampilan |
| Coolander | Angka besar dengan unit kecil; tanggal berbentuk lingkaran; lencana "Baru" pada fitur AI | Skor, durasi, pintu masuk AI |

Prinsip rancangan:

1. **Keputusan lebih dulu, alasan menyusul.**
2. **Angka punya label.** Skor selalu bersama kata (Ringan, Padat, Overload) dan unit kecil.
3. **AI dan hitungan dibedakan secara visual** (blok dan lencana ungu berlabel).
4. **Jangkauan ibu jari.** Aksi utama berada di separuh bawah layar.
5. **Tidak menimbulkan rasa bersalah.** Beban tinggi disampaikan sebagai informasi dan pilihan.

## Colors


Latar putih kebiruan yang bersih, satu warna merek biru cerah, satu warna AI ungu, pastel untuk ringkasan, tiga warna status, dan lima warna kategori kegiatan. Rasio kontras setiap pasangan teks sudah dihitung dan memenuhi WCAG AA (minimal 4,5:1 untuk teks, 3:1 untuk garis dan elemen non-teks).

| Peran | Token | Hex | Pemakaian |
|---|---|---|---|
| Merek | `primary` | #2457D6 | Tombol utama, hari terpilih, tautan, fokus |
| Merek (wadah) | `primary-container` | #DEE8FD | Item navigasi aktif, chip terpilih |
| Tinta | `ink` | #14181D | Tombol aksi mengambang, teks utama |
| Biru muda | `sky` | #CFE8FF | Tombol lembut (aksi kedua yang ramah) |
| Mint | `mint` | #C6F2C2 | Tombol lembut (aksi positif, misalnya Simpan) |
| AI | `ai` | #6740D0 | Ikon, label, dan lencana konten AI |
| AI (wadah) | `ai-container` | #EFE9FD | Blok "Penjelasan AI" dan "Draf dari AI" |
| Latar halaman | `background` | #F6F7F9 | Latar aplikasi |
| Permukaan | `surface` | #FFFFFF | Kartu, sheet, input |
| Permukaan alternatif | `surface-alt` | #EDF0F4 | Latar kontrol segmen, jalur kosong, skeleton |
| Teks | `on-surface` | #14181D | Teks utama |
| Teks redup | `on-surface-muted` | #586271 | Teks sekunder pada permukaan putih |
| Teks redup pada pastel | `on-tint-muted` | #3E4756 | Teks sekunder di atas kartu ringkasan berwarna |
| Garis halus | `outline` | #E2E6EC | Pemisah dan tepi kartu |
| Garis kontrol | `outline-strong` | #7C8696 | Tepi input dan kontrol (lulus 3:1 di putih dan di latar) |
| Waktu sekarang | `now-line` | #C2410C | Garis dan label waktu saat ini |

Warna status (selalu dipasangkan dengan teks dan ikon):

| Status | Wadah | Teks pada wadah | Penanda |
|---|---|---|---|
| Aman atau Ringan | `safe-container` | `on-safe-container` | ikon centang, warna `safe` |
| Bisa dengan syarat atau Padat | `caution-container` | `on-caution-container` | ikon segitiga, warna `caution` |
| Pertimbangkan ulang, Bentrok, atau Overload | `alert-container` | `on-alert-container` | ikon seru dalam lingkaran, warna `alert` |

**Pastel ringkasan.** Lima pasang `tint-*-from` dan `tint-*-to` dipakai hanya pada kartu ringkasan, sebagai gradasi dua titik sangat lembut dari kiri atas ke kanan bawah. Pemetaan makna agar konsisten:

| Kartu | Tint | Contoh isi |
|---|---|---|
| Skor minggu ini | lavender | "64" dengan unit "dari 100" |
| Jam kosong | mint | "12 jam" tersisa |
| Hari padat | amber | "2 hari" melewati ambang 50 |
| Bentrok | peach | "1 bentrok" yang perlu dibereskan |
| Tugas dekat | sky | "3 deadline" dalam 7 hari |

Warna kategori kegiatan (garis kiri 4px berwarna kategori, isi pucat, teks tetap `on-surface`): kuliah biru, organisasi jingga, kerja teal, pribadi zaitun, tugas dan deadline magenta. Kategori juga ditulis sebagai teks pada rincian.

Aturan warna:

- Warna status tidak boleh menjadi satu-satunya pembeda: tambahkan ikon dan kata, dan pada heatmap pola arsir untuk Overload.
- Ungu hanya untuk AI.
- Gradasi hanya pada kartu ringkasan dan hanya dua titik yang sangat dekat; semua permukaan lain datar.
- Mode gelap bukan bagian demo; bila ditambahkan, definisikan token terpisah dan hitung ulang kontrasnya.

## Typography


Dua keluarga font berlisensi OFL, dilayani dari berkas lokal agar bekerja saat luring:

- **Plus Jakarta Sans** untuk judul dan angka besar. Referensi memakai judul yang sangat tebal dan rapat; gunakan bobot 800 pada `display`, `h1`, dan `number-lg`.
- **Inter** untuk isi, label, dan keterangan.

Skala (10 tingkat): `display` 40 untuk judul sambutan, `number-lg` 32 untuk skor dan angka ringkasan, `h1` 28 judul layar, `h2` 22 judul kartu keputusan, `h3` 18 judul bagian, `body-lg` 16 isi dan input, `body-md` 14 isi pada kartu, `body-sm` 12 keterangan, `label-lg` 14 tombol dan blok kegiatan, `label-sm` 12 chip dan label.

**Pola angka dan unit.** Angka besar berdampingan dengan unit kecil pada garis dasar yang sama: angka memakai `number-lg`, unit memakai `body-md` berwarna `on-tint-muted` atau `on-surface-muted`, misalnya "64 dari 100", "12 jam tersisa", "2 hari padat". Ini pola utama kartu ringkasan dan kartu keputusan.

Aturan:

- Input teks minimal 16px agar peramban iOS tidak memperbesar halaman saat fokus.
- Jam dan skor memakai angka tabular agar sejajar.
- Teks isi tidak lebih kecil dari 12px; inti keputusan tidak lebih kecil dari 14px.
- Judul memakai huruf kapital kalimat.
- Tidak ada garis hias di bawah judul. Garis bawah hanya untuk tab yang aktif.

## Layout

Satu kolom. Lebar dasar 360px; 600 sampai 1023px (tablet tegak) tetap satu kolom dengan margin 24px dan kartu ringkasan dua kolom. Di atas 1024px, pengguna dialihkan ke tata letak DESIGN-Web.md. Spasi berkelipatan 4px; margin halaman 16px; jarak antarkartu 12px.

**Area aman.** Hormati inset area aman (takik, bilah gestur) di atas dan bawah. Warna bilah status mengikuti `background`. Ikon aplikasi berbentuk maskable dengan latar `primary` dan lambang kalender-centang buatan sendiri; layar pembuka berlatar `background` dengan lambang di tengah.

**Navigasi.** Bilah bawah 64px dengan empat tujuan (Kalender, Beban, Tugas atau Riwayat, Profil) berlabel, item aktif berpil `primary-container`. **Tombol aksi mengambang** bulat 56px berwarna tinta di kanan bawah, tepat di atas bilah, untuk menambah atau mengecek kegiatan. Tidak ada menu hamburger.

**Layar utama** (alur mengikuti wireframe tahap awal bila berbeda):

1. **Kalender.** Dari atas: sapaan sesuai waktu dan ringkasan satu kalimat; deret kartu ringkasan yang menggulir mendatar; kontrol segmen Hari, Minggu, Bulan; tab filter berjumlah (Semua, Bentrok (1), Padat (2), Draf (1)); lalu isi kalender. Tampilan **Hari**: jalur tujuh tanggal berbentuk lingkaran di atas (chip beban kecil di bawah tiap tanggal) lalu garis waktu hari itu. Tampilan **Minggu** di ponsel: jalur tujuh hari dan **daftar agenda** per hari; grid jam penuh hanya untuk Hari. **Bulan**: sel tanggal sederhana dengan titik penanda kegiatan.
2. **Rincian kegiatan.** Sheet bawah: judul, tanggal dan jam dengan ikon, catatan, kaki status bila bentrok, dua tombol (Simpan atau Ubah, dan Batal).
3. **Tambah lewat kalimat.** Pintu masuk berlencana ungu "Baru". Kolom input besar dengan contoh kalimat sebagai chip. Hasil AI muncul sebagai kartu draf "Draf dari AI" dengan tombol Periksa lalu Simpan.
4. **Cek kegiatan baru.** Pemilih tanggal lingkaran (rentang berpita abu), chip jam pil dengan "Atur sendiri", tombol Hitung dampaknya di bagian bawah layar.
5. **Kartu keputusan.** Sheet bawah setinggi 90% (layar penuh bila konten panjang): status keputusan, perbandingan skor sebelum dan sesudah, daftar alasan, blok Penjelasan AI, slot alternatif sebagai chip, tombol aksi tertempel di bawah.
6. **Beban minggu.** Jalur tujuh sel harian berisi skor dan pita label, skor mingguan di atas, daftar hari yang perlu perhatian di bawah.
7. **Profil kapasitas.** Pengatur jam aktif, jeda minimum, tidur minimum dengan nilai baku terlihat.
8. **Mode demo.** Pemilih persona di atas dan label "Mode demo" yang selalu terlihat.

**Perilaku PWA.**

- **Pasang:** banner pasang (`banner-install`) muncul setelah pengguna menyelesaikan satu alur, bukan saat pertama membuka; dapat ditutup dan tidak kembali dalam sesi yang sama. Di iOS, petunjuk tiga langkah "Tambah ke Layar Utama" dengan ilustrasi buatan sendiri.
- **Luring:** banner luring (`banner-offline`) di bawah kepala halaman; mode demo penuh tetap bekerja; fitur AI dinonaktifkan dengan alasan yang jelas.
- **Pembaruan:** toast "Versi baru tersedia" dengan tombol Muat ulang; tidak memuat ulang otomatis saat pengguna sedang mengisi.
- **Papan ketik:** kolom input dan tombol utama tetap terlihat di atas papan ketik; input minimal 16px.
- **Gestur:** geser kiri atau kanan untuk berpindah hari, selalu disertai tombol panah; tidak ada fungsi yang hanya bisa lewat gestur.

Aturan tata letak:

- Satu aksi utama per layar; area sentuh 44x44px, jarak antarkontrol 8px.
- Kelompokkan dengan jarak dan permukaan, bukan garis pemisah lurus.
- Waktu 24 jam dengan titik ("19.00"), hari Sen sampai Min, pekan dimulai Senin, zona WIB pada pengaturan.
- Tidak ada konten yang meluber mendatar kecuali deret kartu ringkasan dan jalur tanggal yang memang menggulir.

## Elevation & Depth

Kedalaman utamanya dari permukaan putih di atas latar abu kebiruan dan tepi halus; bayangan hanya untuk elemen yang melayang.

- Tingkat 0: latar `background`, datar.
- Tingkat 1: kartu `surface`, tepi 1px `outline`.
- Tingkat 2: tombol aksi mengambang, bilah bawah, sheet bawah, dan banner dengan bayangan lembut yang menyebar dan sedikit biru-abu; lapisan penutup semi-transparan di belakang sheet.
- Sheet bawah memakai pegangan (grabber) 36x4px di tengah atas.
- Tidak ada efek kaca atau blur latar.

## Shapes


Bentuk bulat dan ramah, diambil dari referensi: `sm` 8px untuk chip kecil, `md` 12px untuk input, blok kegiatan, dan kaki status, `lg` 20px untuk kartu dan kartu keputusan, `xl` 28px untuk sheet bawah, `full` untuk tombol, chip, kontrol segmen, lingkaran tanggal, dan tombol aksi mengambang.

Tombol utama dan tombol lembut berbentuk **pil** (tinggi 48px). Tombol aksi mengambang berbentuk lingkaran 56px berwarna `ink`. Lingkaran tanggal berukuran 40px.

Penanda bentuk (agar tidak bergantung pada warna): centang (aman), segitiga (padat atau bersyarat), seru dalam lingkaran (bentrok, overload, atau pertimbangkan ulang). Kegiatan draf memakai tepi putus-putus. Sel Overload pada heatmap memakai pola arsir diagonal tipis.

**Lencana ikon bulat.** Kartu ringkasan memakai lencana bulat 40px berisi ikon putih di atas warna jenuh yang sepadan dengan tint kartunya (lavender dengan `ai`, sky dengan `primary`, peach dengan `now-line`, mint dengan `safe`, amber dengan `caution`). Pastikan ikon putih tetap kontras 3:1 terhadap lencana.

Ikon: satu keluarga garis tipis berlisensi terbuka (misalnya Lucide), ketebalan garis konsisten. Ikon dipakai pada navigasi, status, tab, dan lencana ringkasan; jangan menaruhnya di setiap baris teks. Tidak memakai emoji sebagai ikon.

Ilustrasi (onboarding dan keadaan kosong): gambar garis sederhana dengan satu aksen biru atau mint, **dibuat sendiri** sebagai SVG; bukan salinan dari referensi.

## Motion & Micro-interaction


Gerak singkat dan fungsional: `fast` 120ms untuk tekan dan fokus, `base` 200ms untuk perubahan keadaan, `slow` 320ms untuk sheet bawah.

Momen yang boleh bergerak:

- Skor berubah dari nilai sebelum ke sesudah: angka bergulir singkat.
- Kartu keputusan muncul dengan geser halus dari bawah.
- Blok kegiatan draf bergeser saat pengguna memilih slot alternatif.
- Item aktif pada kontrol segmen dan navigasi bergeser halus ke posisi baru.
- Kerangka (skeleton) saat memuat, bukan putaran tanpa konteks.

Hormati pengaturan "kurangi gerak" pada sistem. Saat AI bekerja, tampilkan "AI sedang menyusun" yang jelas; bila gagal, jatuh ke teks cadangan tanpa layar kosong.

## Voice & Content Strategy


Bahasa Indonesia yang natural dan hangat, memakai "kamu". Kalimat pendek, kata kerja aktif, tanpa jargon. Aplikasi memberi **saran**, bukan perintah, dan tidak menghakimi. Sapaan mengikuti waktu: "Selamat pagi", "Selamat siang", "Selamat sore", "Selamat malam".

| Situasi | Pola kalimat |
|---|---|
| Aman | "Kegiatan ini muat di jadwalmu." |
| Bisa dengan syarat | "Bisa, dengan satu penyesuaian: jeda hari Kamis hanya 10 menit." |
| Pertimbangkan ulang | "Jadwalmu sudah penuh di hari ini. Mau lihat opsi lain?" |
| Kaki status bentrok | "1 bentrok. Lihat detail" |
| Draf dari AI | "Draf dari AI. Periksa dulu sebelum disimpan." |
| AI gagal | "Penjelasan otomatis belum tersedia. Ini hasil hitungannya." |
| Luring | "Kamu sedang luring. Kalender tetap bisa dilihat." |
| Data kosong | "Belum ada kegiatan minggu ini. Tambah dari kalimat biasa, misalnya: rapat divisi Rabu jam 7 malam." |

Aturan konten:

- Selalu sertakan alasan berupa angka dari mesin aturan; AI tidak boleh menambah angka baru.
- Hindari kata menakutkan ("bahaya", "gagal", "parah"). Pakai "padat", "perlu perhatian", "pertimbangkan ulang".
- Tidak ada klaim medis atau psikologis tentang pengguna.
- Teks tombol berupa kata kerja yang jelas ("Hitung dampaknya", "Simpan draf", "Jadwalkan", "Atur sendiri").
- Persetujuan sebelum teks dikirim ke layanan AI ditulis singkat dan terbuka tentang data apa yang dikirim.

## Components

Semua komponen memakai token di atas.

**Tombol.** Utama (`button-primary`): pil biru, teks putih, 48px, satu per layar; pada layar dengan tombol di dasar, tombol utama selebar layar dengan margin 16px. Lembut (`button-soft-sky`, `button-soft-mint`): mint untuk aksi positif seperti Simpan, biru muda untuk aksi ramah. Sekunder (`button-secondary`): pil putih bertepi `outline-strong`. **Tombol aksi mengambang** (`fab`): lingkaran tinta 56px dengan ikon plus putih. Fokus: cincin 2px `primary` jarak 2px; nonaktif tetap terbaca dengan alasan.

**Kontrol segmen** (`segmented-control`, `segmented-item-active`): lintasan `surface-alt` berbentuk pil, item aktif pil putih; Hari, Minggu, Bulan.

**Tab filter.** Teks dengan jumlah; tab aktif bergaris bawah `primary` 2px. Boleh menggulir mendatar.

**Kartu ringkasan** (`summary-card-*`): sudut 20px, gradasi dua titik `tint-*-from` ke `tint-*-to`, lencana ikon bulat, angka dengan unit kecil, satu baris keterangan `on-tint-muted`. Lebar kartu sekitar 140 sampai 160px pada deret yang menggulir; grid dua kolom pada tablet tegak.

**Kartu kegiatan dengan kaki status.** Kartu putih berisi judul dan jam; di bawahnya **kaki status** (`status-footer-aman`, `status-footer-padat`, `status-footer-bentrok`) berisi ikon, kata status, dan tautan aksi di kanan.

**Blok kegiatan** (`event-*`): isi pucat sesuai kategori, garis kiri 4px warna kategori, sudut 12px; draf (`event-draf`) berisi putih dengan tepi putus-putus dan label "Draf"; blok bentrok diberi lencana ikon kecil. Pada daftar agenda, tiap kegiatan satu baris penuh dengan jam di kiri.

**Kepala hari dan lingkaran tanggal.** Tanggal terpilih pada jalur tujuh hari dan pemilih: lingkaran `primary` 40px (`day-circle-selected`); hari ini diberi cincin tipis bila belum terpilih; rentang berpita `surface-alt`.

**Label waktu-sekarang** (`now-label`): pil kecil `now-line` berisi jam di kiri garis horizontal 1px pada tampilan Hari.

**Chip jam** (`chip-slot`): pil putih bertepi halus berisi jam dan ikon jam kecil, berjajar dan menggulir mendatar; di sampingnya tombol teks "Atur sendiri".

**Sheet bawah** (`sheet-bottom`): sudut atas 28px, pegangan, judul `h3`, isi dapat digulir, tombol aksi tertempel di dasar.

**Kartu keputusan** (`decision-aman`, `decision-bersyarat`, `decision-pertimbangkan`): wadah berwarna status, ikon, judul keputusan, ringkasan satu kalimat; di bawahnya perbandingan skor, alasan, blok Penjelasan AI, slot alternatif, tombol aksi.

**Chip beban** (`load-ringan`, `load-padat`, `load-overload`): pil berisi ikon, skor, dan kata. Ambang mengikuti PRD: di bawah 50 Ringan, 50 sampai 75 Padat, di atas 75 Overload.

**Blok AI** (`ai-note`) dan **lencana AI** (`ai-badge`): latar `ai-container`, ikon dan label "Penjelasan AI" berwarna `ai`; lencana ungu kecil "Baru" atau "AI" pada pintu masuk. Selalu dapat diabaikan tanpa mengubah keputusan.

**Input** (`input-text`): tinggi 48px, tepi `outline-strong`, label tetap terlihat di atas kolom, galat berikon dan berteks.

**Navigasi** (`bottom-nav`, `nav-item-active`): empat tujuan berlabel, item aktif berpil `primary-container`.

**Banner** (`banner-install`, `banner-offline`): sudut 20px, ikon, satu kalimat, satu tombol teks, tombol tutup.

**Heatmap beban.** Jalur tujuh sel harian berisi skor dan label singkat; warna mengikuti tiga pita status; Overload berpola arsir; keterangan satu baris di bawahnya. Rincian komponen skor (R, J, M, Q) muncul di sheet saat sel diketuk.

**Keadaan khusus.** Kerangka memuat, keadaan kosong dengan contoh kalimat dan ilustrasi garis buatan sendiri, galat yang menjelaskan langkah berikutnya, label Mode demo.

## Do's and Don'ts

Lakukan:

- Letakkan aksi utama dalam jangkauan ibu jari dan pertahankan area sentuh minimal 44x44px.
- Tampilkan keputusan dan alasan dengan angka dari mesin aturan.
- Pasangkan setiap warna status dengan ikon dan kata.
- Pisahkan konten AI dengan blok dan lencana ungu berlabel.
- Pakai pola angka besar dengan unit kecil pada ringkasan dan skor.
- Pakai kaki status untuk bentrok agar peringatan terlihat sekilas dan punya aksi.
- Jaga kontras minimal 4,5:1 untuk teks dan 3:1 untuk garis kontrol dan ikon penting.
- Uji di ponsel Android sungguhan, dalam mode pesawat, dan dengan papan ketik terbuka.
- Pakai font, ikon, dan ilustrasi berlisensi open source atau public domain, dan catat di berkas lisensi pihak ketiga.

Jangan:

- Jangan memakai hover sebagai satu-satunya cara memperlihatkan informasi.
- Jangan memakai popover kecil di ponsel; pakai sheet bawah.
- Jangan memakai warna sebagai satu-satunya pembeda status.
- Jangan memakai gradasi selain pada kartu ringkasan, dan jangan memakai efek kaca.
- Jangan menyalin ilustrasi, logo, foto, atau nama dari gambar referensi.
- Jangan memakai emoji sebagai ikon atau menaruh ikon di setiap baris.
- Jangan menampilkan skor tanpa label pita.
- Jangan membuat teks AI terlihat seperti keputusan.
- Jangan memakai kata menakutkan atau menyalahkan pengguna.
- Jangan membiarkan layar kosong saat AI gagal; tampilkan teks cadangan.
- Jangan menambah layar atau fitur di luar PRD hanya demi tampilan.
