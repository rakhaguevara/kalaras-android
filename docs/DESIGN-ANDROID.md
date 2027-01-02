# Desain Android: dunia Laras, datar dan gempal, tanpa AI slop

Sejak 2 Januari 2027 tampilan Android mengikuti gaya maskot Laras (permintaan pemilik proyek): huruf, bentuk, dan warna di sini menggantikan `DESIGN-PWA.md` untuk Android. Dokumen ini menambah arah gaya dan larangan untuk Android. Bila bertentangan soal gaya Android, dokumen ini yang dipakai. Bagian bertanda **[USULAN]** belum diputuskan pemilik proyek.

## Arah

Dunia Laras: datar, cerah, gempal, ramah seperti Duolingo, tetapi tidak kekanak-kanakan. Gaya gambarnya mengikuti prompt maskot pemilik proyek: tanpa garis tepi, tanpa gradien, tanpa tekstur, sudut membulat, dan satu pita gelap rata sebagai bayangan.

- Satu layar, satu pertanyaan utama, satu tombol utama.
- Ruang kosong lebih dipilih daripada kartu, garis, atau ikon tambahan.
- Kepribadian datang dari Laras, kalimat, dan gerak kecil; bukan dari hiasan.

## Bentuk dan tata letak (2 Januari 2027)

Susunan layar tetap dari prototipe Kalaras v3; bentuknya mengikuti Laras.

- **Lanskap** (`Lanskap.kt`) adalah kepala Beranda, Beban, dan Profil: tiap hari satu bongkah tanah berumput, tingginya adalah bebannya, garis putus-putus adalah batas. Latarnya pemandangan dari paket `Kalaras-Kebun` (lihat bagian Pemandangan). Angka pada teras tidak boleh tertutup garis batas.
- Warna rumput menurut pita beban (`KategoriBeban.tepi()`): hijau, kuning, merah. Di Beranda dan Profil hanya dua: di bawah atau di atas batas jam.
- Radius hanya dari `Bentuk`: label teks kecil `xs` 6dp, blok dan bar `sm` 8dp, tombol dan isian `md` 16dp, kartu `lg` 20dp, lembar 28dp. `pil` hanya untuk bilah navigasi. Label tidak diletakkan sebagai kotak membulat di dalam kapsul: di strip minggu Kalender, beban menjadi kaki petak hari (`NavigasiKalender.kt`).
- Kedalaman hanya satu pita gelap rata di bawah blok: `timbulBulat` atau `alas` di `ui/komponen/Timbul.kt`. Tidak ada bayangan kabur.
- Tombol (`TombolUtama`, `TombolLembut`, `TombolSekunder`) berdiri di atas tepi 4dp dan turun saat ditekan.
- `KartuMap` adalah map gempal: punggung bertelinga, selembar kertas, dan sampul depan.
- Tugas terdekat di Beranda (`CatatanTempel.kt`, konsep `Kalaras-Notes` milik pemilik): paling banyak tiga catatan, kertas bersudut lipat dengan selotip bergaris dan butiran. Warnanya mengikuti prioritas (kuning tinggi, biru sedang, hijau rendah) dan prioritasnya selalu ditulis. Dua berdampingan; yang sendirian selebar halaman, dengan Laras memegang pensil bila Laras ditampilkan.
- Daftar memakai garis tipis, bukan kartu. Pindah tampilan dalam satu layar memakai `TabTeks`; `KontrolSegmen` hanya untuk pilihan di dalam formulir.
- Strip setinggi status bar digambar sekali di `KerangkaAplikasi` (warna langit gambar di Beranda, Beban, Tugas, dan Profil; `langit` di Grup), supaya isi yang digulir tidak menabrak jam.

## Jarak (aturan pemilik, 2 Januari 2027)

Tidak ada elemen yang bersentuhan. Rujukan rasanya: Apple Human Interface Guidelines (rapi, presisi, lega), dipakai di Android dan nanti di iOS.

- **Antar-bentuk** (blok, bar, sel, pil sorot, pita): paling sedikit 4 dp terlihat, termasuk terhadap tepi bawah tombol tebal (`alas`).
- **Antar-tombol** yang bisa ditekan: 8 dp. Kolom berdampingan (Grup) juga 8 dp.
- **Isi di dalam wadah** (pil tab di kapsul, hari terpilih di strip): paling sedikit 6 dp dari tepi wadah.
- **Sudut bertingkat** konsentris: lengkung dalam = lengkung luar dikurangi jaraknya.
- **Skala jarak:** 4, 6, 8, 12, 16, 24 dp. Tepi layar 16 dp untuk isi halaman.
- **Area sentuh** paling sedikit 48 dp di Android dan 44 pt di iOS.
- **Bila ruang sempit,** kurangi isinya (ukuran angka, label), jangan jaraknya.
- **Yang sengaja menempel:** Laras berpijak di teras, teras berdiri di tanah strip hari, langit dan lembar bawah sampai tepi layar, garis grid di belakang blok.

