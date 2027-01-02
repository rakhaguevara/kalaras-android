package com.example.smartcalendar.ui.komponen

import org.junit.Assert.assertEquals
import org.junit.Test

class PemandanganTest {
    @Test
    fun `tema terang mengikuti jam dan tidak pernah malam`() {
        val perJam = (0..23).associateWith { waktuLangit(it, gelap = false) }
        assertEquals(WaktuLangit.PAGI, perJam[9])
        assertEquals(WaktuLangit.SIANG, perJam[10])
        assertEquals(WaktuLangit.SIANG, perJam[14])
        assertEquals(WaktuLangit.SORE, perJam[15])
        assertEquals(false, WaktuLangit.MALAM in perJam.values)
    }

    @Test
    fun `tema gelap selalu malam`() {
        assertEquals(setOf(WaktuLangit.MALAM), (0..23).map { waktuLangit(it, gelap = true) }.toSet())
    }

    @Test
    fun `setiap pemandangan punya empat gambar sendiri`() {
        val gambar = Pemandangan.entries.flatMap { p -> WaktuLangit.entries.map(p::gambar) }
        assertEquals(20, gambar.toSet().size)
    }
}
