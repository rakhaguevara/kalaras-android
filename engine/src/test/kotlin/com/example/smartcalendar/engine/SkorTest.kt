package com.example.smartcalendar.engine

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class SkorTest {
    private fun minggu(vararg a: Acara, tugas: List<Tugas> = emptyList(), profil: ProfilKapasitas = PROFIL) =
        analisisMinggu(Kalender(a.toList(), tugas), SENIN, profil)

    @Test
    fun rasioBebanSaja() {
        // 4 jam / 8 jam = 0,5 -> 35
        val h = minggu(acara("a", SENIN, "08:00", "12:00")).hari(SENIN)!!
        assertEquals(0.5, h.r, 1e-9)
        assertEquals(35, h.skor)
        assertEquals(KategoriBeban.RINGAN, h.kategori)
    }

    @Test
    fun jamTugasDanTransitIkutDihitung() {
        val h = minggu(
            acara("kuliah", SENIN, "08:00", "10:00", lokasi = "A"),
            acara("kerja", SENIN, "11:00", "13:00", kategori = KategoriAcara.TUGAS, lokasi = "B"),
        ).hari(SENIN)!!
        assertEquals(2.0, h.jamTerikat, 1e-9)
        assertEquals(2.0, h.jamTugas, 1e-9)
        assertEquals(0.5, h.jamTransit, 1e-9)
        assertEquals(39, h.skor) // 70 * 4.5/8 = 39.375
    }

    @Test
    fun jedaKurangMenambahJ() {
        val h = minggu(
            acara("a", SENIN, "08:00", "09:00"),
            acara("b", SENIN, "09:10", "10:00"),
            acara("c", SENIN, "10:10", "11:00"),
        ).hari(SENIN)!!
        assertEquals(2.0 / 3.0, h.j, 1e-9)
    }

    @Test
    fun istirahatTerpotongMenambahM() {
        val a = minggu(acara("malam", SENIN, "21:00", "23:00"), acara("pagi", SENIN.plusDays(1), "06:00", "07:00"))
        assertEquals(1.0, a.hari(SENIN)!!.m, 1e-9)
        assertEquals(0.0, a.hari(SENIN.plusDays(1))!!.m, 1e-9)
    }

    @Test
    fun deadlineTanpaSlotMenambahQ() {
        val deadline = Tugas("t1", "Laporan", waktu(SENIN.plusDays(1), "23:59"))
        val a = minggu(tugas = listOf(deadline))
        assertEquals(0.5, a.hari(SENIN)!!.q, 1e-9)
        assertEquals(0.0, a.hari(SENIN.plusDays(2))!!.q, 1e-9)

        val berslot = minggu(
            acara("kerja", SENIN, "13:00", "14:00", kategori = KategoriAcara.TUGAS, tugasId = "t1"),
            tugas = listOf(deadline),
        )
        assertEquals(0.0, berslot.hari(SENIN)!!.q, 1e-9)
    }

    @Test
    fun jamDibagiSaatMelewatiTengahMalam() {
        val a = minggu(acara("lembur", SENIN, "22:00", "02:00"))
        assertEquals(2.0, a.hari(SENIN)!!.jamTerikat, 1e-9)
        assertEquals(2.0, a.hari(SENIN.plusDays(1))!!.jamTerikat, 1e-9)
    }

    @Test
    fun skorDibatasiSeratus() {
        assertEquals(100, minggu(acara("a", SENIN, "06:00", "22:00")).hari(SENIN)!!.skor)
    }

    @Test
    fun kapasitasPenggunaMengubahSkor() {
        val a = acara("a", SENIN, "08:00", "12:00")
        assertEquals(70, minggu(a, profil = ProfilKapasitas(kapasitasJam = 4.0)).hari(SENIN)!!.skor)
    }

    @Test
    fun skorMingguanSetengahRataSetengahMaks() {
        // Senin 70 (8 jam), hari lain 0 -> 0.5*10 + 0.5*70 = 40
        assertEquals(40, minggu(acara("a", SENIN, "08:00", "16:00")).skor)
    }

    private fun rincian(tgl: LocalDate, skor: Int) = RincianSkor(tgl, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, skor)

    @Test
    fun mingguRawan() {
        val hari = (0L..6L).map { SENIN.plusDays(it) }
        assertTrue(mingguRawan(hari.mapIndexed { i, d -> rincian(d, if (i == 1 || i == 4) 80 else 10) }))
        assertTrue(mingguRawan(hari.mapIndexed { i, d -> rincian(d, if (i in 2..4) 50 else 10) }))
        assertFalse(mingguRawan(hari.mapIndexed { i, d -> rincian(d, if (i == 2 || i == 4) 60 else 10) }))
        assertFalse(mingguRawan(hari.mapIndexed { i, d -> rincian(d, if (i == 3) 90 else 49) }))
    }
}
