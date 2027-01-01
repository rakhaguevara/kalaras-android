package com.example.smartcalendar.engine

import java.time.Duration
import java.time.Instant
import java.time.ZoneId

enum class KategoriAcara { KULIAH, ORGANISASI, KERJA, PRIBADI, TUGAS }

enum class StatusAcara { AKTIF, DRAF }

data class Acara(
    val id: String,
    val judul: String,
    val kategori: KategoriAcara,
    val mulai: Instant,
    val selesai: Instant,
    val lokasi: String? = null,
    val status: StatusAcara = StatusAcara.AKTIF,
    val aturanUlang: AturanUlang? = null,
    /** Set on work blocks so deadline pressure (Q) knows the task has a slot. */
    val tugasId: String? = null,
    val fleksibel: Boolean = false,
) {
    init {
        require(selesai.isAfter(mulai)) { "Acara $id: selesai harus setelah mulai" }
    }

    val durasi: Duration get() = Duration.between(mulai, selesai)

    /** For an expanded occurrence ("id@2026-12-14") this is the id of the recurring acara. */
    val idInduk: String get() = id.substringBefore(PEMISAH_KEJADIAN)

    companion object {
        const val PEMISAH_KEJADIAN = '@'
    }
}

enum class StatusTugas { BELUM, SELESAI }

enum class Prioritas { TINGGI, SEDANG, RENDAH }

data class LangkahTugas(val id: String, val judul: String, val selesai: Boolean = false)

data class Tugas(
    val id: String,
    val judul: String,
    val deadline: Instant,
    val estimasiJamMin: Double? = null,
    val estimasiJamMaks: Double? = null,
    val status: StatusTugas = StatusTugas.BELUM,
    val prioritas: Prioritas = Prioritas.SEDANG,
    val mataKuliah: String? = null,
    val langkah: List<LangkahTugas> = emptyList(),
)

/** Everything the engine reads. Drafts in [acara] are ignored by every calculation. */
data class Kalender(val acara: List<Acara> = emptyList(), val tugas: List<Tugas> = emptyList()) {
    val acaraAktif: List<Acara> get() = acara.filter { it.status == StatusAcara.AKTIF }
}

data class ProfilKapasitas(
    val kapasitasJam: Double = EngineConfig.KAPASITAS_JAM_BAKU,
    val tidurMin: Duration = EngineConfig.TIDUR_MIN_BAKU,
    val jedaMin: Duration = EngineConfig.JEDA_MIN_BAKU,
    val transit: Duration = EngineConfig.TRANSIT_BAKU,
    val zona: ZoneId = EngineConfig.ZONA_BAKU,
) {
    init {
        require(kapasitasJam > 0) { "Kapasitas harus lebih dari 0 jam" }
    }
}
