package com.example.smartcalendar.feature.tugas

import com.example.smartcalendar.engine.Tugas
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId

internal data class BarisTugas(val tugas: Tugas, val jamTerjadwal: Double, val tanpaSlotDekat: Boolean)

/** The "Tambah tugas" dialog; null in the state means it is closed. */
internal data class FormTugas(
    val tanggal: LocalDate,
    val jam: LocalTime,
    val judul: String = "",
    val pilihTanggal: Boolean = false,
    val pilihJam: Boolean = false,
)

internal data class TugasUiState(
    val zona: ZoneId,
    val belum: List<BarisTugas> = emptyList(),
    val selesai: List<Tugas> = emptyList(),
    val form: FormTugas? = null,
)

internal sealed interface TugasEvent {
    data object BukaForm : TugasEvent
    data object TutupForm : TugasEvent
    data class UbahJudul(val judul: String) : TugasEvent
    data object BukaPilihTanggal : TugasEvent
    data object BukaPilihJam : TugasEvent
    data object TutupPemilih : TugasEvent
    data class PilihTanggal(val tanggal: LocalDate) : TugasEvent
    data class PilihJam(val jam: LocalTime) : TugasEvent
    data object Simpan : TugasEvent
    data class Selesaikan(val id: String) : TugasEvent
}
