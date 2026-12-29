package com.example.smartcalendar.engine

import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

/** Same shape as the explain-result response, so the UI treats AI and template text alike. */
data class Penjelasan(val ringkasan: String, val langkahSaran: List<String>)

/**
 * Deterministic explanation used when the AI is unavailable, failed validation, or in demo mode.
 * Uses only numbers already present in [hasil].
 */
fun penjelasanTemplat(hasil: HasilSimulasi, zona: ZoneId): Penjelasan {
    val pemicu = hasil.alasan.firstOrNull { it !is Alasan.SkorHari && it !is Alasan.SkorMingguan }
    val ringkasan = when (hasil.keputusan) {
        Keputusan.AMAN -> "Kegiatan ini muat di jadwalmu."

        Keputusan.BISA_DENGAN_SYARAT ->
            "Bisa, dengan satu penyesuaian: " +
                (pemicu?.let { setelahTitikDua(it, kalimat(it, zona)) } ?: "cek lagi jadwalmu.")

        Keputusan.PERTIMBANGKAN_ULANG ->
            (pemicu?.let { kalimat(it, zona) + " " } ?: "") + "Mau lihat opsi lain?"
    }
    val saran = hasil.slotAlternatif.map {
        "Coba geser ke ${namaHari(
            it.mulai,
            zona,
        )} ${jam(it.mulai, zona)}–${jam(it.selesai, zona)}; skor hari itu jadi ${it.skorHari}."
    }
    return Penjelasan(ringkasan, saran)
}

/**
 * Lowercases the first letter after a colon only when the sentence opens with a common word.
 * Sentences opening with a day name (HariBaruOverload) or an event title (BentrokKeras) keep it.
 */
private fun setelahTitikDua(alasan: Alasan, teks: String): String = when (alasan) {
    is Alasan.BentrokKeras, is Alasan.HariBaruOverload, is Alasan.SkorHari -> teks
    else -> teks.replaceFirstChar(Char::lowercase)
}

/** One sentence per reason, for the reason list on the decision card. */
fun kalimat(alasan: Alasan, zona: ZoneId): String = when (alasan) {
    is Alasan.BentrokKeras ->
        "${alasan.judulDraf} bertabrakan dengan ${alasan.judulLain} pada ${namaHari(alasan.tanggal)} " +
            "${jam(alasan.mulaiLain, zona)}–${jam(alasan.selesaiLain, zona)}."

    is Alasan.JedaKurang ->
        "Jeda hari ${namaHari(
            alasan.tanggal,
        )} hanya ${alasan.jedaMenit} menit, kurang dari ${alasan.minimumMenit} menit."

    is Alasan.IstirahatTerpotong ->
        "Jarak dari kegiatan terakhir ${namaHari(alasan.tanggal)} ke kegiatan pertama esoknya hanya " +
            "${angkaJam(alasan.jarakMenit)} jam, kurang dari ${angkaJam(alasan.minimumMenit)} jam."

    is Alasan.HariBaruOverload ->
        "${namaHari(alasan.tanggal)} naik dari ${alasan.dari} ke ${alasan.ke}, masuk kategori overload."

    is Alasan.MingguMenjadiRawan ->
        "Minggu ini jadi rawan: skor minggu naik dari ${alasan.dari} ke ${alasan.ke} dengan beberapa hari padat."

    is Alasan.SkorMingguanNaik ->
        "Skor minggu ini naik dari ${alasan.dari} ke ${alasan.ke}."

    is Alasan.SkorHari ->
        "${namaHari(alasan.tanggal)} berubah dari ${alasan.dari} ke ${alasan.ke}."

    is Alasan.SkorMingguan ->
        "Skor minggu ini dari ${alasan.dari} ke ${alasan.ke}."
}

private val NAMA_HARI = mapOf(
    DayOfWeek.MONDAY to "Senin",
    DayOfWeek.TUESDAY to "Selasa",
    DayOfWeek.WEDNESDAY to "Rabu",
    DayOfWeek.THURSDAY to "Kamis",
    DayOfWeek.FRIDAY to "Jumat",
    DayOfWeek.SATURDAY to "Sabtu",
    DayOfWeek.SUNDAY to "Minggu",
)

fun namaHari(tanggal: LocalDate): String = NAMA_HARI.getValue(tanggal.dayOfWeek)

fun namaHari(waktu: Instant, zona: ZoneId): String = namaHari(waktu.tanggal(zona))

/** 24-hour time with a dot, as in the design guide: "19.00". */
fun jam(waktu: Instant, zona: ZoneId): String {
    val lokal = waktu.atZone(zona)
    return String.format(java.util.Locale.ROOT, "%02d.%02d", lokal.hour, lokal.minute)
}

/** Minutes as hours with a decimal comma: 450 -> "7,5". */
internal fun angkaJam(menit: Long): String {
    val jam = menit / 60.0
    return if (jam % 1.0 ==
        0.0
    ) {
        jam.toLong().toString()
    } else {
        String.format(java.util.Locale.ROOT, "%.1f", jam).replace('.', ',')
    }
}
