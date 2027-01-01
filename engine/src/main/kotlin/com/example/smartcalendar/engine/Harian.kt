package com.example.smartcalendar.engine

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

/** Morning card: hours used, the nearest deadline, and the longest free gap of the day. */
data class RingkasanHari(
    val tanggal: LocalDate,
    val jamTerisi: Double,
    val kapasitasJam: Double,
    val tenggatTerdekat: Tugas?,
    val kosong: Rentang?,
)

fun ringkasHari(kalender: Kalender, tanggal: LocalDate, profil: ProfilKapasitas, sekarang: Instant): RingkasanHari {
    val minggu = analisisMinggu(kalender, tanggal, profil)
    return RingkasanHari(
        tanggal = tanggal,
        jamTerisi = minggu.hari(tanggal)?.totalJam ?: 0.0,
        kapasitasJam = profil.kapasitasJam,
        tenggatTerdekat = kalender.tugas
            .filter { it.status == StatusTugas.BELUM && it.deadline.isAfter(sekarang) }
            .minByOrNull { it.deadline },
        kosong = celahHari(minggu.acara, tanggal, profil.zona, sejak = sekarang).maxByOrNull { it.jam },
    )
}

/** Free gaps of [tanggal] inside the daily window, counted from [sejak] when that is later. */
fun celahHari(acara: List<Acara>, tanggal: LocalDate, zona: ZoneId, sejak: Instant = Instant.MIN): List<Rentang> =
    celah(
        acara.map { Rentang(it.mulai, it.selesai) },
        dari = maxOf(tanggal.pada(EngineConfig.JAM_SLOT_MULAI, zona), sejak),
        sampai = tanggal.pada(EngineConfig.JAM_SLOT_AKHIR, zona),
    )

enum class SuasanaPet { SEGAR, BIASA, MENGANTUK }

/** The pet only mirrors [tanggal]; it never changes a number. */
data class KeadaanPet(
    val suasana: SuasanaPet,
    val tanggal: LocalDate,
    val jamTerisi: Double,
    val kapasitasJam: Double,
    /** Set when the night after [tanggal] is too short. */
    val tidurKurang: Bentrok.IstirahatTerpotong?,
    /** False until the calendar has anything in it, so the pet makes no claim about the day. */
    val adaJadwal: Boolean,
) {
    val batasTerlewat: Boolean get() = jamTerisi > kapasitasJam || tidurKurang != null
}

fun keadaanPet(kalender: Kalender, tanggal: LocalDate, profil: ProfilKapasitas): KeadaanPet {
    val minggu = analisisMinggu(kalender, tanggal, profil)
    val jam = minggu.hari(tanggal)?.totalJam ?: 0.0
    val tidur = minggu.bentrok.filterIsInstance<Bentrok.IstirahatTerpotong>().firstOrNull { it.tanggal == tanggal }
    val adaJadwal = kalender.acaraAktif.isNotEmpty()
    val suasana = when {
        !adaJadwal -> SuasanaPet.BIASA
        jam > profil.kapasitasJam || tidur != null -> SuasanaPet.MENGANTUK
        jam <= profil.kapasitasJam * EngineConfig.BATAS_PET_SEGAR -> SuasanaPet.SEGAR
        else -> SuasanaPet.BIASA
    }
    return KeadaanPet(suasana, tanggal, jam, profil.kapasitasJam, tidur, adaJadwal)
}
