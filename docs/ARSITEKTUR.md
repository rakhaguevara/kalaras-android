# Cara membaca kode Kalaras

## Peta

Hanya ada dua modul.

```
engine/    hitungan: bentrok, skor, poin, penyusunan jadwal (Kotlin murni)
app/       aplikasinya
  ui/        satu folder per layar: onboarding, masuk, beranda, kalender, beban, tambah, tugas, grup, profil
    komponen/  komponen dan format yang dipakai bersama
    theme/     warna, tipografi, bentuk
  data/      sumber data: repository, AI, jam, data demo
  mvvm/      BaseViewModel, dasar semua layar
  pengingat/ notifikasi deadline dan pekerja latar (WorkManager)
  widget/    widget layar utama (Glance)
  di/        Modul.kt, tempat semua objek dirakit
aset3d/     model 3D dan skrip pembuat PNG (node aset3d/buat.mjs), di luar build Gradle
```

Di disk, isi `app/` ada di `app/src/main/java/com/example/smartcalendar/`.

## MVVM di proyek ini

```
Screen --event--> ViewModel --> Repository / LayananAi / engine
Screen <--state-- ViewModel
Screen <--efek--- ViewModel   (sekali saja: tutup layar, buka pemilih berkas)
```

| Berkas | Peran | Isi |
|---|---|---|
| `XxxContract.kt` | kamus layar | `XxxUiState` (yang digambar), `XxxEvent` (aksi pengguna), `XxxEfek` |
| `XxxViewModel.kt` | otak layar | menerima event di `tangani`, menyusun state |
| `XxxScreen.kt` | tampilan | menggambar state dan mengirim event |
| berkas lain | potongan tampilan | kartu, sheet, dan tahap milik layar itu |

## Urutan membaca

Mulai dari layar terkecil, profil:

1. `ui/profil/ProfilContract.kt`: apa yang tampil dan apa yang bisa ditekan.
2. `ui/profil/ProfilViewModel.kt`: apa yang terjadi saat ditekan.
3. `ui/profil/ProfilScreen.kt`: bagaimana digambar.
4. `data/KalenderRepository.kt`: dari mana datanya.
5. `di/Modul.kt`: bagaimana semuanya disambung.
6. `ui/KerangkaAplikasi.kt`: navigasi antarlayar; bilah bawahnya di `ui/BilahNavigasi.kt`.

Setelah itu baca `tambah`, fitur inti aplikasi: kalimat, draf, hitung dampak (`engine/Simulasi.kt`), lalu kartu keputusan.

## Aturan

- Screen tidak memanggil repository, AI, atau engine untuk mengubah data.
- ViewModel bergantung pada antarmuka (`KalenderRepository`, `LayananAi`, `Jam`), bukan implementasinya.
- Satu layar tidak mengimpor layar lain; perpindahan diatur di `KerangkaAplikasi.kt`.
- `engine` tidak mengimpor Android, Compose, atau supabase-kt.
- Menambah layar: buat folder di `ui/`, daftarkan ViewModel di `di/Modul.kt`, tambahkan rute di `ui/KerangkaAplikasi.kt`.

## Melacak galat

- Logcat dengan filter `tag:MVVM` menampilkan tiap event, state hasilnya, dan efek (build debug).
- State benar tetapi tampilan salah: periksa Screen. State salah: periksa `tangani`. Angka salah: periksa `engine`.
- `./gradlew periksa` menjalankan semua uji dan membangun APK debug.
