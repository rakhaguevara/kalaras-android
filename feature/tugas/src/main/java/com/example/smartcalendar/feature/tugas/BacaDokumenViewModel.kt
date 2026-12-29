package com.example.smartcalendar.feature.tugas

import androidx.lifecycle.viewModelScope
import com.example.smartcalendar.core.mvvm.BaseViewModel
import com.example.smartcalendar.domain.Jam
import com.example.smartcalendar.domain.KalenderRepository
import com.example.smartcalendar.domain.ai.LayananAi
import com.example.smartcalendar.domain.ai.TanggalPenting
import com.example.smartcalendar.engine.Tugas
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
                if (hasil == null || hasil.tanggal.isEmpty()) it.copy(tahap = TahapBaca.GAGAL)
                else it.copy(tahap = TahapBaca.TINJAU, hasil = hasil, dipilih = emptySet(), tanggalIsian = emptyMap())
            }
        }
    }

    private fun pilih(i: Int) = ubah { u ->
        if (!u.bisaDipilih(i)) u else u.copy(dipilih = if (i in u.dipilih) u.dipilih - i else u.dipilih + i)
    }

    private fun isiTanggal(i: Int, tgl: LocalDate) = ubah {
        it.copy(tanggalIsian = it.tanggalIsian + (i to tgl), dipilih = it.dipilih + i, mengisiTanggal = null)
    }

    private fun masukkan() {
        val u = state.value
        val hasil = u.hasil ?: return
        if (u.tersimpan) return
        val tugas = u.dipilih.sorted().mapNotNull { i ->
            val t = hasil.tanggal[i]
            val tgl = u.tanggalAkhir(i) ?: return@mapNotNull null
            Tugas(
                id = repo.idBaru("tenggat"),
                judul = judulTenggat(t, hasil.namaAcara),
                deadline = tgl.atTime(t.jam ?: AKHIR_HARI).atZone(jam.zona).toInstant(),
            )
        }
        if (tugas.isEmpty()) return
        repo.simpanTugas(tugas)
        ubah { it.copy(tersimpan = true) }
        kirim(BacaEfek.Selesai("${tugas.size} tanggal masuk sebagai tenggat."))
    }

    private fun judulTenggat(t: TanggalPenting, acara: String?) = if (acara == null) t.judul else "${t.judul} · $acara"

    private companion object {
        val AKHIR_HARI: LocalTime = LocalTime.of(23, 59)
    }
}