## Pemandangan (2 Januari 2027, paket `Kalaras-Kebun` milik pemilik proyek)

Dua puluh gambar `pemandangan_<tempat>_<waktu>.webp`, dipasang lewat `LatarLanskap` di `Pemandangan.kt`. Gradien dan butiran kertas di gambar ini boleh; aturan datar tetap berlaku untuk semua yang digambar aplikasi.

| Tempat | Halaman |
|---|---|
| Jawa | Beranda, widget Beban dan Tanggal |
| Bromo | Beban minggu |
| Rinjani | Beban semester, kepala Tugas |
| Papua | Profil |
| Lereng berbunga | Review, dan semua `PanggungLaras` |

- Tema terang memakai pagi (sebelum 10.00), siang (sebelum 15.00), atau sore menurut jam HP di zona Asia/Jakarta; tema gelap selalu malam, supaya teks tetap terbaca. Widget hanya siang atau malam.
- Gambar selebar layar dan berdiri di atas strip hari. Di atasnya warna langit rata (`LangitHangat`, `LangitSiang`, `LangitMalam`), tempat judul ditulis. Bila gambarnya diganti, samakan warna itu dengan baris teratasnya.

## Warna (2 Januari 2027, diambil dari Laras)

Cokelat bulu Laras jadi warna utama (biru kalung hanya ada di gambar maskot, keputusan pemilik 2 Januari 2027), jingga jeruk untuk tombol tambah dan hari terpilih di strip tanah, hijau daun `#71951E` dan cokelat tanah untuk lanskap, merah `#E00000`, `#BC0202`, `#B93636` untuk bahaya dan tugas, biru `#97D7FF` untuk prioritas sedang dan kerja (pilihan pemilik, 2 Januari 2027), di atas latar krem hangat dengan teks cokelat tua; di tema gelap, cokelat sangat tua. Semua layar ikut tema, termasuk Tugas dan widget. Pengguna memilih tema di Profil: ikuti HP (bawaan), terang, atau gelap.

Nilai lengkap ada di `ui/theme/Color.kt` (`PaletTerang` dan `PaletGelap`); setiap token wajib punya nilai di keduanya. Bila `background` berubah, ubah juga `latar` di `res/values` dan `res/values-night`; bila `langit` berubah, ubah juga `ic_launcher_background.xml`. Tema biru, kuning mentega, dan krem (29 Desember 2026) diganti oleh ini.

| Token | Terang | Gelap | Pemakaian |
|---|---|---|---|
| `primary` | #8A4B1F | #F0B47A | Tombol utama, hari terpilih, segmen aktif |
| `primaryContainer` | #FBE0BD | #5C3A20 | Tab aktif di bilah navigasi, chip terpilih, tombol menu tambah |
| `jeruk`, `onJeruk` | #F5931E, #33231A | sama | Tombol tambah |
| `jadwal` | #9A5E2B | #6B4122 | Kartu jadwal; teks di dalamnya `onJadwal`, `onJadwalMuted` |
| `langit` | #FFE7C2 | #3B2A1E | Kepala layar Tugas dan Grup, kepala widget Kalender, label batas |
| `background` | #FFF8EE | #1B1410 | Latar halaman |
| `surface` | #FFFFFF | #281E17 | Kartu, lembar bawah |
| `surfaceAlt` | #F8EDDD | #3A2C21 | Blok sekunder di dalam kartu |
| `outline` | #EADBC6 | #4A392C | Tepi kartu dan tombol |
| `ink`, `onSurface` | #33231A | #F8F1E7 | Teks utama |
| `onSurfaceMuted` | #6F5A4B | #CFBEAF | Teks sekunder |
| `tahapSelesai` | #E3ECBD | #35431A | Kartu tugas; tahap selalu ditulis juga |
| `tahapBerjalan` | #FCE3C2 | #4D3A22 | Kartu tugas |
| `tahapAkanDatang` | #EDE5DA | #3D342B | Kartu tugas |
| `safe`, `alert` | #71951E, #BC0202 | #A9C95C, #FF9191 | Status ringan dan bahaya; teksnya di wadah masing-masing |
| `lewat` | #C25A00 | #F7A15C | Jam di atas kapasitas |
| `tanah` | #8A5427 | #4A2E1C | Badan teras; teksnya `onTanah` |
| `tepiRingan`, `tepiPadat`, `tepiPenuh` | #71951E, #F5B02E, #E00000 | #8CB030, #F2BE5C, #E00000 | Rumput teras |
| `teman` | #BBA999 | #7D6B5D | Jam sibuk anggota grup |
| `kosongBersama` | #D7E6A8 | #47590F | Waktu kosong bersama; teksnya `onKosongBersama` |
| `catatanTempel` | empat pasang | empat pasang | Kertas dan selotip catatan tugas di Beranda dan widget |

