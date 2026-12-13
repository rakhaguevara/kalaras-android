package com.example.smartcalendar.data.ai

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject

/** JSON contracts of the Edge Functions, field for field as in PTD-Mobile section 8. */

val JsonAi = Json {
    ignoreUnknownKeys = true
    explicitNulls = false
    encodeDefaults = true
}

// extract-event (8.3)

@Serializable
data class ExtractEventRequest(
    val teks: String,
    @SerialName("tanggal_acuan") val tanggalAcuan: String,
    @SerialName("zona_waktu") val zonaWaktu: String,
)

@Serializable
data class AcaraEkstraksiDto(
    val judul: String? = null,
    val kategori: String? = null,
    val mulai: String? = null,
    val selesai: String? = null,
    @SerialName("aturan_ulang") val aturanUlang: String? = null,
    val lokasi: String? = null,
    val keyakinan: Double? = null,
    val catatan: String? = null,
)

@Serializable
data class ExtractEventResponse(
    val acara: List<AcaraEkstraksiDto> = emptyList(),
    @SerialName("perlu_konfirmasi") val perluKonfirmasi: List<String> = emptyList(),
)

// explain-result (8.4)

@Serializable
data class SlotDto(val mulai: String, val selesai: String)

@Serializable
data class ExplainResultRequest(
    val keputusan: String,
    val alasan: List<JsonObject>,
    @SerialName("slot_alternatif") val slotAlternatif: List<SlotDto>,
)

@Serializable
data class ExplainResultResponse(
    val ringkasan: String = "",
    @SerialName("langkah_saran") val langkahSaran: List<String> = emptyList(),
)

// breakdown-activity (8.7)

@Serializable
data class BreakdownRequest(
    val judul: String,
    val tenggat: String,
    val konteks: String? = null,
    @SerialName("tanggal_acuan") val tanggalAcuan: String,
    @SerialName("zona_waktu") val zonaWaktu: String,
)

@Serializable
data class LangkahDto(
    val urutan: Int,
    val judul: String,
    @SerialName("estimasi_jam_min") val estimasiJamMin: Double,
    @SerialName("estimasi_jam_maks") val estimasiJamMaks: Double,
)

@Serializable
data class BreakdownResponse(
    val langkah: List<LangkahDto> = emptyList(),
    val catatan: String? = null,
)

// read-document (8.6)

@Serializable
data class ReadDocumentRequest(
    /** "gambar" or "pdf". */
    val jenis: String,
    /** File content, base64. Never stored. */
    val berkas: String,
    @SerialName("tanggal_acuan") val tanggalAcuan: String,
    @SerialName("zona_waktu") val zonaWaktu: String,
)

@Serializable
data class AcaraDokumenDto(
    val nama: String? = null,
    val penyelenggara: String? = null,
)

@Serializable
data class TanggalPentingDto(
    val jenis: String? = null,
    val judul: String? = null,
    val mulai: String? = null,
    val selesai: String? = null,
    val jam: String? = null,
    val keyakinan: Double? = null,
    val sumber: String? = null,
)

@Serializable
data class ReadDocumentResponse(
    val acara: AcaraDokumenDto = AcaraDokumenDto(),
    @SerialName("tanggal_penting") val tanggalPenting: List<TanggalPentingDto> = emptyList(),
    @SerialName("perlu_konfirmasi") val perluKonfirmasi: List<String> = emptyList(),
)
