# PRD: Penjadwal Cerdas Mahasiswa (versi demo)

Nov 21, 2026 · @DWDG UII

## Ringkasan

Aplikasi ini membantu mahasiswa memutuskan apakah sebuah kegiatan baru muat di jadwalnya, lewat peringatan bentrok dan estimasi dampak beban sebelum kegiatan itu dikonfirmasi.

Produk ini bukan kalender yang lebih rapi. Fungsi utamanya menjawab dua pertanyaan yang tidak dijawab kalender biasa: "kalau aku ambil ini, apakah bentrok?" dan "kalau bentrok atau padat, seberapa berat dampaknya ke hariku?"

- **Pengguna:** mahasiswa yang mengikuti organisasi, kepanitiaan, atau kerja sampingan di samping kuliah.
- **Nilai inti:** simulasi "bagaimana kalau" yang menampilkan kondisi sebelum dan sesudah, lalu kartu keputusan lengkap dengan alasan.
- **Tujuan dokumen:** menetapkan cakupan produk, logika inti, dan peran AI. Teknologi dan desain visual ada di dokumen terpisah (lihat Dokumen terkait).
- **Konteks:** satu ide dibangun menjadi dua produk: PWA untuk babak final Hackvidia Arkavidia 11.0 (subtema AI for Daily Living, tim Salam 3 Jari, Universitas Islam Indonesia) dan aplikasi Android native untuk tugas akhir. Nama produk masih nama kerja.

Status dokumen: final (diperbarui 2 Januari 2027; tambahan 2 Januari 2027 hanya menyangkut versi Android). Semua angka target dan bobot skor di dokumen ini adalah asumsi awal yang perlu divalidasi. Revisi 25 November 2026: prioritas fitur dan nilai awal kapasitas disesuaikan dengan survei awal (lihat Temuan survei awal). Revisi 30 November 2026: dokumen dijadikan final; cakupan dipisah per produk (PWA dan Android), bagian teknologi dipindah ke PTD, label kategori beban disamakan menjadi ringan, padat, dan overload, dan keputusan yang sudah ditetapkan dipisah dari pertanyaan yang masih terbuka.

**Catatan untuk AI pembaca:** PRD ini hanya menjelaskan apa yang dibangun dan mengapa: pengguna, fitur, alur, aturan produk, dan peran AI di dalam produk. Semua acuan penggunaan teknologi (bahasa, kerangka kerja, basis data, penyedia dan model AI, struktur kode, dan konvensi) ada di berkas PTD (Product Tech Document). Bila bagian teknologi di PRD ini berbeda dengan PTD, PTD yang berlaku. Jangan memilih teknologi sendiri; rujuk PTD, dan bila PTD belum menjawab, tanyakan dulu. Tampilan antarmuka (warna, tipografi, tata letak, komponen) diatur oleh DESIGN-PWA untuk ponsel dan DESIGN-Web untuk laptop dan desktop (versi Android: DESIGN-ANDROID); bila ada selisih, perilaku produk mengikuti PRD dan visual mengikuti berkas DESIGN.

## Produk dan dokumen terkait

Satu ide dan satu logika produk dipakai pada dua produk yang dibangun terpisah. Perilaku produk mengikuti PRD ini; teknologi mengikuti PTD masing-masing.

| Aspek | PWA | Android native |
| --- | --- | --- |
| Tujuan | Produk final babak final Hackvidia Arkavidia 11.0: Hacking Day 29 sampai 31 Januari 2027, 24 jam, luring di kawasan ITB (berlaku bila tim lolos finalis) | Tugas akhir; tidak diikutsertakan dalam Hackvidia |
| Pengerjaan | Dari nol selama sesi Hacking Day; cakupan dipotong sesuai waktu | Bertahap, tanpa batas waktu lomba |
| Bentuk | Progressive Web App: mobile-first untuk ponsel, tetap nyaman di laptop untuk juri | Aplikasi Android native |
| Cakupan fitur | Tahap 1, dipotong sesuai tabel di bawah | Tahap 1 lebih dulu; selanjutnya mengikuti kebutuhan tugas akhir |
| Acuan teknologi | PTD-PWA | PTD-Mobile |
| Acuan desain | DESIGN-PWA (ponsel) dan DESIGN-Web (laptop dan desktop) | DESIGN-ANDROID (warna, huruf, bentuk, dan maskot Laras) |

Aturan Hacking Day mengikat versi PWA: produk fungsional hanya boleh dikembangkan selama sesi berlangsung. Karena itu, kode, migrasi basis data, fungsi server, dan data uji tidak dipindahkan di antara kedua produk. Rincian kepatuhan ada di PTD-PWA (bagian 2 dan 14).

### Cakupan Tahap 1 pada versi PWA

| Fitur | Status pada Hacking Day | Catatan |
| --- | --- | --- |
| F1 Kalender | Wajib | Tampilan minggu; tampilan hari dan bulan bila waktu cukup |
| F2 Input bahasa natural | Wajib | Memakai AI nyata; pengisian manual sebagai cadangan |
| F4 Deteksi bentrok | Wajib | Mesin aturan dengan uji unit |
| F5 Skor beban dan heatmap | Wajib | Heatmap mingguan boleh dipotong; skor harian tetap ada |
| F6 Simulasi "bagaimana kalau" | Wajib | Perbandingan sebelum dan sesudah |
| F7 Kartu keputusan | Wajib | Penjelasan AI dengan kalimat templat sebagai cadangan; tombol koreksi "terlalu ketat" atau "terlalu longgar" boleh dipotong (usulan) |
| F8 Profil kapasitas | Wajib dengan nilai baku | Pengaturan oleh pengguna boleh dipotong |
| F10 Pemecahan kegiatan dan penyusunan jadwal | Wajib | Langkah dari AI dengan cadangan templat; penempatan oleh mesin aturan dengan uji unit |
| F16 Baca poster dan guidebook | Wajib untuk poster gambar | Memakai AI nyata; PDF panjang boleh dipotong; pengguna meninjau sebelum masuk kalender |
| F17 Poin overwhelmed, check-in, dan nasihat | Bila waktu cukup | Poin dan check-in dahulu; nasihat dari templat; karakter pet tidak dibangun |
| Mode demo | Wajib | Tiga persona, tanpa login, respons AI tersimpan |
| F3 dan F9 | Hanya data contoh (F3) dan templat (F9), bila waktu cukup | Impor penuh dan estimasi AI tidak dibangun |
| Login dan penyimpanan akun | Dipotong lebih dulu bila waktu mepet | Mode demo menjadi jalur utama |
| F11 sampai F15 | Tidak dibangun | Tahap 2 dan 3 |

### Tambahan versi Android

Fitur di bawah hanya untuk aplikasi Android (tugas akhir). Versi PWA tidak berubah.

| Tambahan | Isi | Batas saat ini |
| --- | --- | --- |
| Beranda dan lanskap | Pekan ditampilkan sebagai teras; tinggi teras adalah jam terisi, dengan garis batas kapasitas dan jadwal hari yang dipilih | |
| Grup | Jam sibuk anggota (tanpa judul, tempat, atau skor), waktu kosong bersama, ajakan yang dijawab bisa atau bentrok, usul waktu baru, dan "Acara bareng". Berbagi bersifat dua arah dan bisa dimatikan | Data demo; belum ada sinkron antarpengguna |
| Notifikasi ajakan | Lonceng di tiap halaman dengan jumlah ajakan yang menunggu | Di dalam aplikasi |
| Akun | Onboarding; daftar dan masuk dengan email, Google, atau nomor HP; lupa kata sandi; hapus akun | Data jadwal belum tersimpan di akun |
| Pengingat deadline | Notifikasi lokal (bukan push) untuk tugas yang mendekati tenggat tanpa slot kerja; diaktifkan pengguna | |
| Widget layar utama | Beban, Tanggal, Deadline, dan Kalender | |
| Tema | Ikuti HP, terang, atau gelap | |
| Maskot dan aset | Laras si kapibara dalam gaya datar di seluruh aplikasi (onboarding, beranda, keputusan, keadaan kosong, ikon). Suasananya mengikuti jam terisi, bisa disembunyikan, dan tidak mengubah angka | |

