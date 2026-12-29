package com.example.smartcalendar.domain.ai

import com.example.smartcalendar.engine.AturanUlang
import com.example.smartcalendar.engine.KategoriAcara
import com.example.smartcalendar.engine.Langkah
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime

/** An extracted event awaiting the user's check. Unclear fields are null and listed in [perluKonfirmasi]. */
data class DrafEkstraksi(
    val judul: String?,
    val kategori: KategoriAcara?,
    val mulai: Instant?,
    val selesai: Instant?,
    val aturanUlang: AturanUlang?,
    val lokasi: String?,
    val keyakinan: Double,
    val catatan: String?,
    val perluKonfirmasi: Set<String>,
)

/** One step of a broken-down activity, with the AI's estimate range in hours. */
data class LangkahAi(val urutan: Int, val judul: String, val estimasiJamMin: Double, val estimasiJamMaks: Double) {
    fun keLangkah(id: String): Langkah = Langkah.dariEstimasi(id, urutan, judul, estimasiJamMin, estimasiJamMaks)
}

data class PecahanKegiatan(val langkah: List<LangkahAi>, val catatan: String?)

enum class JenisTanggal { PENDAFTARAN, PENGUMUMAN, PENGUMPULAN, TECHNICAL_MEETING, FINAL, LAINNYA }

data class TanggalPenting(
    val jenis: JenisTanggal,
    val judul: String,
    /** Null when the document does not state it (e.g. the year is missing); the user fills it in. */
    val mulai: LocalDate?,
    val selesai: LocalDate?,
    val jam: LocalTime?,
    val keyakinan: Double,
    val sumber: String,
    val perluKonfirmasi: Boolean,
)

data class HasilBacaDokumen(
    val namaAcara: String?,
    val penyelenggara: String?,
    val tanggal: List<TanggalPenting>,
    /** Items dropped for an invalid date, reversed range, or missing source or confidence. */
    val dibuang: Int,
    val perluKonfirmasi: List<String>,
)
