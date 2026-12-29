package com.example.smartcalendar.engine

import java.time.DayOfWeek.MONDAY
import java.time.DayOfWeek.WEDNESDAY
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SimulasiTest {
    private val sekarang = waktu(SENIN, "06:00")
    private val selasa = SENIN.plusDays(1)
    private val kamis = SENIN.plusDays(3)

    /** Monday is already the heaviest day (8 jam, skor 70), so a small draft elsewhere barely moves W. */
    private val dasar = acara("praktikum", SENIN, "08:00", "16:00")

    private fun sim(kalender: List<Acara>, vararg draf: Acara) =
        simulasi(Kalender(kalender), draf.toList(), PROFIL, sekarang)

    @Test
    fun amanBilaTidakAdaPemicu() {
        val h = sim(listOf(dasar), acara("ukm", selasa, "19:00", "21:00", status = StatusAcara.DRAF))
        assertEquals(Keputusan.AMAN, h.keputusan)
        assertTrue(h.alasan.contains(Alasan.SkorHari(selasa, 0, 18)))
        assertTrue(h.alasan.contains(Alasan.SkorMingguan(40, 41)))
        assertTrue(h.slotAlternatif.isEmpty())
    }

    @Test
    fun jedaKurangMenjadiBisaDenganSyaratDenganSlot() {
        val kuliah = acara("kuliah", kamis, "16:00", "18:00")
        val h = sim(listOf(dasar, kuliah), acara("ukm", kamis, "18:10", "20:00"))
        assertEquals(Keputusan.BISA_DENGAN_SYARAT, h.keputusan)
        assertEquals(Alasan.JedaKurang(kamis, 10, 30), h.alasan.first())
        assertTrue(h.slotAlternatif.isNotEmpty())

        val p = penjelasanTemplat(h, ZONA)
        assertEquals(
            "Bisa, dengan satu penyesuaian: jeda hari Kamis hanya 10 menit, kurang dari 30 menit.",
            p.ringkasan,
        )
        assertTrue(p.langkahSaran.first().startsWith("Coba geser ke "))
    }

    @Test
    fun slotAlternatifBebasBentrokDanTidakOverload() {
        val kuliah = acara("kuliah", kamis, "16:00", "18:00")
        val draf = acara("ukm", kamis, "17:00", "19:00")
        val h = sim(listOf(dasar, kuliah), draf)
        assertEquals(Keputusan.BISA_DENGAN_SYARAT, h.keputusan)
        assertTrue(h.alasan.first() is Alasan.BentrokKeras)
        for (slot in h.slotAlternatif) {
            val dipindah = draf.copy(mulai = slot.mulai, selesai = slot.selesai)
            val cek = simulasi(Kalender(listOf(dasar, kuliah)), listOf(dipindah), PROFIL, sekarang)
            assertTrue(cek.bentrokDraf.isEmpty())
            assertTrue(slot.skorHari < EngineConfig.AMBANG_OVERLOAD)
            assertTrue(!slot.mulai.isBefore(sekarang))
        }
        assertEquals(h.slotAlternatif.map { it.mulai.tanggal(ZONA) }.distinct().size, h.slotAlternatif.size)
    }

    @Test
    fun bentrokKerasTanpaSlotMenjadiPertimbangkanUlang() {
        val penuh = (0L..6L).map { acara("penuh$it", SENIN.plusDays(it), "07:00", "22:00") }
        val h = sim(penuh, acara("ukm", kamis, "19:00", "21:00"))
        assertEquals(Keputusan.PERTIMBANGKAN_ULANG, h.keputusan)
        assertTrue(h.slotAlternatif.isEmpty())
    }

    @Test
    fun satuHariBaruOverloadMenjadiBisaDenganSyarat() {
        val h = sim(listOf(dasar), acara("ukm", SENIN, "18:00", "20:00"))
        assertEquals(Keputusan.BISA_DENGAN_SYARAT, h.keputusan)
        assertTrue(h.alasan.contains(Alasan.HariBaruOverload(SENIN, 70, 88)))
        assertTrue(h.slotAlternatif.none { it.mulai.tanggal(ZONA) == SENIN })
    }

    @Test
    fun duaHariBaruOverloadMenjadiPertimbangkanUlang() {
        val rabu = SENIN.plusDays(2)
        val kalender = listOf(dasar, acara("praktikum2", rabu, "08:00", "16:00"))
        val ukm = acara("ukm", SENIN, "18:00", "20:00", ulang = AturanUlang(setOf(MONDAY, WEDNESDAY)))
        val h = sim(kalender, ukm)
        assertEquals(Keputusan.PERTIMBANGKAN_ULANG, h.keputusan)
        assertEquals(2, h.alasan.count { it is Alasan.HariBaruOverload })
    }

    @Test
    fun drafBerIdSamaMenggantikanAcaraLama() {
        val kuliah = acara("kuliah", kamis, "16:00", "18:00")
        val rapat = acara("rapat", kamis, "18:10", "20:00")
        val digeser = rapat.copy(mulai = waktu(SENIN.plusDays(4), "19:00"), selesai = waktu(SENIN.plusDays(4), "21:00"))
        val h = sim(listOf(dasar, kuliah, rapat), digeser)
        assertTrue(h.sebelum.bentrok.isEmpty())
        assertTrue(h.bentrokDraf.isEmpty())
        assertEquals(Keputusan.AMAN, h.keputusan)
    }

    @Test
    fun kalenderAsliTidakBerubah() {
        val kalender = Kalender(listOf(dasar))
        val salinan = kalender.copy()
        simulasi(kalender, listOf(acara("ukm", selasa, "19:00", "21:00")), PROFIL, sekarang)
        assertEquals(salinan, kalender)
    }
}