Grup mengubah batas lingkup semula ("kalender bersama antaranggota") khusus di Android: yang dibagikan hanya jam sibuk, tidak ada peran admin atau pengurus.

### Keadaan versi Android per 2 Januari 2027

Aplikasi berjalan dengan data demo dan respons AI tersimpan. Perubahan jadwal hilang saat aplikasi ditutup.

| ID | Keadaan | Catatan |
| --- | --- | --- |
| F1 | Sebagian | Tampilan hari, minggu, dan bulan; tambah dan hapus. Mengubah acara yang sudah ada belum bisa |
| F2 | Demo | Kalimat contoh dibaca dari respons tersimpan; selain itu diisi manual |
| F3 | Tampilan saja | Screenshot KRS dan berkas .ics belum dibaca |
| F4, F5 | Selesai | Dihitung mesin aturan |
| F6 | Selesai | Simulasi sebelum dan sesudah |
| F7 | Sebagian | Penjelasan dari templat; tombol "terlalu ketat" dan "terlalu longgar" belum mengkalibrasi skor |
| F8 | Selesai | Profil kapasitas |
| F9 | Belum | Templat organisasi belum ada |
| F10 | Demo | Langkah dari respons tersimpan atau templat; penempatan oleh mesin aturan |
| F11 | Selesai | Pengingat deadline lokal |
| F12 | Belum | |
| F13 | Demo | Tab Semester di Beban |
| F14 | Demo | Tab Review di Beban, termasuk usulan kapasitas; tanpa AI |
| F15 | Demo | Tempel pesan; respons tersimpan |
| F16 | Demo | Hanya poster contoh; PDF belum |
| F17 | Selesai | Poin, check-in, nasihat templat, dan Laras |

### Dokumen terkait

- DESIGN-ANDROID: warna, gaya, maskot, dan aset versi Android.
- PTD-PWA: teknologi, arsitektur, kontrak AI, dan rencana 24 jam untuk versi PWA.
- PTD-Mobile: teknologi dan arsitektur untuk versi Android.
- DESIGN-PWA dan DESIGN-Web: sistem desain untuk ponsel dan untuk laptop dan desktop.
- Guidebook Hackvidia Arkavidia 11.0: aturan lomba, jadwal, dan rubrik penilaian.

## Latar belakang dan masalah

Mahasiswa mengambil keputusan jadwal tanpa melihat beban sebenarnya: kalender hanya menunjukkan jam yang terisi, bukan seberapa berat sebuah hari atau minggu.

Kalender, grup chat, dan catatan tugas biasanya terpisah. Saat muncul tawaran baru (UKM, kepanitiaan, kerja lepas), keputusan diambil dari perkiraan kasar. Masalahnya baru terasa setelah komitmen dibuat.

| Masalah | Akibat bagi mahasiswa | Respons produk |
| --- | --- | --- |
| Bentrok jam baru ketahuan setelah menyanggupi | Membatalkan atau datang terlambat | Peringatan bentrok sebelum konfirmasi |
| Tidak ada gambaran beban organisasi (rapat rutin, fase puncak event, lama kepanitiaan) | Mengambil dua organisasi atau lebih tanpa tahu risikonya | Profil komitmen organisasi dalam bentuk rentang |
| Jadwal tidak bentrok tetapi padat | Tidak ada jeda, jam tidur terpotong, tugas menumpuk | Skor beban harian dan mingguan |
| Tugas besar tidak punya slot kerja | Deadline mepet | Pemecahan kegiatan dan penyusunan jadwal (F10, Tahap 1) |

Masalah di atas bersumber dari pengalaman mahasiswa dan didukung sebagian oleh survei awal (lihat Temuan survei awal). Validasi lanjutan lewat wawancara singkat dengan 10 sampai 15 mahasiswa sebelum demo (lihat bagian Metrik keberhasilan).

## Temuan survei awal

Survei awal terhadap 40 mahasiswa menunjukkan bahwa 70% responden berminat pada aplikasi ini (skor 4 atau 5 dari 5), dan temuannya mengubah beberapa prioritas di dokumen ini.

| Temuan | Hasil | Dampak pada PRD |
| --- | --- | --- |
| Fitur yang paling dibutuhkan | Peringatan bentrok jam 60%; pengingat deadline 50%; peringatan hari atau minggu padat 45%; perkiraan beban organisasi 37,5% | F11 naik menjadi Should dan didahulukan di Tahap 2 |
| Keraguan terbesar | Harus memasukkan jadwal manual 52,5%; khawatir sarannya tidak akurat 40%; khawatir soal privasi 27,5% | F15 ditambahkan; hasil diberi label perkiraan dengan tombol koreksi; catatan privasi |
| Info organisasi yang dicari | Tugas tiap peran 87,2%; jadwal rapat rutin 66,7%; lama masa kepengurusan 59%; total jam per minggu 23,1% | F9 mendahulukan peran dan masa kepengurusan |
| Alat yang dipakai sekarang | WhatsApp 77,5%; kalender HP atau Google Calendar 67,5%; catatan HP 65% | F15 dan F12 didahulukan di Tahap 2 |
| Kondisi tidur | Tidur kurang dari kebutuhan sering atau hampir selalu: 55% | F7 memasukkan faktor tidur |
| Kapasitas dan jeda | Nyaman 8 jam aktif atau kurang: 82,5% (6 jam atau kurang: 52,5%); jeda 30 menit atau lebih: 87,5% | Nilai awal 8 jam dan 30 menit |
| Format saran | Kartu ringkas berisi keputusan dan alasan dipilih 30%, tertinggi di antara enam format | F7 dipertahankan sebagai format utama |

Basis tiap angka 40 responden valid (satu dari 41 isian tidak dipakai). Sampel didominasi semester 1 sampai 2 (67,5%) dan dijaring lewat penyebaran daring, sehingga angka ini bersifat deskriptif dan tidak mewakili seluruh mahasiswa.

## Target pengguna dan persona

Pengguna utama adalah mahasiswa S1 yang sudah aktif di satu organisasi dan sedang mempertimbangkan komitmen tambahan.

| Persona | Konteks | Kebutuhan utama | Prioritas |
| --- | --- | --- | --- |
| Aktivis berlapis | Sudah di satu himpunan, ditawari UKM atau kepanitiaan lain | Tahu apakah dua organisasi muat, dan kapan beban memuncak | Utama |
| Mahasiswa dengan kerja sampingan | Kuliah, tugas, dan pekerjaan lepas dengan jam tidak tetap | Menyisipkan pekerjaan baru tanpa mengorbankan deadline kuliah | Utama |
| Mahasiswa baru | Baru mengenal beban kuliah dan organisasi | Gambaran beban sebelum memilih organisasi | Sekunder |

Cakupan utama MVP lomba adalah mahasiswa, dengan dua persona pertama sebagai sasaran. Produk berbentuk SaaS untuk pengguna individu: tidak ada peran admin atau pengurus, dan setiap pengguna hanya mengelola akunnya sendiri.

## Prinsip produk dan ruang lingkup

Produk ini menasihati, tidak memutuskan: pengguna selalu memegang keputusan akhir, dan setiap saran harus bisa dijelaskan.

1. **Menasihati, bukan memutuskan.** App menampilkan dampak dan alasan, lalu pengguna memilih.
2. **Bisa dijelaskan.** Skor berasal dari rumus yang terlihat, bukan dari angka yang dikarang model.
3. **Estimasi berupa rentang.** Perkiraan durasi organisasi ditampilkan sebagai kisaran dengan label "perkiraan".
4. **Input seminimal mungkin.** Pengguna cukup mengetik satu kalimat atau mengunggah satu gambar.
5. **Data jadwal bersifat pribadi.** Hanya data yang perlu yang dikirim ke layanan AI.

