package com.example.smartcalendar.engine

import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId

val ZONA: ZoneId = ZoneId.of("Asia/Jakarta")
val PROFIL = ProfilKapasitas()

/** 2026-12-14 is a Monday. */
val SENIN: LocalDate = LocalDate.of(2026, 12, 14)

fun waktu(tanggal: LocalDate, jamMenit: String): Instant =
    LocalDateTime.of(tanggal, java.time.LocalTime.parse(jamMenit)).atZone(ZONA).toInstant()

fun acara(
    id: String,
    tanggal: LocalDate,
    mulai: String,
    selesai: String,
    kategori: KategoriAcara = KategoriAcara.KULIAH,
    lokasi: String? = null,
    ulang: AturanUlang? = null,
    status: StatusAcara = StatusAcara.AKTIF,
    tugasId: String? = null,
): Acara {
    val m = waktu(tanggal, mulai)
    var s = waktu(tanggal, selesai)
    if (!s.isAfter(m)) s = waktu(tanggal.plusDays(1), selesai) // crosses midnight
    return Acara(id, id, kategori, m, s, lokasi, status, ulang, tugasId)
}
