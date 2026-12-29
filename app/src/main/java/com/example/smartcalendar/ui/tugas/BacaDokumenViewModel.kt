package com.example.smartcalendar.ui.tugas

import androidx.lifecycle.viewModelScope
import com.example.smartcalendar.data.Jam
import com.example.smartcalendar.data.KalenderRepository
import com.example.smartcalendar.data.ai.LayananAi
import com.example.smartcalendar.data.ai.TanggalPenting
import com.example.smartcalendar.engine.Tugas
import com.example.smartcalendar.mvvm.BaseViewModel
import java.time.LocalDate
import java.time.LocalTime
import kotlinx.coroutines.launch

/** F16: poster or guidebook to important dates. The user reviews and picks; picked dates become deadlines. */
internal class BacaDokumenViewModel(
    private val repo: KalenderRepository,
    private val ai: LayananAi,
    private val jam: Jam,
) : BaseViewModel<BacaUiState, BacaEvent, BacaEfek>(
    BacaUiState(modeDemo = ai.modeDemo, zona = jam.zona, hariIni = jam.hariIni()),
) {
    override fun tangani(event: BacaEvent) = when (event) {
        BacaEvent.BacaContoh -> bacaContoh()
        is BacaEvent.Pilih -> pilih(event.indeks)
        is BacaEvent.BukaPilihTanggal -> ubah { it.copy(mengisiTanggal = event.indeks) }
        BacaEvent.TutupPilihTanggal -> ubah { it.copy(mengisiTanggal = null) }
        is BacaEvent.IsiTanggal -> isiTanggal(event.indeks, event.tanggal)
        BacaEvent.Masukkan -> masukkan()
    }

    private fun bacaContoh() {
        ubah { it.copy(tahap = TahapBaca.MEMBACA) }
        viewModelScope.launch {
            val hasil = ai.bacaPosterContoh()
            ubah {
                if (hasil == null || hasil.tanggal.isEmpty()) {
                    it.copy(tahap = TahapBaca.GAGAL)
                } else {
                    it.copy(tahap = TahapBaca.TINJAU, hasil = hasil, dipilih = emptySet(), tanggalIsian = emptyMap())
                }
            }
        }
    }

    private fun pilih(indeks: Int) = ubah { ui ->
        if (!ui.bisaDipilih(indeks)) {
            ui
        } else {
            ui.copy(
                dipilih = if (indeks in
                    ui.dipilih
                ) {
                    ui.dipilih - indeks
                } else {
                    ui.dipilih + indeks
                },
            )
        }
    }

    private fun isiTanggal(indeks: Int, tgl: LocalDate) = ubah {
        it.copy(tanggalIsian = it.tanggalIsian + (indeks to tgl), dipilih = it.dipilih + indeks, mengisiTanggal = null)
    }

    private fun masukkan() {
        val ui = state.value
        val hasil = ui.hasil ?: return
        if (ui.tersimpan) return
        val tugas = ui.dipilih.sorted().mapNotNull { indeks ->
            val penting = hasil.tanggal[indeks]
            val tgl = ui.tanggalAkhir(indeks) ?: return@mapNotNull null
            Tugas(
                id = repo.idBaru("tenggat"),
                judul = judulTenggat(penting, hasil.namaAcara),
                deadline = tgl.atTime(penting.jam ?: AKHIR_HARI).atZone(jam.zona).toInstant(),
            )
        }
        if (tugas.isEmpty()) return
        repo.simpanTugas(tugas)
        ubah { it.copy(tersimpan = true) }
        kirim(BacaEfek.Selesai("${tugas.size} tanggal masuk sebagai tenggat."))
    }

    private fun judulTenggat(penting: TanggalPenting, acara: String?) = if (acara ==
        null
    ) {
        penting.judul
    } else {
        "${penting.judul} · $acara"
    }

    private companion object {
        val AKHIR_HARI: LocalTime = LocalTime.of(23, 59)
    }
}
