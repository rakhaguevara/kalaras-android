package com.example.smartcalendar.ui.tugas

import com.example.smartcalendar.engine.Acara
import com.example.smartcalendar.engine.HasilPenyusunan
import com.example.smartcalendar.engine.LangkahTugas
import com.example.smartcalendar.engine.Prioritas
import com.example.smartcalendar.engine.Tugas
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId

/** One work block on the timeline of the chosen day. */
internal data class BlokTugas(val acara: Acara, val tugas: Tugas, val terlewat: Boolean)

/** A task without work time ahead; [terlewat] when its last block ended unfinished. */
internal data class TugasMenunggu(val tugas: Tugas, val terlewat: Boolean)

/** The add or edit sheet; null in the state means it is closed. */
internal data class FormTugas(
    /** Null for a new task. */
    val id: String? = null,
    val tanggal: LocalDate,
    val jam: LocalTime,
    val judul: String = "",
    val mataKuliah: String = "",
    val prioritas: Prioritas = Prioritas.SEDANG,
    /** Zero means the user gave no estimate. */
    val estimasiJam: Double = 0.0,
    val langkah: List<LangkahTugas> = emptyList(),
    val langkahBaru: String = "",
    val pilihTanggal: Boolean = false,
    val pilihJam: Boolean = false,
)

/** "Carikan waktu kosong": the user sets the hours, the engine proposes, the user accepts. */
internal data class CariWaktu(val tugas: Tugas, val jam: Double, val hasil: HasilPenyusunan?)

internal data class TugasUiState(
    val zona: ZoneId,
    val sekarang: Instant,
    val hariIni: LocalDate,
    val dipilih: LocalDate,
    val blok: List<BlokTugas> = emptyList(),
    val menunggu: List<TugasMenunggu> = emptyList(),
    val selesai: List<Tugas> = emptyList(),
    val adaTugas: Boolean = true,
    /** Task id whose card is open. */
    val terbuka: String? = null,
    val form: FormTugas? = null,
    val cari: CariWaktu? = null,
)

internal sealed interface TugasEvent {
    data class PilihHari(val tanggal: LocalDate) : TugasEvent

    /** -1 previous week, +1 next week. */
    data class GeserMinggu(val arah: Int) : TugasEvent
    data class BukaKartu(val id: String) : TugasEvent

    /** From a sticky note: goes to the day of the task's next block and opens its card. */
    data class TujuTugas(val id: String) : TugasEvent
    data class Centang(val tugasId: String, val langkahId: String) : TugasEvent

    /** For a task without steps. */
    data class TandaiSelesai(val id: String, val selesai: Boolean) : TugasEvent
    data class Hapus(val id: String) : TugasEvent

    /** Null opens an empty form. */
    data class BukaForm(val id: String? = null) : TugasEvent
    data object TutupForm : TugasEvent
    data class UbahForm(val perubahan: (FormTugas) -> FormTugas) : TugasEvent
    data object TambahLangkah : TugasEvent
    data object Simpan : TugasEvent

    data class BukaCari(val id: String) : TugasEvent
    data class UbahJamCari(val selisih: Double) : TugasEvent
    data object PakaiWaktu : TugasEvent
    data object TutupCari : TugasEvent
    data object Urungkan : TugasEvent
}

internal sealed interface TugasEfek {
    /** Shown with "Urungkan", which comes back as [TugasEvent.Urungkan]. */
    data class Pesan(val teks: String) : TugasEfek
}
