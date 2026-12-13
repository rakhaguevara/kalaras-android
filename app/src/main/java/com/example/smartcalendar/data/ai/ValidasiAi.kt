package com.example.smartcalendar.data.ai

import com.example.smartcalendar.engine.Acara
import com.example.smartcalendar.engine.Alasan
import com.example.smartcalendar.engine.AturanUlang
import com.example.smartcalendar.engine.HasilSimulasi
import com.example.smartcalendar.engine.KategoriAcara
import com.example.smartcalendar.engine.Langkah
import com.example.smartcalendar.engine.Penjelasan
import com.example.smartcalendar.engine.StatusAcara
import com.example.smartcalendar.engine.langkahGenerik
import com.example.smartcalendar.engine.penjelasanTemplat
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.OffsetDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter

/**
 * Client-side re-validation of LLM output (PTD-Mobile 8.1). The server validates too; this layer
 * makes sure nothing unchecked reaches the engine or the calendar, and falls back when needed.
 */

// extract-event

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
) {
    /** A draft acara once every required field is filled; still status DRAF. */
    fun keAcara(id: String): Acara? {
        val m = mulai ?: return null
        val s = selesai ?: return null
        if (judul == null || kategori == null || !s.isAfter(m)) return null
        return Acara(id, judul, kategori, m, s, lokasi, StatusAcara.DRAF, aturanUlang)
    }
}

private const val MAKS_ACARA_EKSTRAKSI = 20

fun validasiExtractEvent(r: ExtractEventResponse): List<DrafEkstraksi> =
    r.acara.take(MAKS_ACARA_EKSTRAKSI).map { a ->
        val konfirmasi = r.perluKonfirmasi.map { it.trim() }.filter { it.isNotEmpty() }.toMutableSet()
        fun <T> T?.wajib(bidang: String): T? = also { if (it == null) konfirmasi += bidang }

        val judul = a.judul?.trim()?.takeIf { it.isNotEmpty() }.wajib("judul")
        val kategori = a.kategori
            ?.let { k -> KategoriAcara.entries.firstOrNull { it.name.equals(k.trim(), ignoreCase = true) } }
            .wajib("kategori")
        val mulai = a.mulai?.let(::parseWaktu).wajib("mulai")
        var selesai = a.selesai?.let(::parseWaktu).wajib("selesai")
        if (mulai != null && selesai != null && !selesai.isAfter(mulai)) {
            selesai = null
            konfirmasi += "selesai"
        }
        // A missing rule means a one-off event; an unreadable one needs the user.
        val ulang = a.aturanUlang?.let { AturanUlang.parse(it).wajib("aturan_ulang") }
        DrafEkstraksi(
            judul = judul,
            kategori = kategori,
            mulai = mulai,
            selesai = selesai,
            aturanUlang = ulang,
            lokasi = a.lokasi?.trim()?.takeIf { it.isNotEmpty() },
            keyakinan = (a.keyakinan ?: 0.0).coerceIn(0.0, 1.0),
            catatan = a.catatan,
            perluKonfirmasi = konfirmasi,
        )
    }

private fun parseWaktu(s: String): Instant? = runCatching { OffsetDateTime.parse(s.trim()).toInstant() }.getOrNull()

// breakdown-activity

sealed interface HasilValidasi<out T> {
    data class Sah<T>(val nilai: T) : HasilValidasi<T>
    data class Tolak(val alasan: String) : HasilValidasi<Nothing>
}

private val JUMLAH_LANGKAH = 2..12

/** Steps sorted and renumbered 1..n. Anything off-contract is rejected so the caller uses [langkahCadangan]. */
fun validasiBreakdown(r: BreakdownResponse): HasilValidasi<List<LangkahDto>> {
    if (r.langkah.size !in JUMLAH_LANGKAH) return HasilValidasi.Tolak("Jumlah langkah ${r.langkah.size} di luar 2 sampai 12")
    for (l in r.langkah) {
        if (l.judul.isBlank()) return HasilValidasi.Tolak("Ada langkah tanpa judul")
        if (!(l.estimasiJamMin > 0) || !l.estimasiJamMaks.isFinite()) return HasilValidasi.Tolak("Estimasi tidak valid: ${l.judul}")
        if (l.estimasiJamMin > l.estimasiJamMaks) return HasilValidasi.Tolak("Estimasi minimum melebihi maksimum: ${l.judul}")
    }
    return HasilValidasi.Sah(
        r.langkah.sortedBy { it.urutan }.mapIndexed { i, l -> l.copy(urutan = i + 1, judul = l.judul.trim()) },
    )
}

fun LangkahDto.keLangkah(id: String): Langkah =
    Langkah.dariEstimasi(id, urutan, judul, estimasiJamMin, estimasiJamMaks)

/** Deterministic fallback when the AI fails (PTD-Mobile 8.7). */
fun langkahCadangan(): List<Langkah> = langkahGenerik()

// read-document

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

private const val MAKS_TANGGAL_PENTING = 30

fun validasiReadDocument(r: ReadDocumentResponse): HasilBacaDokumen {
    var dibuang = 0
    val tanggal = r.tanggalPenting.mapNotNull { t ->
        val hasil = tanggalPenting(t)
        if (hasil == null) dibuang++
        hasil
    }
    return HasilBacaDokumen(
        namaAcara = r.acara.nama?.trim()?.takeIf { it.isNotEmpty() },
        penyelenggara = r.acara.penyelenggara?.trim()?.takeIf { it.isNotEmpty() },
        tanggal = tanggal.take(MAKS_TANGGAL_PENTING),
        dibuang = dibuang + (tanggal.size - MAKS_TANGGAL_PENTING).coerceAtLeast(0),
        perluKonfirmasi = r.perluKonfirmasi,
    )
}

