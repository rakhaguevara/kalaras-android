# Desain Android: minimalis modern, berkarakter, tanpa AI slop

Tipografi, bentuk, dan warna status mengikuti `DESIGN-PWA.md`. Warna utama Android berbeda dari PWA: lihat bagian Warna. Dokumen ini menambah arah gaya dan larangan untuk Android. Bila bertentangan soal gaya Android, dokumen ini yang dipakai. Bagian bertanda **[USULAN]** belum diputuskan pemilik proyek.

## Arah

Tenang dan jelas seperti aplikasi alat, ramah seperti Duolingo, tetapi tidak kekanak-kanakan.

- Satu layar, satu pertanyaan utama, satu tombol utama.
- Ruang kosong lebih dipilih daripada kartu, garis, atau ikon tambahan.
- Kepribadian datang dari karakter, kalimat, dan gerak kecil; bukan dari hiasan.

## Bentuk dan tata letak (1 Januari 2027, dari prototipe Kalaras v3)

Susunan dan bentuk mengikuti v3; warnanya tetap palet biru di bawah ini, bukan cokelat dan hijau milik v3.

- **Lanskap** (`Lanskap.kt`) adalah kepala Beranda, Beban, dan Profil: tiap hari satu teras, tinggi teras adalah bebannya, garis putus-putus adalah batas. Judul dan angka besar ditulis di langitnya. Angka pada teras tidak boleh tertutup garis batas.
- Warna tepi teras menurut pita beban (`KategoriBeban.tepi()`); di Beranda dan Profil hanya dua: di bawah atau di atas batas jam.
- Data waktu (blok jadwal, teras, bilah skor) bersudut siku. Radius lain hanya dari `Bentuk`: label `sm` 6dp, tombol dan isian `md` 10dp, kartu `lg` 12dp, lembar 18dp. `pil` hanya untuk bilah navigasi.
- Tugas terdekat di Beranda adalah catatan tempel: kertas miring berselotip, dua per baris, paling banyak empat (pilihan pemilik proyek, bukan kartu v3).
- Daftar memakai garis tipis, bukan kartu. Pindah tampilan dalam satu layar memakai `TabTeks`; `KontrolSegmen` hanya untuk pilihan di dalam formulir.
- Strip setinggi status bar berwarna `biru` digambar sekali di `KerangkaAplikasi`, supaya isi yang digulir tidak menabrak jam.

## Warna (1 Januari 2027, dari paket `kalaras-paket-ai`)

Datar: biru dan putih di atas latar abu kebiruan; di tema gelap, biru tua di atas latar biru kehitaman. Semua layar ikut tema, termasuk Tugas dan widget. Pengguna memilih tema di Profil: ikuti HP (bawaan), terang, atau gelap.

Nilai lengkap ada di `ui/theme/Color.kt` (`PaletTerang` dan `PaletGelap`); setiap token wajib punya nilai di keduanya. Bila `background` berubah, ubah juga `latar` di `res/values` dan `res/values-night`; bila `biru` berubah, ubah juga `ic_launcher_background.xml`. Tema biru, kuning mentega, dan krem (29 Desember 2026) diganti oleh ini.

| Token | Terang | Gelap | Pemakaian |
|---|---|---|---|
| `primary` | #2457D6 | #8FB0FF | Tombol utama, hari terpilih, segmen aktif, tombol tambah |
| `primaryContainer` | #DFE8FC | #2A4278 | Tab aktif di bilah navigasi, chip terpilih |
| `jadwal` | #2457D6 | #1E2F5C | Kartu jadwal; teks di dalamnya `onJadwal`, `onJadwalMuted` |
| `biru` | #CFDEFB | #2B4A86 | Langit lanskap, kepala layar Tugas dan Grup, kartu saran |
| `background` | #F4F6FA | #0F1726 | Latar halaman |
| `surface` | #FFFFFF | #1A2539 | Kartu, lembar bawah |
| `surfaceAlt` | #E9EFFC | #25324B | Blok sekunder di dalam kartu |
| `ink`, `onSurface` | #131A2B | #EDF1F9 | Teks utama |
| `onSurfaceMuted` | #4D5A72 | #B2BDD2 | Teks sekunder |
| `tahapSelesai` | #D5EBB8 | #2F4A2C | Kartu tugas; tahap selalu ditulis juga |
| `tahapBerjalan` | #E2D6F8 | #40355E | Kartu tugas |
| `tahapAkanDatang` | #CBE3FA | #1D4656 | Kartu tugas |
| `lewat` | #C2571A | #F0935A | Jam di atas kapasitas |
| `bukitJauh` | #B4CBF6 | #3B5C9E | Bukit belakang lanskap |
| `bukitDekat` | #93B3F0 | #24407A | Bukit depan lanskap |
| `tanah` | #1F3263 | #14203A | Badan teras; teksnya `onTanah` |
| `tepiRingan` | #5B8DF5 | #8FB0FF | Tepi teras |
| `tepiPadat` | #F2B33D | #F2BE5C | Tepi teras |
| `tepiPenuh` | #E5533D | #FF8A7A | Tepi teras |
| `teman` | #7683A3 | #5D6C90 | Jam sibuk anggota grup |
| `kosongBersama` | #BFE5C9 | #2C6146 | Waktu kosong bersama; teksnya `onKosongBersama` |
| `catatanTempel` | empat pasang | empat pasang | Kertas dan selotip catatan tugas di Beranda |

