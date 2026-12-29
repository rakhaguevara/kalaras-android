package com.example.smartcalendar.feature.tugas

import androidx.lifecycle.viewModelScope
import com.example.smartcalendar.core.mvvm.BaseViewModel
import com.example.smartcalendar.core.ui.komponen.tanggal
import com.example.smartcalendar.domain.Jam
import com.example.smartcalendar.domain.KalenderRepository
import com.example.smartcalendar.domain.Keadaan
import com.example.smartcalendar.engine.EngineConfig
import com.example.smartcalendar.engine.StatusTugas
import com.example.smartcalendar.engine.Tugas
import java.time.Instant
import java.time.LocalTime
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach

internal class TugasViewModel(private val repo: KalenderRepository, private val jam: Jam) :
    BaseViewModel<TugasUiState, TugasEvent, Nothing>(TugasUiState(jam.zona)) {

    init {
        repo.keadaan.onEach(::muat).launchIn(viewModelScope)
    }

    private fun muat(k: Keadaan) {
        val sekarang = jam.sekarang()
        val blok = k.kalender.acaraAktif.filter { it.tugasId != null }
        val belum = k.kalender.tugas.filter { it.status == StatusTugas.BELUM }.sortedBy { it.deadline }.map { t ->
            val terjadwal = blok.filter { it.tugasId == t.id }.sumOf { it.durasi.toMinutes() } / 60.0
            val dekat = t.deadline.isBefore(sekarang.plus(EngineConfig.JENDELA_DEADLINE))
            BarisTugas(t, terjadwal, tanpaSlotDekat = terjadwal == 0.0 && dekat)
        }
        ubah { it.copy(zona = k.profil.zona, belum = belum, selesai = k.kalender.tugas.filter { t -> t.status == StatusTugas.SELESAI }) }
    }

    override fun tangani(event: TugasEvent) = when (event) {
        TugasEvent.BukaForm -> ubah {
            it.copy(form = FormTugas(tanggal = jam.sekarang().tanggal(it.zona).plusDays(3), jam = LocalTime.of(23, 59)))
        }
        TugasEvent.TutupForm -> ubah { it.copy(form = null) }
        is TugasEvent.UbahJudul -> ubahForm { it.copy(judul = event.judul) }
        TugasEvent.BukaPilihTanggal -> ubahForm { it.copy(pilihTanggal = true) }
        TugasEvent.BukaPilihJam -> ubahForm { it.copy(pilihJam = true) }
        TugasEvent.TutupPemilih -> ubahForm { it.copy(pilihTanggal = false, pilihJam = false) }
        is TugasEvent.PilihTanggal -> ubahForm { it.copy(tanggal = event.tanggal, pilihTanggal = false) }
        is TugasEvent.PilihJam -> ubahForm { it.copy(jam = event.jam, pilihJam = false) }
        TugasEvent.Simpan -> simpan()
        is TugasEvent.Selesaikan -> repo.tandaiSelesai(event.id)
    }

    private fun ubahForm(perubahan: (FormTugas) -> FormTugas) = ubah { it.copy(form = it.form?.let(perubahan)) }

    private fun simpan() {
        val form = state.value.form ?: return
        if (form.judul.isBlank()) return
        val tenggat: Instant = form.tanggal.atTime(form.jam).atZone(state.value.zona).toInstant()
        ubah { it.copy(form = null) }
        repo.simpanTugas(listOf(Tugas(repo.idBaru("tugas"), form.judul.trim(), tenggat)))
    }
}