private fun tanggalPenting(t: TanggalPentingDto): TanggalPenting? {
    val sumber = t.sumber?.trim()?.takeIf { it.isNotEmpty() } ?: return null
    val keyakinan = t.keyakinan?.takeIf { it.isFinite() }?.coerceIn(0.0, 1.0) ?: return null
    val jenis = JenisTanggal.entries.firstOrNull { it.name.equals(t.jenis?.trim(), ignoreCase = true) } ?: JenisTanggal.LAINNYA
    val judul = t.judul?.trim()?.takeIf { it.isNotEmpty() } ?: return null

    val mulai = t.mulai?.let { parseTanggal(it) ?: return null }
    val selesai = t.selesai?.let { parseTanggal(it) ?: return null } ?: mulai
    if (mulai != null && selesai != null && selesai.isBefore(mulai)) return null
    if (mulai == null && selesai != null) return null

    val jam = t.jam?.let { j -> runCatching { LocalTime.parse(j.trim().replace('.', ':')) }.getOrNull() }
    val jamTidakTerbaca = t.jam != null && jam == null
    return TanggalPenting(jenis, judul, mulai, selesai, jam, keyakinan, sumber, perluKonfirmasi = mulai == null || jamTidakTerbaca)
}

private fun parseTanggal(s: String): LocalDate? = runCatching { LocalDate.parse(s.trim()) }.getOrNull()

// explain-result

/** Engine result to the explain-result request: only codes and numbers the engine produced. */
fun permintaanPenjelasan(hasil: HasilSimulasi, zona: ZoneId): ExplainResultRequest {
    val iso = DateTimeFormatter.ISO_OFFSET_DATE_TIME
    fun waktu(i: Instant) = i.atZone(zona).toOffsetDateTime().format(iso)
    val alasan = hasil.alasan.map { a ->
        buildJsonObject {
            put("kode", a.kode)
            when (a) {
                is Alasan.BentrokKeras -> {
                    put("tanggal", a.tanggal.toString())
                    put("judul_draf", a.judulDraf)
                    put("judul_lain", a.judulLain)
                    put("mulai_lain", waktu(a.mulaiLain))
                    put("selesai_lain", waktu(a.selesaiLain))
                }
                is Alasan.JedaKurang -> {
                    put("tanggal", a.tanggal.toString())
                    put("jeda_menit", a.jedaMenit)
                    put("minimum_menit", a.minimumMenit)
                }
                is Alasan.IstirahatTerpotong -> {
                    put("tanggal", a.tanggal.toString())
                    put("jarak_menit", a.jarakMenit)
                    put("minimum_menit", a.minimumMenit)
                }
                is Alasan.HariBaruOverload -> {
                    put("tanggal", a.tanggal.toString())
                    put("dari", a.dari)
                    put("ke", a.ke)
                }
                is Alasan.SkorHari -> {
                    put("tanggal", a.tanggal.toString())
                    put("dari", a.dari)
                    put("ke", a.ke)
                }
                is Alasan.MingguMenjadiRawan -> { put("dari", a.dari); put("ke", a.ke) }
                is Alasan.SkorMingguanNaik -> { put("dari", a.dari); put("ke", a.ke) }
                is Alasan.SkorMingguan -> { put("dari", a.dari); put("ke", a.ke) }
            }
        }
    }
    return ExplainResultRequest(
        keputusan = hasil.keputusan.name.lowercase(),
        alasan = alasan,
        slotAlternatif = hasil.slotAlternatif.map { SlotDto(waktu(it.mulai), waktu(it.selesai)) },
    )
}

private val ANGKA = Regex("\\d+")

private fun angkaDalam(teks: String): Set<Long> =
    ANGKA.findAll(teks).mapNotNull { it.value.toLongOrNull() }.toSet()

/**
 * Numbers the explanation may use: every number in the request, plus minute values written as
 * hours with one decimal (450 menit -> "7,5 jam").
 */
private fun angkaDiizinkan(req: ExplainResultRequest): Set<Long> {
    val dasar = angkaDalam(JsonAi.encodeToString(ExplainResultRequest.serializer(), req))
    val menit = req.alasan.flatMap { o: JsonObject ->
        o.filterKeys { it.endsWith("_menit") }.values.mapNotNull { it.toString().toLongOrNull() }
    }
    val jam = menit.flatMap { m -> listOf(m / 60, (m % 60) * 10 / 60) }
    return dasar + jam
}

/** False when the text is empty or contains a number the engine did not produce (PTD-Mobile 8.4). */
fun validasiPenjelasan(resp: ExplainResultResponse, req: ExplainResultRequest): Boolean {
    if (resp.ringkasan.isBlank()) return false
    val diizinkan = angkaDiizinkan(req)
    return (listOf(resp.ringkasan) + resp.langkahSaran).all { angkaDalam(it).all { n -> n in diizinkan } }
}

/** AI text when it passes validation; the deterministic template otherwise. */
fun pilihPenjelasan(resp: ExplainResultResponse?, hasil: HasilSimulasi, zona: ZoneId): Penjelasan {
    if (resp != null && validasiPenjelasan(resp, permintaanPenjelasan(hasil, zona))) {
        return Penjelasan(resp.ringkasan.trim(), resp.langkahSaran.map { it.trim() }.filter { it.isNotEmpty() })
    }
    return penjelasanTemplat(hasil, zona)
}
