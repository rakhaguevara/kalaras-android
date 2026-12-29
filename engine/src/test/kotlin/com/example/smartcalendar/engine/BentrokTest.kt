package com.example.smartcalendar.engine

import java.time.Duration
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BentrokTest {
    private fun deteksi(vararg a: Acara) = deteksiBentrok(a.toList(), PROFIL)

    @Test
    fun irisanWaktuAdalahBentrokKeras() {
        val b = deteksi(acara("a", SENIN, "08:00", "10:00"), acara("b", SENIN, "09:30", "11:00"))
        val keras = b.filterIsInstance<Bentrok.Keras>().single()
        assertEquals(Duration.ofMinutes(30), keras.irisan)
    }

    @Test
    fun bersambungTanpaIrisanBukanKerasTetapiJedaKurang() {
        val b = deteksi(acara("a", SENIN, "08:00", "10:00"), acara("b", SENIN, "10:00", "11:00"))
        assertTrue(b.none { it is Bentrok.Keras })
        assertEquals(Duration.ZERO, b.filterIsInstance<Bentrok.JedaKurang>().single().jeda)
    }

    @Test
    fun jedaTepatTigaPuluhMenitAman() {
        assertTrue(deteksi(acara("a", SENIN, "08:00", "10:00"), acara("b", SENIN, "10:30", "11:00")).isEmpty())
    }

    @Test
    fun jedaDuaPuluhSembilanMenitLunak() {
        val b = deteksi(acara("a", SENIN, "08:00", "10:00"), acara("b", SENIN, "10:29", "11:00"))
        assertEquals(Duration.ofMinutes(29), b.filterIsInstance<Bentrok.JedaKurang>().single().jeda)
    }

    @Test
    fun lokasiBerbedaMenambahWaktuTransit() {
        val a = acara("a", SENIN, "08:00", "10:00", lokasi = "Gedung A")
        val b = acara("b", SENIN, "10:45", "11:00", lokasi = "Gedung B")
        val jeda = deteksi(a, b).filterIsInstance<Bentrok.JedaKurang>().single()
        assertEquals(Duration.ofMinutes(60), jeda.minimum)
        assertTrue(deteksi(a, b.copy(lokasi = "gedung a ")).isEmpty())
    }

    @Test
    fun acaraPendekDiDalamAcaraPanjangTidakMenyembunyikanJeda() {
        val panjang = acara("panjang", SENIN, "08:00", "12:00")
        val pendek = acara("pendek", SENIN, "09:00", "10:00")
        val berikut = acara("berikut", SENIN, "12:10", "13:00")
        val jeda = deteksi(panjang, pendek, berikut).filterIsInstance<Bentrok.JedaKurang>().single()
        assertEquals("panjang", jeda.sebelum.id)
        assertEquals(Duration.ofMinutes(10), jeda.jeda)
    }

    @Test
    fun istirahatTerpotongDicatatPadaHariAcaraMalam() {
        // Tidur 7 jam + persiapan 1 jam = 8 jam; 23.00 ke 06.30 hanya 7,5 jam.
        val b = deteksi(acara("malam", SENIN, "21:00", "23:00"), acara("pagi", SENIN.plusDays(1), "06:30", "08:00"))
        val ist = b.filterIsInstance<Bentrok.IstirahatTerpotong>().single()
        assertEquals(SENIN, ist.tanggal)
        assertEquals(Duration.ofMinutes(450), ist.jarak)
    }

    @Test
    fun istirahatTepatDelapanJamAman() {
        assertTrue(
            deteksi(
                acara("malam", SENIN, "21:00", "23:00"),
                acara("pagi", SENIN.plusDays(1), "07:00", "08:00"),
            ).isEmpty(),
        )
    }

    @Test
    fun acaraMelewatiTengahMalamTetapDiperiksa() {
        val b = deteksi(acara("lembur", SENIN, "22:00", "01:00"), acara("pagi", SENIN.plusDays(1), "07:00", "08:00"))
        assertEquals(Duration.ofHours(6), b.filterIsInstance<Bentrok.IstirahatTerpotong>().single().jarak)
    }
}