| Lingkup | Isi |
| --- | --- |
| MVP (Tahap 1, dipakai pada kedua produk) | Kalender, input bahasa natural, deteksi bentrok tiga level, skor beban dan heatmap, simulasi "bagaimana kalau", kartu keputusan dengan penjelasan, profil kapasitas pribadi, profil organisasi berbasis template, pemecahan kegiatan dan penyusunan jadwal, pembacaan poster dan guidebook, poin overwhelmed dengan check-in dan nasihat berbasis templat |
| Setelah MVP | Impor KRS dan .ics, tempel pesan WhatsApp, sinkron Google Calendar dan peringatan proaktif (keduanya didahulukan), peta semester, review mingguan, karakter pet untuk energi |
| Di luar lingkup | Kalender bersama antaranggota, panel admin dan tampilan pengurus, pengguna non-mahasiswa seperti pekerja lepas, notifikasi push native, model machine learning buatan sendiri |

## Fitur dan kebutuhan fungsional

Sembilan fitur berprioritas Must (F1, F2, F4 sampai F8, F10, dan F16) membentuk demo yang utuh; F17 menyertai bila waktu cukup, dan sisanya menyusul. Bila 24 jam tidak cukup, urutan pemotongan (usulan): F17, tombol koreksi F7, F16 untuk PDF panjang (poster gambar tetap), lalu F3 dan F9.

| ID | Fitur | Deskripsi | Prioritas | Tahap |
| --- | --- | --- | --- | --- |
| F1 | Kalender | Tampilan minggu dan bulan; tambah, ubah, hapus acara; kategori kuliah, organisasi, tugas, pribadi | Must | 1 |
| F2 | Input bahasa natural | Satu kalimat diubah menjadi acara terstruktur; pengguna mengonfirmasi hasil ekstraksi | Must | 1 |
| F3 | Impor jadwal | Screenshot KRS atau berkas .ics diubah menjadi acara; pengguna memeriksa sebelum disimpan. Pada demo cukup data contoh | Should | 1 (data contoh), 2 (impor penuh) |
| F4 | Deteksi bentrok | Tiga level: keras, lunak, beban (lihat bagian Logika inti) | Must | 1 |
| F5 | Skor beban dan heatmap | Skor 0 sampai 100 per hari dan per minggu, dengan rincian faktor penyebab | Must | 1 |
| F6 | Simulasi "bagaimana kalau" | Kegiatan baru berstatus draf; tampil perbandingan sebelum dan sesudah; draf baru masuk kalender setelah dikonfirmasi | Must | 1 |
| F7 | Kartu keputusan | Aman, bisa dengan syarat, atau pertimbangkan ulang, beserta alasan, alternatif slot, dan faktor tidur; hasil diberi label perkiraan dan tombol koreksi "terlalu ketat" atau "terlalu longgar" | Must | 1 |
| F8 | Profil kapasitas | Jam aktif per hari, jam tidur minimal, jeda minimal; nilai awal 8 jam aktif dan jeda 30 menit (dari survei awal) | Must | 1 |
| F9 | Profil organisasi | Pola komitmen berupa tugas tiap peran, masa kepengurusan, rapat rutin, dan fase puncak, dengan rentang jam per minggu sebagai pelengkap; Tahap 1 memakai templat; Tahap 2 menambah estimasi AI dari teks yang ditempel pengguna | Should | 1 (template), 2 (estimasi AI) |
| F10 | Pemecahan kegiatan dan penyusunan jadwal | Kegiatan yang diambil dipecah menjadi langkah dengan estimasi durasi (berlabel perkiraan), lalu mesin aturan menempatkannya ke slot kosong secara mundur dari tenggat tanpa melampaui kapasitas harian; pengguna mengonfirmasi sebelum masuk kalender | Must | 1 |
| F11 | Peringatan proaktif | Pengingat jika tugas mendekati deadline tanpa slot kerja | Should | 2 (didahulukan) |
| F12 | Sinkron Google Calendar | Impor dan ekspor acara lewat akun Google | Should | 2 (didahulukan) |
| F13 | Peta semester | Heatmap sepanjang semester dengan kalender akademik dan fase puncak organisasi | Could | 3 |
| F14 | Review mingguan | Perbandingan rencana dan realisasi, lalu kalibrasi kapasitas | Could | 3 |
| F15 | Tempel pesan WhatsApp | Pesan ajakan rapat, kepanitiaan, atau tugas yang ditempel diubah menjadi draf acara; pengguna memeriksa sebelum disimpan | Should | 2 |
| F16 | Baca poster dan guidebook | Gambar poster atau PDF guidebook acara dibaca AI menjadi daftar tanggal penting (jenis, tanggal, jam, tingkat keyakinan, sumber); pengguna meninjau dan memilih mana yang masuk kalender sebagai tenggat, milestone, atau acara | Must | 1 |
| F17 | Poin overwhelmed, check-in, dan nasihat | Poin 0 sampai 100 per hari dari skor beban dan check-in perasaan harian, makin tinggi makin merah; nasihat singkat berbasis templat. Karakter pet untuk energi menyusul pada Tahap 3 | Should | 1 (poin, check-in, nasihat), 3 (pet) |

### Alur pengguna dan peran AI per fitur

AI bekerja di delapan fitur saja: F2, F3 (hanya untuk screenshot), F7, F9 (Tahap 2), F10, F14, F15, dan F16. Fitur lain berjalan di mesin aturan tanpa AI. Di tiap alur, langkah bertanda **AI** dikerjakan LLM, **Mesin aturan** berjalan deterministik, dan **Pengguna** adalah keputusan atau input manusia. Hasil AI tidak pernah masuk kalender tanpa konfirmasi pengguna.

#### F1 Kalender

**Peran AI:** tidak ada.

1. **Pengguna** membuka tampilan minggu atau bulan.
2. **Pengguna** menambah atau mengubah acara: judul, waktu, kategori.
3. **Mesin aturan** menyimpan acara, lalu menjalankan deteksi bentrok dan skor beban (F4, F5) untuk hari yang terdampak.

#### F2 Input bahasa natural

**Peran AI:** mengubah kalimat menjadi acara terstruktur.

1. **Pengguna** mengetik satu kalimat, misalnya "rapat UKM Selasa dan Kamis jam 7 malam, 2 jam".
2. **AI** mengekstrak judul, hari, jam, durasi, dan pengulangan, lalu mengembalikannya sebagai data terstruktur.
3. **Mesin aturan** memvalidasi hasil dengan skema; data yang tidak lolos ditolak dan pengguna diminta mengisi manual.
4. **Pengguna** memeriksa hasil ekstraksi, mengoreksi bila perlu, lalu menyimpan sebagai draf.

#### F3 Impor jadwal

**Peran AI:** membaca screenshot KRS. Berkas .ics dibaca parser biasa tanpa AI. Pada demo cukup data contoh.

1. **Pengguna** memilih screenshot KRS atau berkas .ics dan menyetujui impor.
2. **AI** membaca mata kuliah, hari, jam, dan ruang dari screenshot (berkas .ics diurai oleh **Mesin aturan**).
3. **Pengguna** memeriksa daftar acara hasil impor dan menghapus yang salah.
4. **Mesin aturan** menyimpan acara yang disetujui, lalu menghitung ulang bentrok dan skor.

#### F4 Deteksi bentrok

**Peran AI:** tidak ada; semua bentrok dihitung mesin aturan.

1. **Pengguna** menambah atau memindahkan acara.
2. **Mesin aturan** memeriksa tiga level: bentrok keras, bentrok lunak, dan beban.
3. **Pengguna** melihat penanda bentrok pada acara dan hari yang terkait.

#### F5 Skor beban dan heatmap

**Peran AI:** tidak ada; skor dan rincian faktor dihitung mesin aturan.

