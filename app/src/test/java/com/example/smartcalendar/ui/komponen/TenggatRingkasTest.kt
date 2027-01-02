package com.example.smartcalendar.ui.komponen

import com.example.smartcalendar.engine.Tugas
import java.time.Instant
import java.time.ZoneId
import org.junit.Assert.assertEquals
import org.junit.Test

class TenggatRingkasTest {
    private val zona = ZoneId.of("Asia/Jakarta")

    /** Monday 28 December 2026, 07.00 in Jakarta. */
    private val sekarang = Instant.parse("2026-12-28T00:00:00Z")

    private fun teks(deadline: String) =
        Tugas("t", "Tugas", Instant.parse(deadline)).tenggatRingkas(zona, sekarang)

    @Test
    fun `hari ini hanya untuk tenggat di tanggal yang sama menurut Jakarta`() {
        assertEquals("Hari ini, 16.30", teks("2026-12-28T09:30:00Z"))
        // 23.00 UTC on the 28th is already the 29th in Jakarta.
        assertEquals("Selasa, 29 Des", teks("2026-12-28T23:00:00Z"))
        assertEquals("Lewat Minggu, 27 Des", teks("2026-12-27T09:00:00Z"))
    }
}
