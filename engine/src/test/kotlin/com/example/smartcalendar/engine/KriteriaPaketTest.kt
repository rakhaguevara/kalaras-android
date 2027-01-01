package com.example.smartcalendar.engine

import java.time.DayOfWeek
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Acceptance criteria (AC) and reference scores from the tugas akhir PRD, sections 7.12 and 8. */
class KriteriaPaketTest {
    private val kamis = SENIN.plusDays(3)
    private val pagi = waktu(SENIN, "07:00")

    private fun kalender(vararg acara: Acara, tugas: List<Tugas> = emptyList()) = Kalender(acara.toList(), tugas)

    @Test
    fun `AC-24 tujuh skor hari menjadi skor minggu 49 Ringan`() {
        val minggu = listOf(39, 44, 23, 65, 44, 13, 0).mapIndexed { indeks, skor ->
            RincianSkor(SENIN.plusDays(indeks.toLong()), 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, skor)
        }
        assertEquals(49, skorMingguan(minggu))
        assertEquals(KategoriBeban.RINGAN, kategori(49))
        assertEquals(KategoriBeban.PADAT, minggu[3].kategori)
    }

    @Test
    fun `skor Kamis 65 menjadi 86 seperti layar acuan`() {
        val dasar = kalender(
            acara("rpl", kamis, "08:30", "10:30", lokasi = "FTI"),
            acara("asistensi", kamis, "13:00", "14:30", lokasi = "Lab"),
            acara("divisi", kamis, "16:30", "18:50", lokasi = "Sekre"),
            tugas = listOf(Tugas("laporan", "Laporan", waktu(kamis.plusDays(1), "12:00"))),
        )
        val hasil = simulasi(dasar, listOf(acara("ukm", kamis, "19:00", "21:00", lokasi = "Sekre")), PROFIL, pagi)
        assertEquals(65, hasil.sebelum.hari(kamis)?.skor)
        assertEquals(86, hasil.sesudah.hari(kamis)?.skor)
    }

    @Test
    fun `AC-01 kelebihan kapasitas disebut dan kartu tidak menulis aman`() {
        val hasil = simulasi(
            kalender(acara("kuliah", kamis, "08:00", "15:00")),
            listOf(acara("ajakan", kamis, "16:00", "18:00")),
            PROFIL,
            pagi,
        )
        val alasan = hasil.alasan.filterIsInstance<Alasan.KapasitasTerlewati>().single()
        assertEquals("Kamis jadi 9 dari 8 jam, lewat 1 jam.", kalimat(alasan, ZONA))
        assertNotEquals(Keputusan.AMAN, hasil.keputusan)
    }

    @Test
    fun `AC-02 selesai 23_30 lalu kelas 06_30 memotong tidur`() {
        val larut = kalender(
            acara("rapat", SENIN, "21:30", "23:30"),
            acara("kelas", SENIN.plusDays(1), "06:30", "08:00"),
        )
        val pet = keadaanPet(larut, SENIN, PROFIL)
        assertNotNull(pet.tidurKurang)
        assertEquals(SuasanaPet.MENGANTUK, pet.suasana)
    }

    @Test
    fun `AC-03 baseline lima isian tidak menyebut lebih berat tetapi tetap memperingatkan`() {
        val isian = (1L..5L).associate { SENIN.minusDays(it) to TingkatCheckin.RINGAN }
        assertNull(lebihBeratDariBiasanya(isian, SENIN))
        assertEquals(TingkatPeringatan.PERINGATAN, tingkatPeringatan(true, null))
        assertEquals(TingkatPeringatan.PERINGATAN_KUAT, tingkatPeringatan(true, true))
        assertEquals(TingkatPeringatan.CATATAN, tingkatPeringatan(false, true))
        assertEquals(TingkatPeringatan.TIDAK_ADA, tingkatPeringatan(false, null))
    }

    @Test
    fun `baseline menyala tepat satu poin di atas median pribadi`() {
        fun riwayat(terbaru: TingkatCheckin) = (0L..9L).associate {
            SENIN.minusDays(it) to if (it < 3) terbaru else TingkatCheckin.RINGAN
        }
        assertEquals(true, lebihBeratDariBiasanya(riwayat(TingkatCheckin.SEDANG), SENIN))
        assertEquals(false, lebihBeratDariBiasanya(riwayat(TingkatCheckin.RINGAN), SENIN))
    }

    @Test
    fun `AC-13 kartu pagi menyebut jam terisi, tenggat terdekat, dan waktu kosong terpanjang`() {
        val jauh = Tugas("esai", "Esai", waktu(SENIN.plusDays(6), "12:00"))
        val dekat = Tugas("lab", "Laporan lab", waktu(SENIN.plusDays(1), "12:00"))
        val jadwal = kalender(
            acara("a", SENIN, "08:00", "11:00"),
            acara("b", SENIN, "17:00", "20:00"),
            tugas = listOf(jauh, dekat),
        )
        val ringkas = ringkasHari(jadwal, SENIN, PROFIL, pagi)
        assertEquals(6.0, ringkas.jamTerisi, 0.001)
        assertEquals(dekat, ringkas.tenggatTerdekat)
        assertEquals(Rentang(waktu(SENIN, "11:00"), waktu(SENIN, "17:00")), ringkas.kosong)
    }

