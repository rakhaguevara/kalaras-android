package com.example.smartcalendar.engine

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter

/**
 * Weekly recurrence, the subset of RRULE proposed in PTD-Mobile ("FREQ=WEEKLY;BYDAY=TU,TH;UNTIL=20270131").
 * The final storage format is still an open decision; only this class needs to change.
 */
data class AturanUlang(
    val hari: Set<DayOfWeek>,
    /** Last date (inclusive) an occurrence may start on, or null for no end. */
    val sampai: LocalDate? = null,
) {
    init {
        require(hari.isNotEmpty()) { "Aturan ulang butuh minimal satu hari" }
    }

    fun keRrule(): String = buildString {
        append("FREQ=WEEKLY;BYDAY=")
        append(hari.sorted().joinToString(",") { KODE_HARI.getValue(it) })
        sampai?.let { append(";UNTIL=").append(it.format(DateTimeFormatter.BASIC_ISO_DATE)) }
    }

    companion object {
        private val KODE_HARI = mapOf(
            DayOfWeek.MONDAY to "MO", DayOfWeek.TUESDAY to "TU", DayOfWeek.WEDNESDAY to "WE",
            DayOfWeek.THURSDAY to "TH", DayOfWeek.FRIDAY to "FR", DayOfWeek.SATURDAY to "SA",
            DayOfWeek.SUNDAY to "SU",
        )
        private val HARI_DARI_KODE = KODE_HARI.entries.associate { (k, v) -> v to k }

        /** Returns null when the rule is outside the supported subset. */
        fun parse(rrule: String): AturanUlang? {
            val bagian = rrule.removePrefix("RRULE:").split(';')
                .mapNotNull { p -> p.split('=', limit = 2).takeIf { it.size == 2 }?.let { it[0].uppercase() to it[1] } }
                .toMap()
            if (bagian["FREQ"]?.uppercase() != "WEEKLY") return null
            val hari = bagian["BYDAY"]?.split(',')?.map { HARI_DARI_KODE[it.trim().uppercase()] ?: return null }?.toSet()
            if (hari.isNullOrEmpty()) return null
            val sampai = bagian["UNTIL"]?.let {
                runCatching { LocalDate.parse(it.take(8), DateTimeFormatter.BASIC_ISO_DATE) }.getOrNull() ?: return null
            }
            return AturanUlang(hari, sampai)
        }
    }
}

/**
 * Turns acara into concrete occurrences touching [dari]..[sampai] (inclusive). Recurring acara keep
 * their local start time and duration; each occurrence gets id "induk@tanggal" and no rule.
 */
fun ekspansi(acara: List<Acara>, dari: LocalDate, sampai: LocalDate, zona: ZoneId): List<Acara> {
    val awalRentang = dari.awal(zona)
    val akhirRentang = sampai.plusDays(1).awal(zona)
    return acara.flatMap { a ->
        val aturan = a.aturanUlang
        if (aturan == null) {
            if (a.mulai.isBefore(akhirRentang) && a.selesai.isAfter(awalRentang)) listOf(a) else emptyList()
        } else {
            val mulaiLokal = a.mulai.atZone(zona)
            val durasi = a.durasi
            // An occurrence starting the day before the range can still spill into it after midnight.
            val hariPertama = maxOf(dari.minusDays(1), mulaiLokal.toLocalDate())
            val hariTerakhir = aturan.sampai?.let { if (it.isBefore(sampai)) it else sampai } ?: sampai
            hariDalam(hariPertama, hariTerakhir)
                .filter { it.dayOfWeek in aturan.hari }
                .map { tgl ->
                    val m = ZonedDateTime.of(tgl, mulaiLokal.toLocalTime(), zona).toInstant()
                    a.copy(id = "${a.id}${Acara.PEMISAH_KEJADIAN}$tgl", mulai = m, selesai = m.plus(durasi), aturanUlang = null)
                }
                .filter { it.mulai.isBefore(akhirRentang) && it.selesai.isAfter(awalRentang) }
        }
    }
}

private fun maxOf(a: LocalDate, b: LocalDate): LocalDate = if (a.isAfter(b)) a else b
