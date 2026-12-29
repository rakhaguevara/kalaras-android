package com.example.smartcalendar.engine

import java.time.DayOfWeek.THURSDAY
import java.time.DayOfWeek.TUESDAY
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class AturanUlangTest {
    @Test
    fun parseDanTulisUlang() {
        val a = AturanUlang.parse("RRULE:FREQ=WEEKLY;BYDAY=TH,TU;UNTIL=20270131")!!
        assertEquals(setOf(TUESDAY, THURSDAY), a.hari)
        assertEquals(LocalDate.of(2027, 1, 31), a.sampai)
        assertEquals("FREQ=WEEKLY;BYDAY=TU,TH;UNTIL=20270131", a.keRrule())
    }

    @Test
    fun aturanDiLuarSubsetDitolak() {
        assertNull(AturanUlang.parse("FREQ=DAILY"))
        assertNull(AturanUlang.parse("FREQ=WEEKLY"))
        assertNull(AturanUlang.parse("FREQ=WEEKLY;BYDAY=XX"))
        assertNull(AturanUlang.parse("FREQ=WEEKLY;BYDAY=MO;UNTIL=bukan-tanggal"))
    }

    @Test
    fun ekspansiMingguanMengikutiHariDanBatas() {
        val rapat =
            acara(
                "rapat",
                SENIN.plusDays(1),
                "19:00",
                "21:00",
                ulang = AturanUlang(setOf(TUESDAY, THURSDAY), SENIN.plusDays(8)),
            )
        val hasil = ekspansi(listOf(rapat), SENIN, SENIN.plusDays(13), ZONA)
        // Tue 15, Thu 17, Tue 22; Thu 24 is after UNTIL.
        assertEquals(listOf("rapat@2026-12-15", "rapat@2026-12-17", "rapat@2026-12-22"), hasil.map { it.id })
        assertEquals(waktu(SENIN.plusDays(3), "19:00"), hasil[1].mulai)
        assertEquals("rapat", hasil[1].idInduk)
        assertNull(hasil[1].aturanUlang)
    }

    @Test
    fun acaraTunggalDiLuarRentangTidakIkut() {
        val a = acara("a", SENIN.minusDays(3), "08:00", "10:00")
        assertEquals(0, ekspansi(listOf(a), SENIN, SENIN.plusDays(6), ZONA).size)
    }
}
