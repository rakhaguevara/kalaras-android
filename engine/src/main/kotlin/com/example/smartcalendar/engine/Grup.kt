package com.example.smartcalendar.engine

import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

/*
 * Busy hours and free time shared inside a group (PRD FR-76). Nothing here carries a title.
 */

/** Busy hours of [tanggal] as the group may see them: within 07.00-22.00, rounded out to 30 minutes, merged. */
fun blokSibuk(terisi: List<Rentang>, tanggal: LocalDate, zona: ZoneId): List<Rentang> {
    val awal = tanggal.pada(EngineConfig.JAM_SLOT_MULAI, zona)
    val akhir = tanggal.pada(EngineConfig.JAM_SLOT_AKHIR, zona)
    return terisi
        .map {
            Rentang(
                maxOf(it.mulai.keGrid(zona, naik = false), awal),
                minOf(it.selesai.keGrid(zona, naik = true), akhir),
            )
        }
        .filter { it.selesai.isAfter(it.mulai) }
        .sortedBy { it.mulai }
        .fold(emptyList()) { hasil, blok ->
            val terakhir = hasil.lastOrNull()
            if (terakhir == null || blok.mulai.isAfter(terakhir.selesai)) {
                hasil + blok
            } else {
                hasil.dropLast(1) + terakhir.copy(selesai = maxOf(terakhir.selesai, blok.selesai))
            }
        }
}

/**
 * Time on [tanggal] when everyone in [sibuk] (one [blokSibuk] per sharing person) is free.
 * Empty below two people: someone who does not share is never guessed to be free.
 */
fun kosongBersama(sibuk: List<List<Rentang>>, tanggal: LocalDate, zona: ZoneId): List<Rentang> {
    if (sibuk.size < EngineConfig.KOSONG_BERSAMA_ORANG_MIN) return emptyList()
    return celah(
        sibuk.flatten(),
        dari = tanggal.pada(EngineConfig.JAM_SLOT_MULAI, zona),
        sampai = tanggal.pada(EngineConfig.JAM_SLOT_AKHIR, zona),
    ).filter { it.jam >= EngineConfig.KOSONG_BERSAMA_MIN.jam() }
}

/** The same clock time on the next days when nothing in [kalender] overlaps, for an invitation that clashes. */
fun waktuLain(kalender: Kalender, ajakan: Rentang, sekarang: Instant, zona: ZoneId): List<Rentang> {
    val hariIni = sekarang.tanggal(zona)
    val acara =
        ekspansi(kalender.acaraAktif, hariIni, hariIni.plusDays(EngineConfig.CARI_WAKTU_LAIN_HARI + 1), zona)
    val jamMulai = ajakan.mulai.atZone(zona).toLocalTime()
    val durasi = Duration.between(ajakan.mulai, ajakan.selesai)
    return (1..EngineConfig.CARI_WAKTU_LAIN_HARI)
        .map { hariIni.plusDays(it) }
        .filter { it != ajakan.mulai.tanggal(zona) }
        .map { tanggal -> tanggal.pada(jamMulai, zona).let { Rentang(it, it.plus(durasi)) } }
        .filter { calon -> acara.none { it.mulai.isBefore(calon.selesai) && it.selesai.isAfter(calon.mulai) } }
        .take(EngineConfig.WAKTU_LAIN_MAKS)
}

private fun Instant.keGrid(zona: ZoneId, naik: Boolean): Instant {
    val lokal = atZone(zona).withSecond(0).withNano(0)
    val bawah = lokal.minusMinutes(lokal.minute % EngineConfig.GRID_SIBUK_MENIT).toInstant()
    return if (!naik || bawah == this) bawah else bawah.plus(Duration.ofMinutes(EngineConfig.GRID_SIBUK_MENIT))
}