1. **Mesin aturan** menghitung skor 0 sampai 100 per hari dan per minggu dari faktor R, J, M, dan Q.
2. **Pengguna** membuka heatmap dan memilih sebuah hari.
3. **Mesin aturan** menampilkan rincian faktor penyebab skor hari itu.

#### F6 Simulasi "bagaimana kalau"

**Peran AI:** tidak ada pada hitungan; AI hanya menjelaskan hasilnya lewat F7.

1. **Pengguna** menambah kegiatan baru dan statusnya menjadi draf.
2. **Mesin aturan** menghitung kalender dan heatmap sebelum dan sesudah draf, lalu menampilkannya berdampingan.
3. **Pengguna** mengonfirmasi atau membatalkan draf; hanya draf yang dikonfirmasi masuk kalender.

#### F7 Kartu keputusan

**Peran AI:** menulis penjelasan dalam bahasa yang mudah dibaca. Keputusan tetap dari mesin aturan.

1. **Mesin aturan** menentukan Aman, Bisa dengan syarat, atau Pertimbangkan ulang, beserta angka dan alternatif slot.
2. **AI** menulis alasan dari angka-angka itu tanpa menambah angka baru.
3. **Mesin aturan** memakai kalimat templat bila layanan AI gagal.
4. **Pengguna** membaca kartu, menandai skor "terlalu ketat" atau "terlalu longgar" bila perlu, lalu menerima alternatif, menyimpan draf apa adanya, atau membatalkan.

#### F8 Profil kapasitas

**Peran AI:** tidak ada.

1. **Pengguna** mengisi jam aktif per hari, jam tidur minimal, dan jeda minimal, atau memakai nilai awal.
2. **Mesin aturan** memakai nilai itu sebagai K dan batas pada seluruh perhitungan bentrok dan skor.

#### F9 Profil organisasi

**Peran AI:** Tahap 1 tanpa AI (templat). Tahap 2 memperkirakan komitmen dari teks yang ditempel.

1. **Pengguna** memilih templat organisasi, atau pada Tahap 2 menempel teks (poster, chat, deskripsi proker).
2. **AI** (Tahap 2) memperkirakan rapat rutin, fase puncak, dan rentang jam per minggu, dengan label perkiraan.
3. **Pengguna** memeriksa dan mengoreksi angka sebelum disimpan.
4. **Mesin aturan** menandai minggu yang berpotensi rawan memakai profil itu.

#### F10 Pemecahan kegiatan dan penyusunan jadwal

**Peran AI:** memecah kegiatan menjadi langkah berestimasi durasi (Tahap 1). Penempatan ke slot dilakukan mesin aturan, dihitung mundur dari tenggat.

1. **Pengguna** memasukkan tugas besar beserta tenggat, atau memilih kegiatan dari kartu keputusan (F7) atau dari tanggal penting hasil F16.
2. **AI** memecahnya menjadi langkah dengan estimasi durasi berlabel perkiraan.
3. **Pengguna** mengubah atau menghapus langkah.
4. **Mesin aturan** menempatkan langkah ke slot kosong tanpa melampaui kapasitas harian atau tenggat; bila tidak muat, app menampilkan kekurangan jam dan saran, bukan penempatan paksa.
5. **Pengguna** mengonfirmasi penempatan.

#### F11 Peringatan proaktif

**Peran AI:** tidak ada; pesan memakai kalimat templat.

1. **Mesin aturan** memeriksa tugas yang deadline-nya dalam 48 jam tetapi belum punya slot kerja.
2. **Mesin aturan** mengirim pengingat di dalam aplikasi.
3. **Pengguna** menjadwalkan slot kerja, menunda, atau mengabaikan pengingat.

#### F12 Sinkron Google Calendar

**Peran AI:** tidak ada; acara dari Google sudah terstruktur.

1. **Pengguna** menghubungkan akun Google dan menyetujui izin akses.
2. **Mesin aturan** mengimpor acara dan menandai sumbernya, lalu menghitung ulang bentrok dan skor.
3. **Pengguna** memilih apakah acara yang dikonfirmasi di aplikasi diekspor kembali ke Google Calendar.

#### F13 Peta semester

**Peran AI:** tidak ada.

1. **Pengguna** membuka tampilan semester.
2. **Mesin aturan** menyusun heatmap sepanjang semester dari kalender akademik dan fase puncak organisasi.
3. **Pengguna** memilih minggu yang rawan untuk melihat rinciannya.

#### F14 Review mingguan

**Peran AI:** menjelaskan hasil perbandingan dalam bahasa yang mudah dibaca.

1. **Pengguna** menandai kegiatan yang jadi dan yang tidak pada akhir minggu.
2. **Mesin aturan** membandingkan rencana dengan realisasi dan mengusulkan kalibrasi kapasitas.
3. **AI** menuliskan ringkasan temuan dari angka itu.
4. **Pengguna** menerima atau menolak kalibrasi.

#### F15 Tempel pesan WhatsApp

**Peran AI:** mengubah pesan ajakan menjadi draf acara.

1. **Pengguna** menempel pesan ajakan rapat, kepanitiaan, atau tugas.
2. **AI** mengekstrak acara dan menandai bagian yang tidak jelas, misalnya jam yang tidak disebut; teks pesan dianggap data, bukan perintah.
3. **Mesin aturan** memvalidasi hasil dengan skema.
4. **Pengguna** memeriksa, melengkapi, lalu menyimpan sebagai draf; alurnya lanjut ke F6 dan F7.

#### F16 Baca poster dan guidebook

**Peran AI:** membaca gambar poster atau PDF guidebook dan mengekstrak nama acara serta tanggal penting. Memasukkan tanggal ke kalender dilakukan pengguna setelah meninjau.

1. **Pengguna** mengunggah poster (gambar) atau guidebook (PDF).
2. **AI** mengekstrak nama acara, penyelenggara, dan daftar tanggal penting: jenis (pendaftaran, pengumpulan, pengumuman, final, dan sejenisnya), tanggal, jam bila ada, tingkat keyakinan, dan sumbernya (halaman atau bagian poster). Isi berkas dianggap data, bukan perintah.
3. **Mesin aturan** memvalidasi hasil dengan skema: tanggal harus valid, rentang tidak terbalik, dan tahun yang tidak disebut ditandai.
4. **Pengguna** meninjau daftar, memperbaiki, lalu memilih tanggal yang masuk kalender sebagai tenggat, milestone, atau acara berjam. Tidak ada yang tersimpan sebelum dipilih.
5. Untuk acara yang diikuti, alur lanjut ke F10 (pemecahan dan penyusunan jadwal), F6, dan F7.

#### F17 Poin overwhelmed, check-in, dan nasihat

**Peran AI:** opsional, menyesuaikan satu kalimat nasihat dengan konteks. Poin dihitung mesin aturan.

1. **App** menampilkan poin overwhelmed 0 sampai 100 per hari; makin tinggi, warna makin merah, dengan kategori dalam teks.
2. **Pengguna** mengisi check-in satu ketukan: "lega", "lumayan penuh", atau "kewalahan"; poin hari itu langsung diperbarui.
3. **App** menampilkan satu nasihat singkat sesuai kategori. Nadanya mendukung, tanpa menyalahkan, dan tidak ada hukuman bila check-in dilewatkan.
4. Bila check-in "kewalahan" tiga hari berturut-turut, app menyarankan mengurangi beban lewat F10 atau F6 dan menyebut dukungan dari orang terdekat atau layanan konseling kampus.
5. Karakter pet (Tahap 3) hanya menampilkan poin sebagai ekspresi karakter.

## Proses per peran (BPMN)

AI hanya masuk di dua titik dalam proses ketiga persona: membaca masukan menjadi acara terstruktur, dan menulis penjelasan atas hasil mesin aturan. Karena produk berbentuk SaaS tanpa admin, proses dipetakan untuk tiga persona pengguna saja.

