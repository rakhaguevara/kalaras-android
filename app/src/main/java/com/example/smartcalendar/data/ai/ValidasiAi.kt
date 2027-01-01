package com.example.smartcalendar.data.ai

import com.example.smartcalendar.engine.Alasan
import com.example.smartcalendar.engine.AturanUlang
import com.example.smartcalendar.engine.HasilSimulasi
import com.example.smartcalendar.engine.KategoriAcara
import com.example.smartcalendar.engine.Penjelasan
import com.example.smartcalendar.engine.penjelasanTemplat
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.OffsetDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

/**
 * Client-side re-validation of LLM output (PTD-Mobile 8.1). The server validates too; this layer
 * makes sure nothing unchecked reaches the engine or the calendar, and falls back when needed.
 */

// extract-event

private const val MAKS_ACARA_EKSTRAKSI = 20

fun validasiExtractEvent(respons: ExtractEventResponse): List<DrafEkstraksi> =
    respons.acara.take(MAKS_ACARA_EKSTRAKSI).map { item ->
        val konfirmasi = respons.perluKonfirmasi.map { it.trim() }.filter { it.isNotEmpty() }.toMutableSet()
        fun <T> T?.wajib(bidang: String): T? = also { if (it == null) konfirmasi += bidang }

        val judul = item.judul?.trim()?.takeIf { it.isNotEmpty() }.wajib("judul")
        val kategori = item.kategori
            ?.let { nama -> KategoriAcara.entries.firstOrNull { it.name.equals(nama.trim(), ignoreCase = true) } }
            .wajib("kategori")
        val mulai = item.mulai?.let(::parseWaktu).wajib("mulai")
        var selesai = item.selesai?.let(::parseWaktu).wajib("selesai")
        if (mulai != null && selesai != null && !selesai.isAfter(mulai)) {
            selesai = null
            konfirmasi += "selesai"
        }
        // A missing rule means a one-off event; an unreadable one needs the user.
        val ulang = item.aturanUlang?.let { AturanUlang.parse(it).wajib("aturan_ulang") }
        DrafEkstraksi(
            judul = judul,
            kategori = kategori,
            mulai = mulai,
            selesai = selesai,
            aturanUlang = ulang,
            lokasi = item.lokasi?.trim()?.takeIf { it.isNotEmpty() },
            keyakinan = (item.keyakinan ?: 0.0).coerceIn(0.0, 1.0),
            catatan = item.catatan,
            perluKonfirmasi = konfirmasi,
        )
    }

private fun parseWaktu(teks: String): Instant? = runCatching {
    OffsetDateTime.parse(teks.trim()).toInstant()
}.getOrNull()

// breakdown-activity

sealed interface HasilValidasi<out T> {
    data class Sah<T>(val nilai: T) : HasilValidasi<T>
    data class Tolak(val alasan: String) : HasilValidasi<Nothing>
}

private val JUMLAH_LANGKAH = 2..12

/** Steps sorted and renumbered 1..n. Anything off-contract is rejected so the caller uses the generic steps. */
fun validasiBreakdown(respons: BreakdownResponse): HasilValidasi<List<LangkahAi>> {
    if (respons.langkah.size !in
        JUMLAH_LANGKAH
    ) {
        return HasilValidasi.Tolak("Jumlah langkah ${respons.langkah.size} di luar 2 sampai 12")
    }
    for (item in respons.langkah) {
        if (item.judul.isBlank()) return HasilValidasi.Tolak("Ada langkah tanpa judul")
        if (!(item.estimasiJamMin > 0) ||
            !item.estimasiJamMaks.isFinite()
        ) {
            return HasilValidasi.Tolak("Estimasi tidak valid: ${item.judul}")
        }
        if (item.estimasiJamMin >
            item.estimasiJamMaks
        ) {
            return HasilValidasi.Tolak("Estimasi minimum melebihi maksimum: ${item.judul}")
        }
    }
    return HasilValidasi.Sah(
        respons.langkah.sortedBy {
            it.urutan
        }.mapIndexed { saat, item ->
            LangkahAi(saat + 1, item.judul.trim(), item.estimasiJamMin, item.estimasiJamMaks)
        },
    )
}

// read-document

private const val MAKS_TANGGAL_PENTING = 30

fun validasiReadDocument(respons: ReadDocumentResponse): HasilBacaDokumen {
    var dibuang = 0
    val tanggal = respons.tanggalPenting.mapNotNull { dto ->
        val hasil = tanggalPenting(dto)
        if (hasil == null) dibuang++
        hasil
    }
    return HasilBacaDokumen(
        namaAcara = respons.acara.nama?.trim()?.takeIf { it.isNotEmpty() },
        penyelenggara = respons.acara.penyelenggara?.trim()?.takeIf { it.isNotEmpty() },
        tanggal = tanggal.take(MAKS_TANGGAL_PENTING),
        dibuang = dibuang + (tanggal.size - MAKS_TANGGAL_PENTING).coerceAtLeast(0),
        perluKonfirmasi = respons.perluKonfirmasi,
    )
}

