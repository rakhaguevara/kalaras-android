package com.example.smartcalendar.engine

import java.time.Duration
import java.time.Instant
import java.time.LocalTime
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test

class SusunJadwalTest {
    private val pagiSenin = waktu(SENIN, "08:00")

    private fun langkah(vararg jam: Double) = jam.mapIndexed { i, j ->
        Langkah("L${i + 1}", i + 1, "Langkah ${i + 1}", j)
    }

    private fun rencana(h: HasilPenyusunan): List<BlokKerja> = (h as? HasilPenyusunan.Rencana)?.blok ?: run {
        fail("Harusnya muat, dapat $h")
        emptyList()
    }

    /** Invariants every successful (or partial) placement must hold. */
    private fun periksa(
        kalender: Kalender,
        blok: List<BlokKerja>,
        langkah: List<Langkah>,
        tenggat: Instant,
        sekarang: Instant,
    ) {
        val batas = tenggat.tanggal(ZONA).minusDays(EngineConfig.PENYANGGA_HARI).plusDays(1).awal(ZONA)
        for (b in blok) {
            assertTrue("mulai di masa lalu: $b", !b.mulai.isBefore(sekarang))
            assertTrue("melewati penyangga: $b", !b.selesai.isAfter(batas))
            val m = b.mulai.atZone(ZONA).toLocalTime()
            val s = b.selesai.atZone(ZONA).toLocalTime()
            assertTrue(
                "di luar jendela: $b",
                !m.isBefore(EngineConfig.JAM_SLOT_MULAI) && !s.isAfter(EngineConfig.JAM_SLOT_AKHIR) &&
                    s != LocalTime.MIDNIGHT,
            )
            val d = Duration.between(b.mulai, b.selesai)
            assertTrue("ukuran blok: $b", d >= EngineConfig.BLOK_MIN && d <= EngineConfig.BLOK_MAKS)
        }
        val urutan = langkah.associate { it.id to it.urutan }
        for (a in blok) {
            for (b in blok) {
                if (urutan.getValue(a.langkahId) < urutan.getValue(b.langkahId)) {
                    assertTrue("urutan langkah terbalik: $a sesudah $b", !a.selesai.isAfter(b.mulai))
                }
            }
        }
        val draf = blok.mapIndexed { i, b -> b.keAcaraDraf("blok$i", null).copy(status = StatusAcara.AKTIF) }
        val gabungan = Kalender(kalender.acara + draf, kalender.tugas)
        val idDraf = draf.map { it.id }.toSet()
        val minggu = blok.map { awalMinggu(it.mulai.tanggal(ZONA)) }.distinct()
        for (w in minggu) {
            val a = analisisMinggu(gabungan, w, PROFIL)
            assertTrue(
                "blok menimbulkan bentrok: ${a.bentrok}",
                a.bentrok.none { b ->
                    b.acara.any { it.id in idDraf }
                },
            )
            for (tgl in blok.map { it.mulai.tanggal(ZONA) }.filter { awalMinggu(it) == w }) {
                val h = a.hari(tgl)!!
                assertTrue("melampaui kapasitas: $h", h.totalJam <= PROFIL.kapasitasJam + 1e-9)
                assertTrue("overload: $h", h.skor < EngineConfig.AMBANG_OVERLOAD)
            }
        }
    }

    @Test
    fun muatPadaKalenderKosong() {
        val l = langkah(4.0, 6.5, 3.0)
        val tenggat = waktu(SENIN.plusDays(4), "23:59")
        val blok = rencana(susunJadwal(Kalender(), l, tenggat, PROFIL, pagiSenin))
        periksa(Kalender(), blok, l, tenggat, pagiSenin)
        assertEquals(4.0 + 6.5 + 3.0, blok.sumOf { Duration.between(it.mulai, it.selesai).jam() }, 1e-9)
    }

