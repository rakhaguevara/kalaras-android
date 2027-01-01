package com.example.smartcalendar.engine

import java.time.LocalDate

/** Plan against reality for one week. Every acara counts as done until the user unticks it. */
data class Realisasi(val jumlah: Int, val terlaksana: Int, val jamRencana: Double, val jamTerlaksana: Double) {
    val persen: Int get() = if (jumlah == 0) 0 else Math.round(terlaksana * 100.0 / jumlah).toInt()
}

fun hitungRealisasi(acara: List<Acara>, batal: Set<String>): Realisasi {
    val jadi = acara.filter { it.id !in batal }
    return Realisasi(acara.size, jadi.size, acara.sumOf { it.durasi.jam() }, jadi.sumOf { it.durasi.jam() })
}

/** A lower capacity to offer, or null when that week gives no reason to change it. */
fun usulKapasitas(realisasi: Realisasi, kapasitasJam: Double): Double? {
    if (realisasi.jumlah < EngineConfig.USUL_KAPASITAS_MIN_ACARA) return null
    if (realisasi.terlaksana >= realisasi.jumlah * EngineConfig.USUL_KAPASITAS_BATAS) return null
    return maxOf(kapasitasJam - 1, EngineConfig.USUL_KAPASITAS_TERENDAH).takeIf { it < kapasitasJam }
}

/** Weekly analysis for every week of a semester that starts in the week of [mulai]. */
fun petaSemester(kalender: Kalender, mulai: LocalDate, profil: ProfilKapasitas): List<AnalisisMinggu> =
    (0L until EngineConfig.MINGGU_SEMESTER).map { analisisMinggu(kalender, mulai.plusWeeks(it), profil) }

enum class TingkatPeringatan { TIDAK_ADA, CATATAN, PERINGATAN, PERINGATAN_KUAT }

/**
 * Compares the newest check-ins with the user's own median, never with other people.
 * Null while there are too few answers for a baseline. This is not a clinical scale.
 */
fun lebihBeratDariBiasanya(checkin: Map<LocalDate, TingkatCheckin>, hariIni: LocalDate): Boolean? {
    val nilai = checkin.entries
        .filter { !it.key.isAfter(hariIni) && it.key.isAfter(hariIni.minusDays(EngineConfig.BASELINE_HARI)) }
        .sortedByDescending { it.key }
        .map { it.value.nilai }
    val dasar = nilai.drop(EngineConfig.BASELINE_ISIAN_TERBARU).sorted()
    if (dasar.size < EngineConfig.BASELINE_MIN_ISIAN) return null
    val median = (dasar[(dasar.size - 1) / 2] + dasar[dasar.size / 2]) / 2.0
    return nilai.take(EngineConfig.BASELINE_ISIAN_TERBARU).average() >= median + EngineConfig.BASELINE_SELISIH
}

/** [batasTerlewat]: capacity exceeded or sleep cut short. A missing baseline never softens that warning. */
fun tingkatPeringatan(batasTerlewat: Boolean, lebihBerat: Boolean?): TingkatPeringatan = when {
    batasTerlewat && lebihBerat == true -> TingkatPeringatan.PERINGATAN_KUAT
    batasTerlewat -> TingkatPeringatan.PERINGATAN
    lebihBerat == true -> TingkatPeringatan.CATATAN
    else -> TingkatPeringatan.TIDAK_ADA
}