private fun tanggalPenting(dto: TanggalPentingDto): TanggalPenting? {
    val sumber = dto.sumber?.trim()?.takeIf { it.isNotEmpty() } ?: return null
    val keyakinan = dto.keyakinan?.takeIf { it.isFinite() }?.coerceIn(0.0, 1.0) ?: return null
    val jenis =
        JenisTanggal.entries.firstOrNull { it.name.equals(dto.jenis?.trim(), ignoreCase = true) }
            ?: JenisTanggal.LAINNYA
    val judul = dto.judul?.trim()?.takeIf { it.isNotEmpty() } ?: return null

    val mulai = dto.mulai?.let { parseTanggal(it) ?: return null }
    val selesai = dto.selesai?.let { parseTanggal(it) ?: return null } ?: mulai
    if (mulai != null && selesai != null && selesai.isBefore(mulai)) return null
    if (mulai == null && selesai != null) return null

    val jam = dto.jam?.let { teksJam -> runCatching { LocalTime.parse(teksJam.trim().replace('.', ':')) }.getOrNull() }
    val jamTidakTerbaca = dto.jam != null && jam == null
    return TanggalPenting(
        jenis,
        judul,
        mulai,
        selesai,
        jam,
        keyakinan,
        sumber,
        perluKonfirmasi =
            mulai == null || jamTidakTerbaca,
    )
}

private fun parseTanggal(teks: String): LocalDate? = runCatching { LocalDate.parse(teks.trim()) }.getOrNull()

// explain-result

/** Engine result to the explain-result request: only codes and numbers the engine produced. */
fun permintaanPenjelasan(hasil: HasilSimulasi, zona: ZoneId): ExplainResultRequest {
    val iso = DateTimeFormatter.ISO_OFFSET_DATE_TIME
    fun waktu(saat: Instant) = saat.atZone(zona).toOffsetDateTime().format(iso)
    val alasan = hasil.alasan.map { item ->
        buildJsonObject {
            put("kode", item.kode)
            when (item) {
                is Alasan.BentrokKeras -> {
                    put("tanggal", item.tanggal.toString())
                    put("judul_draf", item.judulDraf)
                    put("judul_lain", item.judulLain)
                    put("mulai_lain", waktu(item.mulaiLain))
                    put("selesai_lain", waktu(item.selesaiLain))
                }

                is Alasan.JedaKurang -> {
                    put("tanggal", item.tanggal.toString())
                    put("jeda_menit", item.jedaMenit)
                    put("minimum_menit", item.minimumMenit)
                }

                is Alasan.IstirahatTerpotong -> {
                    put("tanggal", item.tanggal.toString())
                    put("jarak_menit", item.jarakMenit)
                    put("minimum_menit", item.minimumMenit)
                }

                is Alasan.HariBaruOverload -> {
                    put("tanggal", item.tanggal.toString())
                    put("dari", item.dari)
                    put("ke", item.ke)
                }

                is Alasan.KapasitasTerlewati -> {
                    put("tanggal", item.tanggal.toString())
                    put("jam", item.jam)
                    put("kapasitas", item.kapasitas)
                }

                is Alasan.SkorHari -> {
                    put("tanggal", item.tanggal.toString())
                    put("dari", item.dari)
                    put("ke", item.ke)
                }

                is Alasan.MingguMenjadiRawan -> {
                    put("dari", item.dari)
                    put("ke", item.ke)
                }

                is Alasan.SkorMingguanNaik -> {
                    put("dari", item.dari)
                    put("ke", item.ke)
                }

                is Alasan.SkorMingguan -> {
                    put("dari", item.dari)
                    put("ke", item.ke)
                }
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

private fun angkaDalam(teks: String): Set<Long> = ANGKA.findAll(teks).mapNotNull { it.value.toLongOrNull() }.toSet()

/**
 * Numbers the explanation may use: every number in the request, plus minute values written as
 * hours with one decimal (450 menit -> "7,5 jam").
 */
private fun angkaDiizinkan(req: ExplainResultRequest): Set<Long> {
    val dasar = angkaDalam(JsonAi.encodeToString(ExplainResultRequest.serializer(), req))
    val menit = req.alasan.flatMap { objek: JsonObject ->
        objek.filterKeys { it.endsWith("_menit") }.values.mapNotNull { it.toString().toLongOrNull() }
    }
    val jam = menit.flatMap { nilai -> listOf(nilai / 60, (nilai % 60) * 10 / 60) }
    return dasar + jam
}

/** False when the text is empty or contains a number the engine did not produce (PTD-Mobile 8.4). */
fun validasiPenjelasan(resp: ExplainResultResponse, req: ExplainResultRequest): Boolean {
    if (resp.ringkasan.isBlank()) return false
    val diizinkan = angkaDiizinkan(req)
    return (listOf(resp.ringkasan) + resp.langkahSaran).all { angkaDalam(it).all { angka -> angka in diizinkan } }
}

/** AI text when it passes validation; the deterministic template otherwise. */
fun pilihPenjelasan(resp: ExplainResultResponse?, hasil: HasilSimulasi, zona: ZoneId): Penjelasan {
    if (resp != null && validasiPenjelasan(resp, permintaanPenjelasan(hasil, zona))) {
        return Penjelasan(resp.ringkasan.trim(), resp.langkahSaran.map { it.trim() }.filter { it.isNotEmpty() })
    }
    return penjelasanTemplat(hasil, zona)
}