    @Test
    fun ukuranBlokTidakMenyisakanPotonganKecil() {
        val m = { n: Long -> Duration.ofMinutes(n) }
        assertEquals(m(180), ukuranBlok(m(600), m(390)))
        assertEquals(m(60), ukuranBlok(m(240), m(60)))
        // 100 menit dari sisa 120 akan menyisakan 20 menit, jadi dipotong ke 75 (sisa 45).
        assertEquals(m(75), ukuranBlok(m(100), m(120)))
        assertEquals(null, ukuranBlok(m(30), m(120)))
        assertEquals(m(45), ukuranBlok(m(60), m(90))) // 45 + 45, bukan 60 + 30
        assertEquals(m(45), durasiLangkah(Langkah("a", 1, "a", 0.5)))
        assertEquals(m(135), durasiLangkah(Langkah("b", 1, "b", 2.1)))
    }

    @Test
    fun blokMenyesuaikanSisaRuangHarian() {
        // Tiap hari kuliah 4 jam, jadi sisa 4 jam per hari; 13,5 jam kerja muat di Senin sampai Kamis.
        val kalender = Kalender((0L..4L).map { acara("kuliah$it", SENIN.plusDays(it), "08:00", "12:00") })
        val l = listOf(Langkah("L1", 1, "Riset", 4.0), Langkah("L2", 2, "Draf", 6.5), Langkah("L3", 3, "Revisi", 3.0))
        val tenggat = waktu(SENIN.plusDays(4), "23:59")
        val blok = rencana(susunJadwal(kalender, l, tenggat, PROFIL, pagiSenin))
        periksa(kalender, blok, l, tenggat, pagiSenin)
        for (x in l) {
            assertEquals(
                x.durasiJam,
                blok.filter {
                    it.langkahId == x.id
                }.sumOf { Duration.between(it.mulai, it.selesai).jam() },
                1e-9,
            )
        }
    }

    @Test
    fun tenggatLusaHanyaHariIni() {
        val l = langkah(2.0, 2.0)
        val tenggat = waktu(SENIN.plusDays(1), "23:59")
        val blok = rencana(susunJadwal(Kalender(), l, tenggat, PROFIL, pagiSenin))
        periksa(Kalender(), blok, l, tenggat, pagiSenin)
        assertTrue(blok.all { it.mulai.tanggal(ZONA) == SENIN })
    }

    @Test
    fun tenggatTerlaluDekatTidakMuatSemua() {
        val h = susunJadwal(Kalender(), langkah(1.0, 3.0), waktu(SENIN, "23:00"), PROFIL, pagiSenin)
        h as HasilPenyusunan.TidakMuat
        assertEquals(4.0, h.kekuranganJam, 1e-9)
        assertEquals(listOf("L1", "L2"), h.langkahTidakMuat)
    }

    @Test
    fun tidakMuatMenampilkanKekuranganTanpaMemaksa() {
        val l = langkah(5.0, 5.0, 5.0, 5.0)
        val tenggat = waktu(SENIN.plusDays(2), "23:59")
        val h = susunJadwal(Kalender(), l, tenggat, PROFIL, pagiSenin)
        h as HasilPenyusunan.TidakMuat
        assertTrue(h.kekuranganJam >= 4.0)
        assertTrue(h.langkahTidakMuat.isNotEmpty())
        assertNotNull(h.hariTerpadat)
        periksa(Kalender(), h.blokTerpasang, l, tenggat, pagiSenin)
    }

    @Test
    fun kalenderPenuhTidakMuat() {
        val penuh = Kalender((0L..6L).map { acara("penuh$it", SENIN.plusDays(it), "07:00", "22:00") })
        val h = susunJadwal(penuh, langkah(2.0), waktu(SENIN.plusDays(5), "23:59"), PROFIL, pagiSenin)
        h as HasilPenyusunan.TidakMuat
        assertEquals(2.0, h.kekuranganJam, 1e-9)
        assertTrue(h.blokTerpasang.isEmpty())
    }

