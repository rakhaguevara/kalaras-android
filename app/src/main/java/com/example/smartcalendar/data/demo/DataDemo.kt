package com.example.smartcalendar.data.demo

import com.example.smartcalendar.data.Persona
import com.example.smartcalendar.engine.Acara
import com.example.smartcalendar.engine.AturanUlang
import com.example.smartcalendar.engine.Kalender
import com.example.smartcalendar.engine.KategoriAcara
import com.example.smartcalendar.engine.TingkatCheckin
import com.example.smartcalendar.engine.Tugas
import java.time.DayOfWeek
import java.time.DayOfWeek.FRIDAY
import java.time.DayOfWeek.MONDAY
import java.time.DayOfWeek.THURSDAY
import java.time.DayOfWeek.TUESDAY
import java.time.DayOfWeek.WEDNESDAY
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId

data class SkenarioDemo(
    val kalender: Kalender,
    val checkin: Map<LocalDate, TingkatCheckin>,
    /** Example sentences shown as chips on the add screen; each has a stored extract-event response. */
    val contohKalimat: List<String>,
)

/**
 * Demo calendars, built relative to the Monday of the demo week so they never go stale.
 * Each persona's first example sentence leads to a different decision (PTD-Mobile 7.2):
 * aktivis "Bisa dengan syarat", kerja sampingan "Pertimbangkan ulang", mahasiswa baru "Aman".
 */
object DataDemo {

    fun skenario(persona: Persona, awal: LocalDate, zona: ZoneId): SkenarioDemo {
        val b = Pembangun(awal, zona)
        return when (persona) {
            Persona.AKTIVIS -> b.aktivis()
            Persona.KERJA -> b.kerja()
            Persona.MABA -> b.maba()
        }
    }

    private class Pembangun(val awal: LocalDate, val zona: ZoneId) {
        /** [hari] 0 is Monday of the demo week. */
        fun t(hari: Int, jam: String): Instant =
            awal.plusDays(hari.toLong()).atTime(LocalTime.parse(jam)).atZone(zona).toInstant()

        fun mingguan(
            id: String,
            judul: String,
            kategori: KategoriAcara,
            hari: Set<DayOfWeek>,
            mulai: String,
            selesai: String,
            lokasi: String?,
        ): Acara {
            val pertama = hari.minOf { it.value } - 1
            return Acara(
                id,
                judul,
                kategori,
                t(pertama, mulai),
                t(pertama, selesai),
                lokasi,
                aturanUlang = AturanUlang(hari),
            )
        }

        fun sekali(
            id: String,
            judul: String,
            kategori: KategoriAcara,
            hari: Int,
            mulai: String,
            selesai: String,
            lokasi: String?,
        ) = Acara(id, judul, kategori, t(hari, mulai), t(hari, selesai), lokasi)

        fun aktivis() = SkenarioDemo(
            kalender = Kalender(
                acara = listOf(
                    mingguan(
                        "a-kalkulus",
                        "Kalkulus II",
                        KategoriAcara.KULIAH,
                        setOf(MONDAY, WEDNESDAY),
                        "07:30",
                        "10:00",
                        GEDUNG_FTI,
                    ),
                    mingguan(
                        "a-strukdat",
                        "Struktur Data",
                        KategoriAcara.KULIAH,
                        setOf(TUESDAY, THURSDAY),
                        "08:00",
                        "10:30",
                        GEDUNG_FTI,
                    ),
                    mingguan(
                        "a-basdat",
                        "Basis Data",
                        KategoriAcara.KULIAH,
                        setOf(MONDAY, THURSDAY),
                        "13:00",
                        "15:30",
                        GEDUNG_FTI,
                    ),
                    mingguan(
                        "a-statistika",
                        "Statistika",
                        KategoriAcara.KULIAH,
                        setOf(WEDNESDAY),
                        "13:00",
                        "15:30",
                        GEDUNG_FTI,
                    ),
                    mingguan(
                        "a-praktikum",
                        "Praktikum Pemrograman",
                        KategoriAcara.KULIAH,
                        setOf(FRIDAY),
                        "08:00",
                        "11:00",
                        "Lab Komputer",
                    ),
                    mingguan(
                        "a-himpunan",
                        "Rapat himpunan",
                        KategoriAcara.ORGANISASI,
                        setOf(WEDNESDAY),
                        "19:00",
                        "21:00",
                        SEKRE,
                    ),
                    sekali("a-panitia", "Kepanitiaan seminar", KategoriAcara.ORGANISASI, 3, "16:00", "17:30", SEKRE),
                    sekali("a-futsal", "Futsal", KategoriAcara.PRIBADI, 5, "16:00", "18:00", "GOR Kampus"),
                ),
                tugas = listOf(
                    Tugas("a-laporan", "Laporan praktikum", t(4, "07:00"), 2.0, 3.0),
                    Tugas("a-esai", "Esai Pendidikan Kewarganegaraan", t(7, "23:59"), 5.0, 8.0),
                ),
            ),
            // Two heavy days before the demo week, so one more "kewalahan" shows the support advice.
            checkin = mapOf(
                awal.minusDays(1) to TingkatCheckin.KEWALAHAN,
                awal.minusDays(2) to TingkatCheckin.KEWALAHAN,
            ),
            contohKalimat = listOf(KALIMAT_UKM, KALIMAT_FUTSAL),
        )

