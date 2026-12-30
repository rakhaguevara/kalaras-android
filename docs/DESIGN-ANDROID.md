# Desain Android: minimalis modern, berkarakter, tanpa AI slop

Tipografi, bentuk, dan warna status mengikuti `DESIGN-PWA.md`. Warna utama Android berbeda dari PWA: lihat bagian Warna. Dokumen ini menambah arah gaya dan larangan untuk Android. Bila bertentangan soal gaya Android, dokumen ini yang dipakai. Bagian bertanda **[USULAN]** belum diputuskan pemilik proyek.

## Arah

Tenang dan jelas seperti aplikasi alat, ramah seperti Duolingo, tetapi tidak kekanak-kanakan.

- Satu layar, satu pertanyaan utama, satu tombol utama.
- Ruang kosong lebih dipilih daripada kartu, garis, atau ikon tambahan.
- Kepribadian datang dari karakter, kalimat, dan gerak kecil; bukan dari hiasan.

## Warna (29 Desember 2026, dari referensi pemilik proyek)

Datar: biru, kuning mentega, dan putih di atas latar krem. Nilai kode ada di `ui/theme/Color.kt`; bila berubah, ubah juga `res/values/colors.xml` dan `ic_launcher_background.xml`.

| Token | Hex | Pemakaian |
|---|---|---|
| `primary` | #3A50A3 | Biru tua: tombol utama, segmen aktif, kartu jadwal, bilah bawah, tombol teks |
| `primaryContainer` | #F3E68A | Kuning: tab, chip, dan hari terpilih, tombol tambah, jam di kartu jadwal |
| `biru` | #739CD2 | Kartu beban, garis waktu, lingkaran di belakang maskot, ikon aplikasi |
| `biruMuda` | #C0E4F1 | Tombol lembut, jalur bilah skor |
| `background` | #F4F1EF | Latar halaman |
| `surfaceAlt` | #E8ECF4 | Blok sekunder di dalam kartu putih |
| `ink`, `onSurface` | #1F2126 | Teks utama |
| `onSurfaceMuted`, `onPrimaryMuted`, `onBiruMuted` | #595D68, #CBD5EF, #1C2A47 | Teks sekunder di putih, di biru tua, di biru |
| `outline`, `outlineStrong` | #E0DFE2, #7D818C | Tepi kartu, tepi kontrol |

- Warna status (aman, padat, bentrok), kategori, dan ungu untuk AI tidak berubah.
- Teks di atas `biru` selalu gelap; teks putih di sana kontrasnya hanya 2,9:1. Teks putih atau kuning hanya di atas `primary`.
- `KartuMap` (kartu berbentuk map dengan takik di kanan atas) hanya untuk beban pekan. `KartuJadwal` untuk jadwal. Selebihnya `KartuPermukaan` putih.

## Karakter

Karakter ini adalah "pet" poin overwhelmed (F17, Tahap 3 di PRD). Ia hanya menampilkan poin dan tidak mengubah angka.

- Maskot jingga milik pemilik proyek: `res/drawable/maskot_*.xml`, dijiplak dari gambarnya. Garis hitamnya hilang di atas biru tua, jadi taruh di atas biru, putih, atau latar.
- Bentuk geometris sederhana, warna rata, mata dan mulut seperlunya. Tanpa bayangan 3D, gradasi, atau detail bulu.
- Tiga ekspresi mengikuti pita beban: santai (Ringan, `maskot_santai`), fokus (Padat, `maskot_baca`), lelah (Overload, `maskot_lelah`). Lelah, bukan sedih atau marah: tidak boleh membuat pengguna merasa bersalah.
- Muncul di tempat yang ada artinya: layar pembuka, onboarding, halaman masuk, kartu beban, keadaan kosong. Maksimal satu per layar, tidak di navigasi atau di tiap kartu.
- Selalu vector drawable. Bukan hasil generator gambar AI, bukan meniru maskot merek lain.
- Animasi singkat saat ekspresi berubah; hormati pengaturan "Remove animations".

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
3. Area sentuh minimal 48dp; warna status selalu bersama ikon dan kata.