- Warna status (aman, padat, bentrok), kategori, dan ungu untuk AI tetap terpisah dari warna utama.
- `KartuMap` (map dengan telinga miring) hanya untuk beban minggu dan kartu tugas. Selebihnya `KartuPermukaan`.

## Huruf dan ikon

- Nunito (ujung membulat) untuk semua teks, satu berkas variabel di `res/font`. Hanya gaya yang didefinisikan di `Type.kt` yang boleh dipakai; gaya lain jatuh ke huruf bawaan.
- Ikon: Lucide, di `ui/komponen/Ikon.kt`. Lisensi semuanya ada di `assets/lisensi.txt`.

## Navigasi

- Empat tujuan dalam kapsul mengambang (Beranda, Beban, Tugas, Grup), Profil sebagai bulatan sendiri di kiri tombol tambah; ketiganya sama tinggi. Tab yang tidak terpilih berbagi lebar sama rata. Kalender dibuka dari Beranda.
- Tombol tambah di paling kanan membuka Undangan, Poster, Acara bareng, dan Tugas, tersusun seperempat lingkaran dari kiri ke atas tombol; bilah tab disembunyikan selama menu terbuka.
- Lonceng (`Lonceng.kt`) ada di kanan atas setiap halaman, dengan jumlah ajakan yang menunggu jawaban. Ia membuka halaman Notifikasi; ajakan dari semua grup dijawab di sana.
- Ajakan yang kamu kirim atau kamu jawab bisa langsung masuk kalendermu, dan keluar lagi saat jawabannya berubah.
- Pesan dengan "Urungkan" muncul di atas kapsul setelah perubahan yang bisa dibatalkan.

## Widget

Widget memakai bahasa bentuk yang sama dengan aplikasi dan ikut tema yang dipilih di Profil (`widget/LanskapWidget.kt`).

- Beban: skor hari ini di langit, pekan ini sebagai teras, Laras di hari ini. Tanggal: angka besar di langit, jumlah agenda di tanah.
- Deadline: satu catatan tempel. Kalender: kepala berwarna `langit`, tab bergaris bawah, tugas di kertas catatan.
- Peluncur tidak bisa memuat huruf aplikasi, jadi judul Nunito digambar sebagai gambar (`Judul`); teks lain memakai huruf sistem.

## Karakter

Satu: **Laras**, kapibara Kalaras dengan jeruk di kepala dan kalung biru berlembar kalender. Gambarnya dibuat pemilik proyek dengan generator gambar dari prompt miliknya (paket `Kalaras-Laras-Lengkap`), menggantikan model 3D.

- Berkas di `res/drawable-nodpi` berupa WebP dengan kaki di 96% tinggi gambar. Animasi adalah strip enam bingkai persegi (`GerakLaras` di `ui/komponen/Laras.kt`); diam pada satu bingkai bila animasi sistem dimatikan.
- Suasana harian: segar, biasa, mengantuk. Mengantuk, bukan sedih atau marah. Suasana dihitung dari jam terisi, tidak disimpan, dan tidak mengubah angka.
- Maksimal satu Laras per layar, tidak di navigasi.

| Tempat | Gambar |
|---|---|
| Lanskap | Berkedip saat segar, biasa, mengantuk; berjalan saat hari diganti |
| Ringkasan skor | Segar, biasa, atau kewalahan menurut pita skor |
| Onboarding | Enam ilustrasi `laras_onboarding_1`–`6` |
| Masuk | Melambai tenang (`laras_sapa`, dari `Kalaras-Kebun/laras.png`) |
| Panel Laras di Profil | Menyapa |
| Kartu keputusan | Kaget bila bentrok; berhasil, berpikir, atau kewalahan menurut keputusan |
| AI bekerja | Berpikir; memasak saat memecah tugas |
| Kosong | Membuka kotak; lega bila hari memang longgar; pesta bila semua tugas selesai |
| Baca poster | Berpikir, atau gagal |
| Pengingat | Memohon izin, lalu mendukung; dipakai juga di notifikasi |
| Review | Medali bila minggunya seimbang |
| Ajakan grup | Terharu bila semua bisa |
| Ikon aplikasi dan layar pembuka | Kepala Laras |

Anggota grup memakai enam avatar dari paket yang sama (`avatar_*`); pengguna sendiri tetap inisial.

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
