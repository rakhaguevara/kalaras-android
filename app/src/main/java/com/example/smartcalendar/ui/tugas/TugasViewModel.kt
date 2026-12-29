package com.example.smartcalendar.ui.tugas

import androidx.lifecycle.viewModelScope
import com.example.smartcalendar.data.Jam
import com.example.smartcalendar.data.KalenderRepository
import com.example.smartcalendar.data.Keadaan
import com.example.smartcalendar.engine.EngineConfig
import com.example.smartcalendar.engine.StatusTugas
import com.example.smartcalendar.engine.Tugas
import com.example.smartcalendar.mvvm.BaseViewModel
import com.example.smartcalendar.ui.komponen.tanggal
import java.time.Instant
import java.time.LocalTime
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach

internal class TugasViewModel(private val repo: KalenderRepository, private val jam: Jam) :
    BaseViewModel<TugasUiState, TugasEvent, Nothing>(TugasUiState(jam.zona)) {

    init {
        repo.keadaan.onEach(::muat).launchIn(viewModelScope)
    }

    private fun muat(keadaan: Keadaan) {
        val sekarang = jam.sekarang()
        val blok = keadaan.kalender.acaraAktif.filter { it.tugasId != null }
        val belum = keadaan.kalender.tugas.filter {
            it.status == StatusTugas.BELUM
        }.sortedBy { it.deadline }.map { tugas ->
            val terjadwal = blok.filter { it.tugasId == tugas.id }.sumOf { it.durasi.toMinutes() } / 60.0
            val dekat = tugas.deadline.isBefore(sekarang.plus(EngineConfig.JENDELA_DEADLINE))
            BarisTugas(tugas, terjadwal, tanpaSlotDekat = terjadwal == 0.0 && dekat)
        }
        ubah {
            it.copy(
                zona = keadaan.profil.zona,
                belum = belum,
                selesai = keadaan.kalender.tugas.filter { tugas ->
                    tugas.status ==
                        StatusTugas.SELESAI
                },
            )
        }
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