- Warna status (aman, padat, bentrok), kategori, dan ungu untuk AI tetap terpisah dari warna utama.
- `KartuMap` (map dengan telinga miring) hanya untuk beban minggu dan kartu tugas. Selebihnya `KartuPermukaan`.

## Huruf dan ikon

- Sofia Sans Extra Condensed untuk judul dan angka besar, Plus Jakarta Sans untuk selebihnya; dua berkas variabel di `res/font`. Hanya gaya yang didefinisikan di `Type.kt` yang boleh dipakai; gaya lain jatuh ke huruf bawaan.
- Ikon: Lucide, di `ui/komponen/Ikon.kt`. Lisensi semuanya ada di `assets/lisensi.txt`.

## Navigasi

- Lima tujuan dalam kapsul mengambang: Beranda, Beban, Tugas, Grup, Profil. Kalender dibuka dari Beranda.
- Tombol tambah di kanan kapsul membuka Undangan, Poster, dan Tugas.
- Pesan dengan "Urungkan" muncul di atas kapsul setelah perubahan yang bisa dibatalkan.

## Karakter

Satu: **kapibara** dengan jeruk di kepalanya, milik pemilik proyek. Maskot jingga (28 Desember 2026) sudah tidak dipakai.

- Digambar di `ui/komponen/Kapibara.kt` dari bentuk di prototipe v3. Warnanya sama di tema terang dan gelap.
- Tiga suasana: segar, biasa, mengantuk (tidur tanpa jeruk). Mengantuk, bukan sedih atau marah: tidak boleh membuat pengguna merasa bersalah.
- Di lanskap ia berdiri di hari yang dipilih dan berjalan saat hari diganti. Suasananya dihitung dari jam terisi hari itu, tidak disimpan, dan tidak mengubah angka. Ketukan membuka alasannya. Pengguna bisa menyembunyikannya di Profil.
- Di luar lanskap pakai `PanggungKapibara`: onboarding, masuk, baca poster. Maksimal satu per layar, tidak di navigasi atau di tiap kartu.
- Ikon aplikasi, ikon notifikasi, dan layar pembuka memakai bentuk yang sama: `ic_launcher_*.xml`, `ic_notifikasi.xml`, `logo_pembuka.xml`. Bila bentuknya berubah, ubah juga berkas itu.
- Selalu vektor, warna rata, tanpa bayangan 3D atau detail bulu. Bukan hasil generator gambar AI.

Yang diambil dari Duolingo: tombol tebal yang terasa bisa ditekan, umpan balik langsung, kalimat pendek dan hangat. Yang tidak diambil: streak yang menekan, XP, konfeti di setiap aksi, notifikasi yang merajuk.

## Larangan (tanda AI slop)

Tampilan:

- Gradasi ungu atau biru, efek kaca, cahaya (glow).
- Emoji atau karakter teks sebagai ikon. Pakai satu keluarga ikon.
- Ikon di setiap baris, lencana "AI" atau "Baru" di mana-mana.
- Kartu di dalam kartu; semua blok dibuat kartu dengan bobot sama.
- Deret tiga kartu statistik yang mengulang angka yang sudah tampil.
- Label kecil huruf kapital di atas judul.

Tulisan:

- Kalimat promosi ("cerdas", "revolusioner", "tingkatkan produktivitasmu").
- Menjelaskan cara kerja aplikasi di layar; tampilkan hasilnya.
- Kata menakutkan atau menyalahkan. Pakai "kamu" dan saran, bukan perintah.

Kode:

- Warna, ukuran teks, dan radius ditulis langsung di layar; pakai `Warna`, `MaterialTheme.typography`, `Bentuk`.
- Komponen baru padahal sudah ada di `ui/komponen`.

## Sebelum menyebut layar selesai

1. Periksa dengan skill `unslop-anything` (perintah `review`).
2. Jalankan di emulator dan lihat hasilnya, termasuk keadaan kosong dan galat.
3. Lihat di tema terang dan gelap.
4. Area sentuh minimal 48dp; warna status selalu bersama ikon dan kata.