Diagram memakai tiga jalur: Pengguna, Aplikasi (antarmuka dan mesin aturan), dan AI (LLM). Kotak biru adalah langkah AI, kotak hijau adalah mesin aturan, kotak polos adalah langkah pengguna atau antarmuka. Garis putus-putus menandai langkah Tahap 2 atau langkah yang pada demo memakai data contoh.

### Aktivis berlapis

&#91;embedded content: BPMN aktivis berlapis · 3 jalur, 1 keputusan, 1 putaran ulang\]

AI bekerja di dua titik: memperkirakan komitmen organisasi dari teks yang ditempel (Tahap 2; pada Tahap 1 pengguna memilih templat) dan menulis penjelasan kartu. Simulasi beban dan keputusan dihitung mesin aturan, dan pilihan "geser jadwal" mengulang simulasi.

### Mahasiswa dengan kerja sampingan

&#91;embedded content: BPMN mahasiswa dengan kerja sampingan · 3 jalur, 1 keputusan, 1 putaran ulang\]

AI bekerja saat membaca pesan order menjadi acara dan saat menulis penjelasan kartu. Bentrok, skor, dan simulasi dihitung mesin aturan. Untuk tugas besar, AI memecahnya menjadi langkah berestimasi durasi (Tahap 1), lalu mesin aturan menempatkannya ke slot kosong.

### Mahasiswa baru

&#91;embedded content: BPMN mahasiswa baru · 3 jalur, tanpa putaran ulang\]

Proses dimulai dari jadwal kuliah. AI membaca screenshot KRS (Tahap 2; pada demo cukup data contoh, dan berkas .ics diurai tanpa AI). Heatmap dan simulasi templat organisasi dihitung mesin aturan, lalu AI menulis penjelasan kartu sebagai bahan keputusan mendaftar.

## User stories dan kriteria penerimaan

Setiap story di bawah harus lolos kriteria penerimaannya sebelum fiturnya dianggap selesai. Angka pada kriteria adalah target awal.

| ID | Sebagai mahasiswa, saya ingin | Kriteria penerimaan |
| --- | --- | --- |
| U1 | menambah kegiatan dengan satu kalimat | Kalimat seperti "rapat BEM Kamis jam 7 malam, 2 jam" menghasilkan judul, hari, jam mulai, dan durasi yang benar; hasil ditampilkan untuk dikonfirmasi sebelum disimpan |
| U2 | diberi tahu bila kegiatan baru bentrok | Semua irisan waktu antar acara terdeteksi pada 30 kasus uji; bentrok keras tampil dengan acara yang bertabrakan disebutkan namanya |
| U3 | tahu bila jadwal tidak bentrok tetapi terlalu rapat | Jeda di bawah minimum dan acara yang melewati batas jam malam ditandai sebagai bentrok lunak |
| U4 | melihat beban setiap hari dan minggu | Heatmap menampilkan skor dan kategori (ringan, padat, overload) dalam teks, bukan hanya warna; ketuk satu hari menampilkan rincian faktor |
| U5 | mencoba menambah kegiatan tanpa menyimpannya | Draf tidak mengubah kalender asli; perbandingan sebelum dan sesudah tampil dalam kurang dari 2 detik setelah draf lengkap |
| U6 | mendapat keputusan yang beralasan | Kartu keputusan menyebut minimal satu alasan berbasis angka (misalnya "Rabu naik dari 58 ke 82") dan satu alternatif jika ada |
| U7 | menimbang dua organisasi sekaligus | Memilih dua profil organisasi menampilkan rentang jam per minggu dan minggu yang berpotensi overload |
| U8 | mengatur kapasitas sesuai diri sendiri | Mengubah jam aktif per hari mengubah skor semua hari berikutnya pada tampilan yang sama |
| U9 | mengunggah poster atau guidebook lomba dan melihat tanggal pentingnya | Pada 10 poster dan 3 guidebook uji, 90% atau lebih tanggal penting terekstrak benar; tiap tanggal tampil dengan sumber dan tingkat keyakinan; tidak ada yang masuk kalender sebelum dipilih pengguna |
| U10 | kegiatan yang saya ambil dipecah dan dijadwalkan agar tidak kewalahan | Pada 10 kasus uji, tidak ada langkah di luar kapasitas harian atau melampaui tenggat; bila tidak muat, tampil kekurangan jam dan saran, bukan penempatan paksa; kalender asli tidak berubah sebelum konfirmasi |
| U11 | melihat poin overwhelmed harian dan mendapat dukungan | Poin tampil dengan warna dan teks kategori; check-in satu ketukan memperbarui poin dalam kurang dari 1 detik; nasihat tidak menyalahkan dan tidak berisi klaim kesehatan; tiga hari kewalahan berturut-turut memunculkan saran mengurangi beban |

## Logika inti: bentrok dan skor beban

Bentrok dan skor beban dihitung oleh aturan deterministik, bukan oleh LLM, supaya hasilnya konsisten, bisa diuji, dan bisa dijelaskan kepada pengguna.

### Tiga level bentrok

| Level | Definisi | Aturan deteksi | Perlakuan |
| --- | --- | --- | --- |
| Keras | Dua acara tetap beririsan waktu | Interval mulai sampai selesai kedua acara beririsan | Ditandai merah; konfirmasi memerlukan persetujuan eksplisit |
| Lunak | Tidak beririsan, tetapi terlalu rapat atau memotong waktu istirahat | Jeda antar acara kurang dari jeda minimum (bawaan 30 menit; bila lokasi berbeda, ditambah jam transit 30 menit), atau jarak dari acara terakhir hari itu ke acara pertama hari berikutnya kurang dari jam tidur minimal ditambah 1 jam persiapan | Ditandai kuning dengan penjelasan |
| Beban | Tidak bentrok, tetapi hari atau minggu terlalu berat | Skor harian 75 atau lebih, atau minggu berstatus rawan | Ditandai pada heatmap dengan label teks |

### Skor beban harian

Skor harian S bernilai 0 sampai 100 dan dihitung dari empat faktor yang masing-masing bisa ditunjukkan kepada pengguna.

```latex
S_d = \min\left(100,\; 70\,R_d + 10\,J_d + 10\,M_d + 10\,Q_d\right)

R_d = \frac{H^{terikat}_d + H^{tugas}_d + H^{transit}_d}{K}
```

- **R**: rasio beban. Jam terikat (kuliah, rapat, acara tetap) ditambah jam tugas dan jam transit, dibagi kapasitas harian K. Nilai di atas 1 berarti melebihi kapasitas. K adalah jam aktif yang sanggup dijalani pengguna (bawaan 8 jam, bisa diubah). Jam transit pada MVP bernilai tetap 30 menit per perpindahan lokasi.
- **J**: kerapatan jeda, yaitu jumlah jeda yang kurang dari minimum dibagi 3, maksimum 1.
- **M**: nilai 1 bila ada acara yang memotong waktu istirahat (aturan bentrok lunak kedua), selain itu 0.
- **Q**: tekanan deadline, yaitu jumlah tugas ber-deadline dalam 48 jam yang belum punya slot kerja dibagi 2, maksimum 1.

Kategori: di bawah 50 ringan, 50 sampai 74 padat, 75 atau lebih overload.

### Skor mingguan

```latex
W = 0.5 \cdot \overline{S_d} + 0.5 \cdot \max_d S_d
```

Minggu berstatus rawan bila ada dua hari overload atau lebih, atau tiga hari berturut-turut berkategori padat atau overload.

### Aturan keputusan

Aturan dievaluasi berurutan dari atas; yang pertama terpenuhi menentukan keputusan.

| Keputusan | Syarat |
| --- | --- |
| Pertimbangkan ulang | Ada bentrok keras tanpa slot alternatif, atau minggu menjadi rawan akibat kegiatan baru, atau dua hari atau lebih baru masuk overload |
| Bisa dengan syarat | Ada bentrok lunak, atau satu hari baru masuk overload, atau skor mingguan naik lebih dari 5 poin. Kartu menawarkan slot alternatif bila ada |
| Aman | Selain kondisi di atas |

