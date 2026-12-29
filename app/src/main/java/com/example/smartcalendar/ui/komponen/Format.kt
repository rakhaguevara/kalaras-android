package com.example.smartcalendar.ui.komponen

import com.example.smartcalendar.engine.KategoriAcara
import com.example.smartcalendar.engine.KategoriBeban
import com.example.smartcalendar.engine.Keputusan
import com.example.smartcalendar.engine.TingkatCheckin
import com.example.smartcalendar.engine.jam
import com.example.smartcalendar.engine.namaHari
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

/** Display text in one place: 24-hour time with a dot, Monday-first weeks, Indonesian labels. */

private val LOKAL = Locale.forLanguageTag("id-ID")

private val BULAN = listOf("Jan", "Feb", "Mar", "Apr", "Mei", "Jun", "Jul", "Agu", "Sep", "Okt", "Nov", "Des")

val HARI_SINGKAT = mapOf(
    DayOfWeek.MONDAY to "Sen",
    DayOfWeek.TUESDAY to "Sel",
    DayOfWeek.WEDNESDAY to "Rab",
    DayOfWeek.THURSDAY to "Kam",
    DayOfWeek.FRIDAY to "Jum",
    DayOfWeek.SATURDAY to "Sab",
    DayOfWeek.SUNDAY to "Min",
)

fun LocalDate.hariSingkat(): String = HARI_SINGKAT.getValue(dayOfWeek)

/** "Kamis, 17 Des" */
fun LocalDate.panjang(): String = "${namaHari(this)}, $dayOfMonth ${BULAN[monthValue - 1]}"

/** "17 Des" */
fun LocalDate.pendek(): String = "$dayOfMonth ${BULAN[monthValue - 1]}"

/** "Kamis, 17 Desember 2026" */
fun LocalDate.panjangLengkap(): String =
    format(DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy", LOKAL)).replaceFirstChar { it.uppercase() }

/** "Desember 2026" */
fun LocalDate.bulanTahun(): String =
    format(DateTimeFormatter.ofPattern("MMMM yyyy", LOKAL)).replaceFirstChar { it.uppercase(LOKAL) }

/** "14–20 Des 2026" or "28 Des – 3 Jan 2027" */
fun rentangMinggu(awal: LocalDate): String {
    val akhir = awal.plusDays(6)
    return if (awal.month == akhir.month) {
        "${awal.dayOfMonth}–${akhir.pendek()} ${akhir.year}"
    } else {
        "${awal.pendek()} – ${akhir.pendek()} ${akhir.year}"
    }
}

fun Instant.tanggal(zona: ZoneId): LocalDate = atZone(zona).toLocalDate()

fun Instant.jamTeks(zona: ZoneId): String = jam(this, zona)

fun rentangJam(mulai: Instant, selesai: Instant, zona: ZoneId) = "${jam(mulai, zona)}–${jam(selesai, zona)}"

fun LocalTime.teks(): String = String.format(Locale.ROOT, "%02d.%02d", hour, minute)

/** Hours with a decimal comma and no trailing ",0": 2.5 -> "2,5", 3.0 -> "3". */
fun angkaJam(jam: Double): String {
    val bulat = Math.round(jam * 10) / 10.0
    return if (bulat % 1.0 ==
        0.0
    ) {
        bulat.toLong().toString()
    } else {
        String.format(Locale.ROOT, "%.1f", bulat).replace('.', ',')
    }
}

/** Duration in words, exact to the minute: 1.25 -> "1 jam 15 menit", 0.75 -> "45 menit". */
fun durasiTeks(jam: Double): String {
    val menit = Math.round(jam * 60)
    val jamPenuh = menit / 60
    val sisaMenit = menit % 60
    return when {
        jamPenuh == 0L -> "$sisaMenit menit"
        sisaMenit == 0L -> "$jamPenuh jam"
        else -> "$jamPenuh jam $sisaMenit menit"
    }
}

val KategoriAcara.label: String
    get() = when (this) {
        KategoriAcara.KULIAH -> "Kuliah"
        KategoriAcara.ORGANISASI -> "Organisasi"
        KategoriAcara.KERJA -> "Kerja"
        KategoriAcara.PRIBADI -> "Pribadi"
        KategoriAcara.TUGAS -> "Tugas"
    }

val KategoriBeban.label: String
    get() = when (this) {
        KategoriBeban.RINGAN -> "Ringan"
        KategoriBeban.PADAT -> "Padat"
        KategoriBeban.OVERLOAD -> "Overload"
    }

val Keputusan.label: String
    get() = when (this) {
        Keputusan.AMAN -> "Aman"
        Keputusan.BISA_DENGAN_SYARAT -> "Bisa dengan syarat"
        Keputusan.PERTIMBANGKAN_ULANG -> "Pertimbangkan ulang"
    }

val TingkatCheckin.label: String
    get() = when (this) {
        TingkatCheckin.LEGA -> "Lega"
        TingkatCheckin.LUMAYAN_PENUH -> "Lumayan penuh"
        TingkatCheckin.KEWALAHAN -> "Kewalahan"
    }

/** "7.0": always one decimal, for the load breakdown. */
fun jamSatuDesimal(jam: Double): String = String.format(Locale.US, "%.1f", jam)

/** "28 Des – 3 Jan": no year, fits the week card. */
fun rentangMingguTanpaTahun(awal: LocalDate): String = "${awal.pendek()} – ${awal.plusDays(6).pendek()}"
