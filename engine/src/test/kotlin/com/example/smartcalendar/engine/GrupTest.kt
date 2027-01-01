package com.example.smartcalendar.engine

import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GrupTest {
    private fun rentang(mulai: String, selesai: String, hari: LocalDate = SENIN) =
        Rentang(waktu(hari, mulai), waktu(hari, selesai))

    private fun sibuk(vararg isi: Rentang) = blokSibuk(isi.toList(), SENIN, ZONA)

    @Test
    fun `jam sibuk dibulatkan keluar ke 30 menit dan blok yang berimpit digabung`() {
        assertEquals(
            listOf(rentang("07:00", "07:30"), rentang("09:00", "12:00"), rentang("21:30", "22:00")),
            sibuk(
                rentang("06:00", "07:10"),
                rentang("10:45", "11:40"),
                rentang("09:05", "10:30"),
                rentang("21:45", "23:00"),
                rentang("22:30", "23:30"),
            ),
        )
    }

    @Test
    fun `AC-34 pita bersama hanya waktu kosong semua yang berbagi dan minimal satu jam`() {
        val aku = sibuk(rentang("07:00", "07:30"), rentang("09:00", "11:30"), rentang("13:00", "15:00"))
        val teman = sibuk(rentang("07:30", "11:00"), rentang("13:30", "21:30"))
        // 21:30-22:00 is free for both, but shorter than an hour.
        assertEquals(listOf(rentang("11:30", "13:00")), kosongBersama(listOf(aku, teman), SENIN, ZONA))
    }

    @Test
    fun `AC-35 satu orang yang berbagi tidak menghasilkan waktu bersama`() {
        assertTrue(kosongBersama(listOf(sibuk()), SENIN, ZONA).isEmpty())
        assertEquals(listOf(rentang("07:00", "22:00")), kosongBersama(listOf(sibuk(), sibuk()), SENIN, ZONA))
    }

    @Test
    fun `waktu lain melewati hari ajakan dan hari yang bertabrakan`() {
        val selasa = SENIN.plusDays(1)
        val rabu = SENIN.plusDays(2)
        val kalender = Kalender(listOf(acara("rapat", rabu, "10:30", "12:00")))
        val hasil = waktuLain(kalender, rentang("10:00", "11:00", selasa), waktu(SENIN, "07:00"), ZONA)
        assertEquals(listOf(3L, 4L, 5L).map { rentang("10:00", "11:00", SENIN.plusDays(it)) }, hasil)
    }
}
