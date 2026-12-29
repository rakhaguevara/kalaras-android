package com.example.smartcalendar.engine

import java.time.Duration
import java.time.LocalTime
import java.time.ZoneId

/**
 * Every tunable number of the rule engine lives here so calibration touches one file.
 * Values marked "asumsi" are starting points (PRD/PTD say so, or the documents give no number),
 * to be calibrated with testers.
 */
object EngineConfig {
    val ZONA_BAKU: ZoneId = ZoneId.of("Asia/Jakarta")

    // Profil kapasitas (F8) defaults
    const val KAPASITAS_JAM_BAKU = 8.0
    val JEDA_MIN_BAKU: Duration = Duration.ofMinutes(30)
    val TRANSIT_BAKU: Duration = Duration.ofMinutes(30)

    /** Asumsi: PRD leaves sleep to the user without a default. */
    val TIDUR_MIN_BAKU: Duration = Duration.ofHours(7)
    val PERSIAPAN_PAGI: Duration = Duration.ofHours(1)

    // Skor beban S_d = min(100, 70R + 10J + 10M + 10Q)
    const val BOBOT_R = 70.0
    const val BOBOT_J = 10.0
    const val BOBOT_M = 10.0
    const val BOBOT_Q = 10.0
    const val PEMBAGI_J = 3.0
    const val PEMBAGI_Q = 2.0
    val JENDELA_DEADLINE: Duration = Duration.ofHours(48)
    const val AMBANG_PADAT = 50
    const val AMBANG_OVERLOAD = 75
    const val BATAS_KENAIKAN_MINGGUAN = 5
    const val HARI_PADAT_BERTURUT_RAWAN = 3
    const val HARI_OVERLOAD_RAWAN = 2

    // Penyusun jadwal (F10), asumsi awal
    val BLOK_MIN: Duration = Duration.ofMinutes(45)
    val BLOK_MAKS: Duration = Duration.ofHours(3)
    const val PENYANGGA_HARI = 1L

    /** Asumsi: window in which work blocks and alternative slots may be placed. */
    val JAM_SLOT_MULAI: LocalTime = LocalTime.of(7, 0)
    val JAM_SLOT_AKHIR: LocalTime = LocalTime.of(22, 0)

    /** Asumsi: placed blocks and slot suggestions start on this grid. */
    const val GRID_MENIT = 15L

    // Slot alternatif pada kartu keputusan (F7), asumsi
    const val LANGKAH_SLOT_ALTERNATIF_MENIT = 30L
    const val SLOT_ALTERNATIF_MAKS = 3

    // Poin overwhelmed (F17), asumsi awal
    const val TAMBAHAN_LUMAYAN_PENUH = 8
    const val TAMBAHAN_KEWALAHAN = 15
    const val HARI_KEWALAHAN_BERTURUT = 3
}