Kegiatan berulang milik organisasi dihitung dengan nilai tengah dari rentang durasinya, dan nilai batas atas ditampilkan sebagai catatan skenario terburuk.

Bobot 70/10/10/10, kapasitas bawaan 8 jam, ambang 50 dan 75, serta batas 5 poin adalah asumsi awal. Kalibrasi dilakukan lewat uji coba: pengguna menandai skor sebagai "terlalu ketat" atau "terlalu longgar", lalu nilai disesuaikan.

### Penyusunan jadwal (F10)

Penyusun jadwal adalah bagian mesin aturan, bukan LLM. LLM hanya memberi daftar langkah dan estimasi durasinya, yang dapat diubah pengguna sebelum penempatan.

1. Sisa jam hari d dihitung dari kapasitas: K dikurangi (H\_terikat + H\_tugas + H\_transit), di luar jam tidur dan jeda minimal.
2. Langkah ditempatkan dari yang terakhir ke yang pertama, mulai satu hari sebelum tenggat sebagai penyangga.
3. Hari dengan skor beban S\_d terendah didahulukan; satu blok kerja berdurasi 45 menit sampai 3 jam.
4. Penempatan ditolak bila membuat suatu hari berskor 75 atau lebih (overload) atau melampaui kapasitas harian.
5. Bila ada langkah yang tidak muat, app tidak memaksa: tampil kekurangan jam dan saran (geser tenggat, kurangi lingkup, atau pertimbangkan ulang lewat F7).
6. Hasil berstatus draf dan masuk kalender setelah dikonfirmasi pengguna.

Blok 45 menit sampai 3 jam dan penyangga satu hari adalah asumsi awal yang dikalibrasi lewat uji coba.

### Poin overwhelmed (F17)

Poin menambahkan perasaan pengguna di atas skor beban yang dihitung dari jadwal. Skor beban S\_d tidak berubah; poin adalah lapisan di atasnya.

- Poin hari d: P\_d = min(100, S\_d + c\_d), dengan c\_d dari check-in hari itu: lega 0, lumayan penuh +8, kewalahan +15, tanpa check-in 0.
- Kategori dan warna memakai ambang yang sama (ringan di bawah 50, padat 50 sampai 74, overload 75 ke atas); makin tinggi, makin merah, selalu disertai teks kategori.
- Nasihat: satu kalimat per kategori dari templat, misalnya bahwa banyaknya tanggung jawab tidak otomatis membawa keberhasilan dan konsistensi lebih penting. Tanpa hukuman bila check-in dilewatkan dan tanpa klaim kesehatan.
- Check-in "kewalahan" tiga hari berturut-turut memicu saran mengurangi beban dan menyebut dukungan orang terdekat atau layanan konseling kampus.
- Karakter pet (Tahap 3) hanya menampilkan P\_d dan tidak mengubah angka.

Nilai +8 dan +15 adalah asumsi awal yang dikalibrasi lewat uji coba.

## Arsitektur AI

LLM hanya menyiapkan dan menjelaskan; semua angka bentrok dan skor datang dari mesin aturan.

&#91;embedded content: alur pemrosesan · 5 langkah, 2 peran LLM\]

LLM dipanggil dua kali per kegiatan: sebelum mesin (mengubah input menjadi JSON acara) dan sesudahnya (menyusun penjelasan dari angka yang sudah dihitung). Keluaran LLM divalidasi dengan skema JSON sebelum masuk ke mesin; bila validasi gagal, pengguna diminta mengisi manual. Pembacaan poster atau PDF (F16) menambah satu panggilan per berkas.

### Tugas LLM

- Mengekstrak acara dari kalimat, screenshot KRS, atau berkas .ics, serta membaca poster dan guidebook menjadi daftar tanggal penting berlabel keyakinan dan sumber (F16).
- Memperkirakan komitmen organisasi dari teks yang ditempel pengguna (rapat rutin, fase puncak, rentang jam), dengan label perkiraan (Tahap 2).
- Memecah kegiatan menjadi langkah berestimasi durasi, berlabel perkiraan (Tahap 1).
- Menjelaskan hasil mesin dalam bahasa yang mudah dibaca, dan menyesuaikan satu kalimat nasihat dari templat dengan konteks (opsional).

### Bukan tugas LLM

- Menghitung bentrok, skor, atau poin overwhelmed, dan menempatkan langkah ke slot kosong.
- Memutuskan Aman, Bisa dengan syarat, atau Pertimbangkan ulang.
- Menyimpan atau mengubah kalender tanpa konfirmasi pengguna.

## Alur pengguna dan skenario demo

Demo berdurasi 5 menit (batas sesi pitching Hackvidia) dan mengikuti satu cerita: mahasiswa yang sudah aktif di satu himpunan ditawari UKM kedua.

1. **Awal.** Buka mode demo. Kalender sudah berisi jadwal kuliah, rapat himpunan, dan dua tugas; heatmap minggu berjalan menunjukkan hari-hari ringan sampai padat.
2. **Input.** Ketik satu kalimat, misalnya "rapat UKM Selasa dan Kamis jam 7 malam, 2 jam". App menampilkan hasil ekstraksi dan pengguna menyimpannya sebagai draf.
3. **Peringatan.** App menampilkan peringatan bertingkat: tidak ada bentrok keras, ada bentrok lunak (Kamis malam memotong waktu istirahat), dan Kamis naik dari kategori padat ke overload.
4. **Simulasi.** Heatmap sebelum dan sesudah tampil berdampingan, dengan rincian faktor penyebab skor Kamis.
5. **Profil organisasi.** Pengguna memilih templat UKM; app menampilkan rentang jam per minggu dan menandai minggu yang berpotensi rawan.
6. **Keputusan.** Kartu menampilkan "Bisa dengan syarat", alasan berbasis angka, dan satu alternatif, misalnya menggeser sesi Kamis ke Rabu.
7. **Pilihan pengguna.** Pengguna menerima alternatif, menyimpan draf apa adanya, atau membatalkannya; heatmap diperbarui sesuai pilihan.
8. **Poster.** Pengguna mengunggah poster lomba; app menampilkan daftar tanggal penting beserta sumber dan tingkat keyakinan, dan pengguna memilih tenggat pengumpulan karya untuk masuk kalender.
9. **Breakdown.** App memecah lomba itu menjadi langkah berestimasi durasi, lalu mesin aturan menempatkannya mundur dari tenggat tanpa membuat hari mana pun overload.
10. **Poin.** Pengguna mengisi check-in; poin overwhelmed dan warna hari berubah, dan app menampilkan satu nasihat singkat.

Data contoh dibuat khusus untuk demo, sehingga angka pada skenario di atas hanya ilustrasi. Siapkan respons AI tersimpan untuk langkah Input dan Keputusan sebagai cadangan bila koneksi bermasalah. Pada versi PWA, langkah Profil organisasi dilewati bila F9 tidak dibangun atau waktu 5 menit tidak cukup untuk ketiga langkah terakhir, dan demo ditutup dengan memperlihatkan aplikasi yang terpasang di layar utama ponsel serta berjalan luring.

## Model data

Delapan entitas cukup untuk MVP; kolom JSON dipakai untuk bagian yang bentuknya masih berubah. Tabel teknis, misalnya pembatasan laju pemakaian AI, ada di PTD.

