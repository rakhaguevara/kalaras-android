# Arsitektur aplikasi: multi-modul, MVVM satu arah

## Modul

| Modul | Isi | Boleh bergantung pada |
|---|---|---|
| `:app` | Activity, navigasi, rangka layar (bilah atas/bawah, snackbar), perakitan Koin | semua modul |
| `:feature:<nama>` | Satu layar/fitur: View, ViewModel, contract, modul Koin | `:domain`, `:engine`, `:core:ui`, `:core:mvvm` |
| `:domain` | Antarmuka `KalenderRepository`, `LayananAi`, `Jam`, model | `:engine` |
| `:data` | Implementasi `:domain` (saat ini data demo dan AI tersimpan) | `:domain` |
| `:engine` | Mesin aturan, Kotlin murni | tidak ada |
| `:core:ui` | Tema, komponen bersama, format teks | `:engine` |
| `:core:mvvm` | `BaseViewModel`, `LogMvvm`, `KumpulkanEfek` | tidak ada |
| `:core:testing` | Lingkungan demo dan dispatcher untuk uji ViewModel | `:data` |

- Fitur tidak boleh bergantung pada fitur lain. Perpindahan antar-fitur lewat callback di `XxxRoute`, disambung di `app/.../navigasi/KerangkaAplikasi.kt`.
- Fitur tidak boleh bergantung pada `:data` (kecuali lewat `:core:testing` untuk uji).
- Yang publik dari sebuah fitur hanya `XxxRoute` dan `xxxModule`; sisanya `internal`.
- Konfigurasi modul ada di `build-logic` (`kalaras.jvm.library`, `kalaras.android.library`, `kalaras.android.feature`).

## Alur data

```
View --event--> ViewModel --> KalenderRepository / LayananAi / :engine
View <--state-- ViewModel <-- keadaan (StateFlow)
View <--efek--- ViewModel      (sekali saja: tutup layar, buka pemilih berkas)
```

## Isi satu fitur

- `XxxContract.kt`: `XxxUiState` (semua yang digambar), `XxxEvent` (semua aksi pengguna), `XxxEfek` (bila ada).
- `XxxViewModel.kt`: turunan `BaseViewModel`; semua event masuk lewat `tangani`.
- `XxxScreen.kt`: `XxxRoute` mengambil ViewModel dari Koin dan menangani efek; `XxxScreen(state, onEvent)` tidak tahu ViewModel. Bagian layar yang besar dipecah ke composable dan berkas sendiri.
- `XxxModule.kt`: modul Koin fitur, didaftarkan di `app/.../di/AppModules.kt`.

Fitur: `kalender`, `beban`, `tambah`, `tugas` (daftar, `Pecah`, `BacaDokumen`), `profil`.

## Menambah fitur

1. Buat `feature/<nama>/build.gradle.kts` dengan `plugins { id("kalaras.android.feature") }`.
2. Daftarkan di `settings.gradle.kts`, di `app/build.gradle.kts`, dan di task `periksa` (`build.gradle.kts`).
3. Buat contract, ViewModel, screen, dan modul Koin; sambungkan rute di `:app`.

Aturan:

- Composable tidak memanggil repository, layanan AI, atau engine untuk mengubah data.
- State layar ada di `UiState`. `remember` hanya untuk state bawaan komponen (scroll, date picker, sheet).
- ViewModel bergantung pada antarmuka (`KalenderRepository`, `LayananAi`, `Jam`), bukan implementasinya.
- Versi dependensi hanya di `gradle/libs.versions.toml`.

## Debugging

1. Buka Logcat dengan filter `tag:MVVM` (atau `adb logcat -s MVVM`). Tiap aksi mencetak `event`, lalu `state` hasilnya, dan `efek`. Log hanya aktif di build debug; baris panjang dipotong.
2. Tampilan salah, tetapi state di log benar: periksa composable.
3. State salah: pasang breakpoint di `tangani` pada ViewModel layar itu.
4. Angka salah (bentrok, skor, poin, jadwal): periksa `:engine` dan jalankan `./gradlew :engine:test`.
5. Alur layar bisa diuji tanpa emulator: `feature/<nama>/src/test/.../XxxViewModelTest.kt`.

`./gradlew periksa` menjalankan semua uji dan membangun APK debug.