    @Test
    fun hampirMuatMemakaiSeluruhSisaKapasitas() {
        val kalender =
            Kalender(listOf(acara("k1", SENIN, "08:00", "10:00"), acara("k2", SENIN.plusDays(1), "08:00", "10:00")))
        val l = langkah(3.0, 3.0, 3.0, 3.0)
        val tenggat = waktu(SENIN.plusDays(2), "23:59")
        val blok = rencana(susunJadwal(kalender, l, tenggat, PROFIL, pagiSenin))
        periksa(kalender, blok, l, tenggat, pagiSenin)
        assertEquals(12.0, blok.sumOf { Duration.between(it.mulai, it.selesai).jam() }, 1e-9)
    }

    @Test
    fun acaraMelewatiTengahMalamMenjagaIstirahat() {
        val kalender = Kalender(listOf(acara("lembur", SENIN, "20:00", "01:00")))
        val l = langkah(2.0, 2.0)
        val tenggat = waktu(SENIN.plusDays(2), "23:59")
        val blok = rencana(susunJadwal(kalender, l, tenggat, PROFIL, pagiSenin))
        periksa(kalender, blok, l, tenggat, pagiSenin)
        val pagiSelasa = blok.filter { it.mulai.tanggal(ZONA) == SENIN.plusDays(1) }
        assertTrue(pagiSelasa.all { !it.mulai.isBefore(waktu(SENIN.plusDays(1), "09:00")) })
    }

    @Test
    fun mulaiDariSekarangBukanPagiHari() {
        val malam = waktu(SENIN, "20:30")
        val tenggat = waktu(SENIN.plusDays(1), "23:59")
        val muat = rencana(susunJadwal(Kalender(), langkah(1.0), tenggat, PROFIL, malam))
        assertEquals(waktu(SENIN, "21:00"), muat.single().mulai)

        val h = susunJadwal(Kalender(), langkah(2.0), tenggat, PROFIL, malam)
        assertTrue(h is HasilPenyusunan.TidakMuat)
    }

    @Test
    fun hariDenganSkorTerendahDidahulukan() {
        val tenggat = waktu(SENIN.plusDays(4), "23:59")
        val rabuBerat = acara("berat", SENIN.plusDays(2), "08:00", "14:00")
        val blok1 = rencana(susunJadwal(Kalender(listOf(rabuBerat)), langkah(2.0), tenggat, PROFIL, pagiSenin))
        assertEquals(SENIN.plusDays(3), blok1.single().mulai.tanggal(ZONA)) // tie at 0 -> later day (Thu)

        val kamisBerat = acara("berat2", SENIN.plusDays(3), "08:00", "14:00")
        val blok2 =
            rencana(susunJadwal(Kalender(listOf(rabuBerat, kamisBerat)), langkah(2.0), tenggat, PROFIL, pagiSenin))
        assertEquals(SENIN.plusDays(1), blok2.single().mulai.tanggal(ZONA))
    }

    @Test
    fun banyakLangkahTetapUrutDanAman() {
        val kalender = Kalender(
            (0L..4L).flatMap { d ->
                listOf(
                    acara("pagi$d", SENIN.plusDays(d), "07:30", "10:00", lokasi = "Kampus"),
                    acara("siang$d", SENIN.plusDays(d), "13:00", "15:30", lokasi = "Kampus"),
                )
            } + acara("rapat", SENIN.plusDays(2), "19:00", "21:00", lokasi = "Sekre"),
        )
        val l = langkah(3.0, 5.0, 4.0, 2.0, 1.5, 2.5)
        val tenggat = waktu(SENIN.plusDays(11), "12:00")
        val blok = rencana(susunJadwal(kalender, l, tenggat, PROFIL, pagiSenin))
        periksa(kalender, blok, l, tenggat, pagiSenin)
    }

    @Test
    fun blokMenjadiDrafBertugas() {
        val b = BlokKerja("L1", "Riset", waktu(SENIN, "10:00"), waktu(SENIN, "12:00")).keAcaraDraf("x", "t1")
        assertEquals(StatusAcara.DRAF, b.status)
        assertEquals(KategoriAcara.TUGAS, b.kategori)
        assertEquals("t1", b.tugasId)
    }
}
