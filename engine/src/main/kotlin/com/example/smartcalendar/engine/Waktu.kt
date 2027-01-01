package com.example.smartcalendar.engine

import java.time.DayOfWeek
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.temporal.TemporalAdjusters

fun awalMinggu(tanggal: LocalDate): LocalDate = tanggal.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))

internal fun LocalDate.awal(zona: ZoneId): Instant = atStartOfDay(zona).toInstant()

internal fun LocalDate.pada(jam: LocalTime, zona: ZoneId): Instant = atTime(jam).atZone(zona).toInstant()

internal fun Instant.tanggal(zona: ZoneId): LocalDate = atZone(zona).toLocalDate()

internal fun Duration.jam(): Double = toMillis() / 3_600_000.0

internal fun durasiJam(jam: Double): Duration = Duration.ofMillis(Math.round(jam * 3_600_000.0))

internal fun maxOf(a: Instant, b: Instant): Instant = if (a.isAfter(b)) a else b

internal fun minOf(a: Instant, b: Instant): Instant = if (a.isBefore(b)) a else b

/** A stretch of time without a name: free time, or the busy hours of someone else. */
data class Rentang(val mulai: Instant, val selesai: Instant) {
    val jam: Double get() = Duration.between(mulai, selesai).jam()
}

/** What [terisi] leaves open between [dari] and [sampai], in order. */
internal fun celah(terisi: List<Rentang>, dari: Instant, sampai: Instant): List<Rentang> {
    var kursor = dari
    val hasil = mutableListOf<Rentang>()
    for (isi in terisi.sortedBy { it.mulai }) {
        val batas = minOf(isi.mulai, sampai)
        if (batas.isAfter(kursor)) hasil += Rentang(kursor, batas)
        kursor = maxOf(kursor, isi.selesai)
    }
    if (sampai.isAfter(kursor)) hasil += Rentang(kursor, sampai)
    return hasil
}

/** Hours of [mulai, selesai) that fall inside calendar day [tanggal]. */
internal fun jamPadaHari(mulai: Instant, selesai: Instant, tanggal: LocalDate, zona: ZoneId): Double {
    val a = maxOf(mulai, tanggal.awal(zona))
    val b = minOf(selesai, tanggal.plusDays(1).awal(zona))
    return if (b.isAfter(a)) Duration.between(a, b).jam() else 0.0
}

internal fun hariDalam(dari: LocalDate, sampai: LocalDate): List<LocalDate> =
    generateSequence(dari) { it.plusDays(1) }.takeWhile { !it.isAfter(sampai) }.toList()

/** Rounds down to the [EngineConfig.GRID_MENIT] grid in local time. */
internal fun bulatkanBawah(waktu: Instant, zona: ZoneId): Instant {
    val lokal = waktu.atZone(zona).withSecond(0).withNano(0)
    return lokal.minusMinutes(lokal.minute % EngineConfig.GRID_MENIT).toInstant()
}

/** Rounds up to the [EngineConfig.GRID_MENIT] grid in local time. */
internal fun bulatkanAtas(waktu: Instant, zona: ZoneId): Instant {
    val bawah = bulatkanBawah(waktu, zona)
    return if (bawah == waktu) bawah else bawah.plus(Duration.ofMinutes(EngineConfig.GRID_MENIT))
}
