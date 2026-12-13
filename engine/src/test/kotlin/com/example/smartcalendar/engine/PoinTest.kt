package com.example.smartcalendar.engine

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PoinTest {
    @Test
    fun kategoriTepatDiAmbang() {
        assertEquals(KategoriBeban.RINGAN, kategori(49))
        assertEquals(KategoriBeban.PADAT, kategori(50))
        assertEquals(KategoriBeban.PADAT, kategori(74))
        assertEquals(KategoriBeban.OVERLOAD, kategori(75))
    }

    @Test
    fun checkinMenambahPoin() {
        assertEquals(Poin(40, KategoriBeban.RINGAN), hitungPoin(40, null))
        assertEquals(Poin(40, KategoriBeban.RINGAN), hitungPoin(40, TingkatCheckin.LEGA))
        assertEquals(Poin(50, KategoriBeban.PADAT), hitungPoin(42, TingkatCheckin.LUMAYAN_PENUH))
        assertEquals(Poin(75, KategoriBeban.OVERLOAD), hitungPoin(60, TingkatCheckin.KEWALAHAN))
    }

    @Test
    fun poinDibatasiSeratus() {
        assertEquals(100, hitungPoin(95, TingkatCheckin.KEWALAHAN).nilai)
    }

    @Test
    fun saranDukunganSetelahTigaHariKewalahan() {
        val k = TingkatCheckin.KEWALAHAN
        assertTrue(perluSaranDukungan(listOf(k, k, k)))
        assertFalse(perluSaranDukungan(listOf(k, k)))
        assertFalse(perluSaranDukungan(listOf(k, null, k)))
        assertFalse(perluSaranDukungan(listOf(TingkatCheckin.LEGA, k, k, k)))
    }

    @Test
    fun nasihatDukunganMengalahkanKategori() {
        val dukungan = nasihat(KategoriBeban.RINGAN, perluDukungan = true)
        assertTrue(dukungan.contains("konseling kampus"))
        assertEquals(dukungan, nasihat(KategoriBeban.OVERLOAD, perluDukungan = true))
    }

    @Test
    fun nasihatBerbedaPerKategoriTanpaAngka() {
        val teks = KategoriBeban.entries.map { nasihat(it, perluDukungan = false) }
        assertEquals(3, teks.toSet().size)
        assertTrue(teks.none { t -> t.any { it.isDigit() } })
    }
}
