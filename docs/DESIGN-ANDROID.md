# Desain Android: minimalis modern, berkarakter, tanpa AI slop

Warna, tipografi, dan bentuk tetap mengikuti `DESIGN-PWA.md`. Dokumen ini menambah arah gaya dan larangan untuk Android. Bila bertentangan soal gaya Android, dokumen ini yang dipakai. Bagian bertanda **[USULAN]** belum diputuskan pemilik proyek.

## Arah

Tenang dan jelas seperti aplikasi alat, ramah seperti Duolingo, tetapi tidak kekanak-kanakan.

- Satu layar, satu pertanyaan utama, satu tombol utama.
- Ruang kosong lebih dipilih daripada kartu, garis, atau ikon tambahan.
- Kepribadian datang dari karakter, kalimat, dan gerak kecil; bukan dari hiasan.

## Karakter [USULAN]

Karakter ini adalah "pet" poin overwhelmed (F17, Tahap 3 di PRD). Ia hanya menampilkan poin dan tidak mengubah angka.

- Bentuk geometris sederhana, warna rata dari token, mata dan mulut seperlunya. Tanpa bayangan 3D, gradasi, atau detail bulu.
- Tiga ekspresi mengikuti pita beban: santai (Ringan), fokus (Padat), lelah (Overload). Lelah, bukan sedih atau marah: tidak boleh membuat pengguna merasa bersalah.
- Muncul di tempat yang ada artinya: kartu beban, check-in, keadaan kosong. Maksimal satu per layar, tidak di navigasi atau di tiap kartu.
- Digambar sendiri sebagai vector drawable. Bukan hasil generator gambar AI, bukan meniru maskot merek lain.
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