| Entitas | Atribut utama | Catatan |
| --- | --- | --- |
| Pengguna | id, nama, zona\_waktu, kapasitas\_jam\_per\_hari, tidur\_min\_jam, jeda\_min\_menit | Kapasitas dan ambang bisa diubah pengguna |
| Acara | id, pengguna\_id, judul, kategori, mulai, selesai, aturan\_ulang, lokasi, status (aktif atau draf), organisasi\_id, dokumen\_id, tugas\_id, fleksibel | Acara berstatus draf tidak ikut dihitung di kalender asli |
| Tugas | id, pengguna\_id, judul, mata\_kuliah, deadline, estimasi\_jam\_min, estimasi\_jam\_maks, status | Dipakai pada Tahap 1 untuk F10; langkah yang ditempatkan menjadi acara berstatus draf |
| Organisasi | id, nama, jenis, pola\_komitmen (JSON: rapat rutin, fase puncak, jam per minggu minimum dan maksimum), sumber, tingkat\_keyakinan | Sumber: templat, teks dari pengguna, atau data komunitas |
| Simulasi | id, pengguna\_id, acara\_draf (JSON), hasil (JSON: bentrok, skor sebelum dan sesudah, keputusan), dibuat\_pada | Disimpan agar perbandingan bisa dibuka lagi |
| Snapshot beban | pengguna\_id, tanggal, skor, poin, rincian (JSON: R, J, M, Q) | Dihitung ulang saat kalender berubah |
| Dokumen | id, pengguna\_id, jenis (gambar atau PDF), nama\_acara, tanggal\_penting (JSON: jenis, tanggal, jam, keyakinan, sumber, status\_tinjauan), dibuat\_pada | Hasil F16; hanya tanggal yang dipilih pengguna menjadi acara |
| Check-in | pengguna\_id, tanggal, tingkat (lega, lumayan penuh, kewalahan) | Satu per hari; dipakai menghitung poin overwhelmed |

## Teknologi dan rancangan demo

Pilihan teknologi tidak ditetapkan di PRD. Acuan yang berlaku adalah PTD-PWA untuk versi PWA dan PTD-Mobile untuk versi Android. Bagian ini hanya memuat prinsip tingkat produk yang berlaku apa pun teknologinya.

### Rancangan khusus demo

- Sediakan mode demo dengan data contoh tanpa login, agar presentasi tidak bergantung pada pendaftaran.
- Simpan respons AI untuk skenario demo sebagai cadangan bila koneksi bermasalah.
- Jalankan mesin aturan di sisi klien (browser pada PWA, perangkat pada Android) supaya simulasi tetap instan dan tidak bergantung pada LLM.
- Simpan kunci API hanya di server.

### Tidak diperlukan untuk demo

Microservices, database vektor, fine-tuning atau model machine learning sendiri, dan server backend buatan sendiri di luar layanan terkelola. Aplikasi Android native dikerjakan terpisah sebagai tugas akhir dan bukan bagian dari demo Hacking Day. Semuanya menambah pekerjaan tanpa mengubah apa yang terlihat di demo.

## Struktur kode (versi Android)

Bagian ini hanya berlaku untuk aplikasi Android (tugas akhir). Rinciannya ada di PTD-Mobile bagian 4; struktur versi PWA diatur di PTD-PWA.

Kode sengaja dibuat ringkas agar mudah dibaca: dua modul, dengan pola MVVM satu arah. Layar mengirim aksi pengguna, ViewModel mengolahnya, lalu layar menggambar hasilnya.

| Bagian produk | Lokasi |
| --- | --- |
| Perhitungan bentrok, skor, poin, penyusunan jadwal | modul `engine` |
| Kalender, detail acara, impor jadwal | `app`, `ui/kalender` |
| Skor beban, rincian rumus, check-in | `app`, `ui/beban` |
| Input kegiatan, simulasi, kartu keputusan | `app`, `ui/tambah` |
| Tugas, pemecahan kegiatan, baca poster | `app`, `ui/tugas` |
| Profil kapasitas | `app`, `ui/profil` |
| Beranda | `app`, `ui/beranda` |
| Grup, ajakan, notifikasi ajakan | `app`, `ui/grup` |
| Onboarding, daftar, dan masuk | `app`, `ui/onboarding`, `ui/masuk` |
| Pengingat deadline | `app`, `pengingat` |
| Widget layar utama | `app`, `widget` |
| Akses data dan AI (antarmuka dan implementasi) | `app`, `data` |

Ketentuan yang menjaga prinsip produk:

- Perhitungan hanya ada di modul `engine`, terpisah dari tampilan dan dari AI.
- Layar hanya mengenal antarmuka data, sehingga data demo bisa diganti layanan nyata tanpa mengubah layar.

Keadaan per 2 Januari 2027: aplikasi Android berjalan dengan data demo dan respons AI tersimpan; login sudah dipasang (Firebase Auth), sedangkan penyimpanan data akun dan panggilan AI nyata belum.

## Kebutuhan non-fungsional, privasi, dan keamanan

Data jadwal adalah data pribadi, jadi prinsip utamanya: kirim ke layanan AI hanya yang perlu, dan semua keluaran AI diperiksa sebelum dipakai.

- **Kinerja:** perbandingan sebelum dan sesudah muncul dalam kurang dari 2 detik karena dihitung di browser; ekstraksi AI selesai dalam kurang dari 5 detik.
- **Keandalan:** bila layanan AI gagal, input manual tetap berfungsi, bentrok dan skor tetap tampil, dan penjelasan memakai kalimat templat sebagai cadangan.
- **Privasi:** isolasi data per pengguna dengan Row Level Security; ke LLM hanya dikirim data terstruktur yang diperlukan (tanpa lokasi detail); pengguna bisa menghapus seluruh datanya; impor jadwal memerlukan persetujuan eksplisit; penjelasan singkat tentang data yang disimpan tampil sebelum pengguna memasukkan jadwal pertama (27,5% responden survei khawatir soal privasi).
- **Keamanan:** kunci API hanya di server; permintaan dibatasi lajunya; teks dari poster atau chat organisasi diperlakukan sebagai data, bukan perintah (mitigasi prompt injection); keluaran LLM divalidasi dengan skema sebelum menyentuh kalender.
- **Aksesibilitas dan bahasa:** antarmuka berbahasa Indonesia; status beban memakai label teks selain warna; PWA responsif dengan ponsel sebagai tampilan utama dan laptop atau desktop untuk layar juri; kontras teks minimal 4,5:1.

* Ketersediaan luring: mode demo berjalan penuh tanpa jaringan; pada mode terautentikasi, fitur AI dinonaktifkan dengan pesan yang jelas dan kalender tetap dapat dilihat.
* Lisensi aset: pustaka, ikon, font, dan gambar berlisensi open source atau public domain, sesuai aturan Hacking Day.

## Metrik keberhasilan

Untuk prototipe, keberhasilan diukur dari ketepatan mesin dan kesan penguji; metrik pemakaian baru relevan setelah ada pengguna nyata. Semua target di bawah adalah usulan awal.

| Metrik | Definisi | Target awal |
| --- | --- | --- |
| Ketepatan deteksi bentrok | Kasus uji bentrok keras dan lunak yang terdeteksi benar (30 kasus) | 100% |
| Ketepatan ekstraksi | Kalimat uji (30 kalimat) dengan judul, hari, jam, dan durasi yang benar | 90% atau lebih |
| Kecepatan | Waktu dari kalimat dikirim sampai kartu keputusan tampil | Kurang dari 5 detik |
| Kesesuaian skor | Penguji (10 sampai 15 mahasiswa) yang menilai skor "sesuai" atau "mendekati" pada minimal 4 dari 5 skenario | 70% atau lebih |
| Pengaruh pada keputusan | Penguji yang menunda, menggeser, atau membatalkan rencana setelah melihat simulasi | Diamati dulu; target ditetapkan setelah uji pertama |
| Validasi masalah | Hasil wawancara awal tentang kesulitan menimbang kegiatan tambahan | Menjadi dasar klaim masalah pada pitch |
| Keandalan demo | Demo berjalan penuh dari awal sampai akhir pada perangkat yang akan dipakai, termasuk saat jaringan terputus | Tanpa kegagalan pada 3 gladi bersih berturut-turut |
| Ketepatan pembacaan poster | Tanggal penting (jenis dan tanggal) yang terekstrak benar dari 10 poster dan 3 guidebook uji | 90% atau lebih |
| Ketepatan penempatan jadwal | Kasus uji penempatan (10 kasus) tanpa langkah di luar kapasitas harian atau melampaui tenggat | 100% |

## Risiko dan mitigasi