    @Test
    fun `AC-32 pet segar hari ini dan mengantuk untuk besok`() {
        val besok = SENIN.plusDays(1)
        val jadwal = kalender(acara("ini", SENIN, "08:00", "14:00"), acara("besok", besok, "09:00", "18:00"))
        assertEquals(SuasanaPet.SEGAR, keadaanPet(jadwal, SENIN, PROFIL).suasana) // exactly 75%
        assertEquals(SuasanaPet.MENGANTUK, keadaanPet(jadwal, besok, PROFIL).suasana)
        assertFalse(keadaanPet(Kalender(), SENIN, PROFIL).adaJadwal)
        assertEquals(SuasanaPet.BIASA, keadaanPet(Kalender(), SENIN, PROFIL).suasana)
    }

    @Test
    fun `AC-25 blok tugas bertenggat pekan depan disarankan pindah dari hari 9 jam`() {
        val tenggat = waktu(SENIN.plusDays(8), "12:00")
        val jadwal = kalender(
            acara("kelas", kamis, "08:00", "15:00", ulang = AturanUlang(setOf(DayOfWeek.THURSDAY))),
            acara("kerja", kamis, "16:00", "18:00", KategoriAcara.TUGAS, tugasId = "esai"),
            tugas = listOf(Tugas("esai", "Esai", tenggat)),
        )
        val saran = requireNotNull(saranRingankan(jadwal, kamis, PROFIL, pagi))
        assertEquals("kerja", saran.acara.id)
        assertEquals(9.0, saran.jamSebelum, 0.001)
        assertEquals(7.0, saran.jamSesudah, 0.001)
        assertTrue(saran.skorSesudah < saran.skorSebelum)
        assertFalse(saran.selesai.isAfter(tenggat))
    }

    @Test
    fun `kelas dan tugas yang tenggatnya hari itu tidak disarankan pindah`() {
        assertNull(saranRingankan(kalender(acara("kelas", kamis, "08:00", "18:00")), kamis, PROFIL, pagi))
        val mepet = kalender(
            acara("kerja", SENIN, "16:00", "18:00", KategoriAcara.TUGAS, tugasId = "esai"),
            tugas = listOf(Tugas("esai", "Esai", waktu(SENIN, "20:00"))),
        )
        assertNull(saranRingankan(mepet, SENIN, PROFIL, pagi))
    }

    @Test
    fun `AC-26 realisasi 8 dari 11 mengusulkan kapasitas 7 jam`() {
        val acara = (1..11).map { acara("a$it", SENIN, "08:00", "09:00") }
        val realisasi = hitungRealisasi(acara, setOf("a1", "a2", "a3"))
        assertEquals(73, realisasi.persen)
        assertEquals(7.0, usulKapasitas(realisasi, 8.0))
        assertNull(usulKapasitas(realisasi, 4.0))
        assertNull(usulKapasitas(hitungRealisasi(acara.take(4), setOf("a1", "a2")), 8.0))
        assertNull(usulKapasitas(hitungRealisasi(acara.take(5), setOf("a1")), 8.0)) // exactly 80%
    }

    @Test
    fun `AC-21 mencentang langkah terakhir menyelesaikan tugas dan bisa dibatalkan`() {
        val langkah = listOf(LangkahTugas("1", "a", true), LangkahTugas("2", "b", true), LangkahTugas("3", "c"))
        val tugas = Tugas("t", "Laporan", pagi, langkah = langkah)
        assertEquals(67, tugas.kemajuanPersen)
        assertEquals(TahapTugas.BERJALAN, tugas.tahap)
        val selesai = tugas.centang("3")
        assertEquals(100, selesai.kemajuanPersen)
        assertEquals(TahapTugas.SELESAI, selesai.tahap)
        assertEquals(TahapTugas.BERJALAN, selesai.centang("3").tahap)
    }

    @Test
    fun `AC-29 waktu pengerjaan yang lewat tanpa dicentang ditandai`() {
        val jadwal = kalender(
            acara("kerja", SENIN, "13:00", "15:00", KategoriAcara.TUGAS, tugasId = "t"),
            tugas = listOf(Tugas("t", "Laporan", waktu(kamis, "12:00"))),
        )
        assertEquals(emptyList<Acara>(), blokTerlewat(jadwal, waktu(SENIN, "14:59")))
        assertEquals(listOf("kerja"), blokTerlewat(jadwal, waktu(SENIN, "15:01")).map { it.id })
    }

    @Test
    fun `peta semester memuat 16 minggu berurutan`() {
        val peta = petaSemester(Kalender(), SENIN.plusDays(2), PROFIL)
        assertEquals(List(16) { SENIN.plusWeeks(it.toLong()) }, peta.map { it.awal })
    }
}