        fun kerja() = SkenarioDemo(
            kalender = Kalender(
                acara = listOf(
                    mingguan(
                        "k-akuntansi",
                        "Pengantar Akuntansi",
                        KategoriAcara.KULIAH,
                        setOf(TUESDAY, WEDNESDAY),
                        "09:30",
                        "12:00",
                        GEDUNG_FE,
                    ),
                    mingguan(
                        "k-mikro",
                        "Ekonomi Mikro",
                        KategoriAcara.KULIAH,
                        setOf(WEDNESDAY),
                        "13:00",
                        "15:30",
                        GEDUNG_FE,
                    ),
                    mingguan(
                        "k-statistik",
                        "Statistika Bisnis",
                        KategoriAcara.KULIAH,
                        setOf(MONDAY, THURSDAY),
                        "08:00",
                        "10:30",
                        GEDUNG_FE,
                    ),
                    mingguan(
                        "k-shift",
                        "Shift kafe",
                        KategoriAcara.KERJA,
                        setOf(MONDAY, THURSDAY),
                        "16:00",
                        "21:00",
                        KAFE,
                    ),
                    sekali("k-klien", "Rapat klien desain", KategoriAcara.KERJA, 4, "13:00", "14:00", "Daring"),
                ),
                tugas = listOf(
                    Tugas("k-laporan-klien", "Laporan keuangan klien", t(4, "17:00"), 3.0, 4.0),
                    Tugas("k-tugas-akuntansi", "Tugas Pengantar Akuntansi", t(8, "09:00"), 2.0, 4.0),
                ),
            ),
            checkin = emptyMap(),
            contohKalimat = listOf(KALIMAT_SHIFT, KALIMAT_KELOMPOK),
        )

        fun maba() = SkenarioDemo(
            kalender = Kalender(
                acara = listOf(
                    mingguan(
                        "m-pai",
                        "Pendidikan Agama",
                        KategoriAcara.KULIAH,
                        setOf(MONDAY),
                        "08:00",
                        "09:40",
                        GEDUNG_KULIAH,
                    ),
                    mingguan(
                        "m-bahasa",
                        "Bahasa Inggris",
                        KategoriAcara.KULIAH,
                        setOf(TUESDAY, THURSDAY),
                        "10:00",
                        "11:40",
                        GEDUNG_KULIAH,
                    ),
                    mingguan(
                        "m-pengantar",
                        "Pengantar Teknologi Informasi",
                        KategoriAcara.KULIAH,
                        setOf(WEDNESDAY),
                        "13:00",
                        "15:30",
                        GEDUNG_KULIAH,
                    ),
                    mingguan(
                        "m-matematika",
                        "Matematika Dasar",
                        KategoriAcara.KULIAH,
                        setOf(FRIDAY),
                        "08:00",
                        "10:30",
                        GEDUNG_KULIAH,
                    ),
                    sekali("m-ospek", "Kumpul angkatan", KategoriAcara.ORGANISASI, 3, "16:00", "17:30", "Auditorium"),
                ),
                tugas = listOf(
                    Tugas("m-resume", "Resume kuliah umum", t(5, "20:00"), 1.0, 2.0),
                ),
            ),
            checkin = emptyMap(),
            contohKalimat = listOf(KALIMAT_FOTOGRAFI, KALIMAT_MENTORING),
        )
    }

    const val KALIMAT_UKM = "Rapat UKM Selasa dan Kamis jam 7 malam, 2 jam"
    const val KALIMAT_FUTSAL = "Latihan futsal Jumat jam 4 sore sampai jam 6"
    const val KALIMAT_SHIFT = "Shift tambahan di kafe Selasa dan Rabu jam 4 sore sampai jam 10 malam"
    const val KALIMAT_KELOMPOK = "Kerja kelompok Kamis jam 7 malam, 1 jam"
    const val KALIMAT_FOTOGRAFI = "Kumpul UKM fotografi Sabtu jam 9 pagi, 2 jam"
    const val KALIMAT_MENTORING = "Mentoring angkatan Rabu jam 4 sore sampai jam 6"

    private const val GEDUNG_FTI = "Gedung FTI"
    private const val GEDUNG_FE = "Gedung FE"
    private const val GEDUNG_KULIAH = "Gedung Kuliah Umum"
    private const val SEKRE = "Sekre himpunan"
    private const val KAFE = "Kafe dekat kampus"
}