Risiko terbesar bukan teknis, melainkan klaim yang berlebihan: produktivitas tidak bisa diukur langsung, sehingga skor harus diposisikan sebagai estimasi beban.

| Risiko | Dampak | Mitigasi |
| --- | --- | --- |
| Skor dianggap prediksi produktivitas | Klaim berlebihan dan kehilangan kepercayaan | Gunakan istilah "estimasi beban", tampilkan rumus dan faktor penyebab, sediakan kalibrasi oleh pengguna |
| LLM mengarang estimasi organisasi | Keputusan pengguna keliru | Tampilkan rentang dengan label "perkiraan" dan sumbernya, izinkan pengguna mengubah, validasi keluaran dengan skema |
| Data jadwal bersifat pribadi | Risiko privasi | Minimalkan data yang dikirim ke LLM, terapkan Row Level Security, sediakan hapus data |
| Input jadwal terlalu merepotkan | App tidak dipakai | Input bahasa natural, impor screenshot dan .ics, data contoh untuk demo |
| Demo gagal karena jaringan atau API | Presentasi terganggu | Respons AI tersimpan, mode demo tanpa login, mesin aturan berjalan di browser |
| Estimasi organisasi tanpa data awal | Profil organisasi kurang akurat | Templat awal dan masukan pengguna; data komunitas baru pada Tahap 3 |
| Bobot skor bersifat asumsi | Skor terasa tidak pas | Nyatakan sebagai asumsi awal, kalibrasi dari uji coba dengan penguji |
| Cakupan membengkak | MVP tidak selesai | Kunci MVP pada fitur berprioritas Must; fitur lain masuk Tahap 2 dan 3 |
| Dianggap sama dengan Google Calendar | Nilai tambah tidak terlihat | Fokuskan demo pada simulasi, peringatan bertingkat, dan kartu keputusan |
| Aturan Hacking Day: produk harus dikembangkan selama sesi, sementara proyek Android tugas akhir berjalan paralel | Nilai berkurang atau didiskualifikasi | Pisahkan repositori, nama, dan kode kedua produk; tulis PWA selama sesi 24 jam; konfirmasi materi yang boleh dibawa ke panitia pada Technical Meeting 18 Januari 2027 |
| Integrasi Firebase Auth dengan Supabase tidak selesai | Pengguna tidak bisa masuk saat demo | Batasi pengerjaan 60 menit lalu beralih ke Supabase Auth; mode demo tanpa login tetap tersedia |
| Waktu 24 jam tidak cukup untuk semua fitur Must | Demo tidak lengkap | Rencana dengan 4 titik periksa, kode dibekukan 2 jam sebelum akhir, dan fitur non-Must dipotong lebih dulu |
| Poster atau PDF dibaca salah (tanggal, tahun, rentang) | Tenggat salah masuk kalender | Layar tinjau dengan tingkat keyakinan dan sumber, tidak ada penyimpanan otomatis, tahun yang tidak disebut ditandai |
| Poin dan nasihat terasa menekan atau dianggap klaim kesehatan | Pengguna kewalahan atau kehilangan kepercayaan | Nasihat dari templat bernada mendukung, tanpa hukuman bila check-in dilewatkan, saran mengurangi beban dan dukungan orang terdekat bila kewalahan berulang |
| Cakupan Hacking Day membengkak setelah F10, F16, dan F17 masuk | Fitur Must tidak selesai dalam 24 jam | Urutan pemotongan ditetapkan di awal: F17, tombol koreksi F7, PDF panjang pada F16 |

## Roadmap

Pengerjaan dibagi tiga tahap, dan tahap berikutnya dimulai hanya bila kriteria gerbangnya terpenuhi.

&#91;embedded content: roadmap · 3 tahap, 2 gerbang\]

Tahap 1 adalah satu-satunya yang wajib selesai untuk demo. Untuk versi PWA, Tahap 1 dikerjakan dalam sesi Hacking Day 24 jam; tanggal penting Hackvidia ada di tabel berikut. Durasi Tahap 2 dan 3 mengikuti pengerjaan versi Android untuk tugas akhir.

| Tanggal | Peristiwa Hackvidia |
| --- | --- |
| 1 sampai 6 Desember 2026 | Pengumpulan karya: Lean Canvas, proposal, dan video demo (maksimal 5 menit) |
| 14 Desember 2026 sampai 8 Januari 2027 | Penilaian karya |
| 16 Januari 2027 | Seminar dan pengumuman finalis (daring) |
| 18 Januari 2027 | Technical Meeting (daring) |
| 29 sampai 31 Januari 2027 | Final Hacking Day, 24 jam, luring di area ITB |
| 31 Januari 2027 | Awarding Night |

## Pertanyaan terbuka

Hal berikut belum diputuskan dan perlu dijawab sebelum pengerjaan Tahap 1 pada versi PWA dimulai. Pilihan teknologi yang masih terbuka dicatat di PTD-PWA dan PTD-Mobile.

- [ ] Ukuran tim dan pembagian kerja: siapa mengerjakan frontend, mesin aturan, dan sisi AI selama sesi 24 jam?
- [ ] Sumber data awal untuk profil organisasi: templat buatan sendiri, teks yang ditempel pengguna, atau keduanya?
- [ ] Penyedia LLM (OpenAI atau Claude) dan anggaran pemakaian API; diputuskan paling lambat pada Technical Meeting 18 Januari 2027.
- [ ] Model multimodal untuk membaca poster dan PDF, serta batas ukuran berkas dan jumlah halaman yang diterima.
- [ ] Frekuensi check-in: setiap hari atau hanya saat poin tinggi.

### Keputusan yang sudah ditetapkan

- Nama produk Kalaras, tim Salam 3 Jari. Dua produk dari satu ide: PWA untuk Hacking Day Hackvidia dan aplikasi Android native untuk tugas akhir.
- Tahap 1 (MVP) dipakai pada kedua produk; mesin aturan menghitung, LLM hanya mengekstrak dan menjelaskan.
- Nilai awal kapasitas 8 jam per hari dan jeda minimum 30 menit berasal dari survei awal (n = 40): 82,5% responden nyaman dengan 8 jam aktif atau kurang, dan 87,5% butuh jeda 30 menit atau lebih. Tetap diuji lewat wawancara.
- Dokumen visual yang berlaku: DESIGN-PWA dan DESIGN-Web; dokumen teknis: PTD-PWA dan PTD-Mobile.

## Riwayat revisi

| Tanggal | Perubahan |
| --- | --- |
| 30 November 2026 | Versi final: cakupan dipisah per produk (PWA dan Android), bagian teknologi dipindah ke PTD, label kategori beban menjadi ringan, padat, dan overload, tanggal Hackvidia dan risiko aturan ditambahkan, keputusan yang sudah ditetapkan dipisah dari pertanyaan terbuka. |
| 6 Desember 2026 | F10 naik ke Must Tahap 1; F16 (baca poster dan guidebook) dan F17 (poin overwhelmed, check-in, nasihat) ditambahkan; aturan penyusunan jadwal dan rumus poin ditambahkan pada Logika inti; model data, risiko, dan metrik disesuaikan; nama produk Kalaras dicatat. |
| 29 Desember 2026 | Bagian Struktur kode (versi Android) ditambahkan: pembagian modul dan pola MVVM; rincian teknis di PTD-Mobile bagian 4. |
| 29 Desember 2026 | Struktur kode Android diringkas dari sebelas modul menjadi dua (`app` dan `engine`); pola MVVM tetap. |
| 2 Januari 2027 | Versi Android: bagian Tambahan versi Android (Beranda, Grup, akun, pengingat, widget, tema, aset 3D) dan keadaan tiap fitur ditambahkan; acuan desain Android dicatat; struktur kode disesuaikan. |
| 2 Januari 2027 | Tampilan Android dirombak mengikuti maskot Laras; aset 3D digantikan ilustrasi datar. Perilaku dan aturan produk tidak berubah. |
