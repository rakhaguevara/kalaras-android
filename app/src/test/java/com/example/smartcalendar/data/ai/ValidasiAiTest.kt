package com.example.smartcalendar.data.ai

import com.example.smartcalendar.engine.Acara
import com.example.smartcalendar.engine.HasilSimulasi
import com.example.smartcalendar.engine.Kalender
import com.example.smartcalendar.engine.KategoriAcara
import com.example.smartcalendar.engine.Keputusan
import com.example.smartcalendar.engine.ProfilKapasitas
import com.example.smartcalendar.engine.StatusAcara
import com.example.smartcalendar.engine.langkahGenerik
import com.example.smartcalendar.engine.penjelasanTemplat
import com.example.smartcalendar.engine.simulasi
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ValidasiAiTest {
    private val zona = ZoneId.of("Asia/Jakarta")

    private fun <T> parse(serializer: kotlinx.serialization.KSerializer<T>, json: String): T =
        JsonAi.decodeFromString(serializer, json)

    // extract-event

    @Test
    fun extractEventContohPtd() {
        val r =
            parse(
                ExtractEventResponse.serializer(),
                """
            {"acara":[{"judul":"Rapat divisi","kategori":"organisasi","mulai":"2026-11-25T19:00:00+07:00",
            "selesai":"2026-11-25T21:00:00+07:00","aturan_ulang":null,"lokasi":"Gedung Kuliah","keyakinan":0.9,
            "catatan":null}],"perlu_konfirmasi":["selesai"]}
        """,
            )
        val d = validasiExtractEvent(r).single()
        assertEquals(KategoriAcara.ORGANISASI, d.kategori)
        assertEquals(setOf("selesai"), d.perluKonfirmasi)
        val acara = d.keAcara("a1")!!
        assertEquals(StatusAcara.DRAF, acara.status)
        assertEquals(LocalDateTime.of(2026, 11, 25, 19, 0), acara.mulai.atZone(zona).toLocalDateTime())
    }

    @Test
    fun extractEventBidangTidakPastiDitandaiBukanDitebak() {
        val r =
            parse(
                ExtractEventResponse.serializer(),
                """
            {"acara":[
              {"judul":"Rapat","kategori":"rapat","mulai":"besok","selesai":null},
              {"judul":" ","kategori":"kuliah","mulai":"2026-11-25T10:00:00+07:00","selesai":"2026-11-25T09:00:00+07:00"},
              {"judul":"UKM","kategori":"organisasi","mulai":"2026-11-25T19:00:00+07:00","selesai":"2026-11-25T21:00:00+07:00","aturan_ulang":"FREQ=MONTHLY"}
            ]}
        """,
            )
        val (a, b, c) = validasiExtractEvent(r)
        assertEquals(setOf("kategori", "mulai", "selesai"), a.perluKonfirmasi)
        assertNull(a.keAcara("a"))
        assertEquals(setOf("judul", "selesai"), b.perluKonfirmasi)
        assertNull(b.selesai)
        assertEquals(setOf("aturan_ulang"), c.perluKonfirmasi)
        assertNull(c.aturanUlang)
    }

    // breakdown-activity

    @Test
    fun breakdownContohPtd() {
        val r =
            parse(
                BreakdownResponse.serializer(),
                """
            {"langkah":[
              {"urutan":2,"judul":"Draf pertama","estimasi_jam_min":5,"estimasi_jam_maks":8},
              {"urutan":1,"judul":"Riset dan kerangka","estimasi_jam_min":3,"estimasi_jam_maks":5},
              {"urutan":3,"judul":"Revisi dan pengiriman","estimasi_jam_min":2,"estimasi_jam_maks":4}
            ],"catatan":null}
        """,
            )
        val langkah = (validasiBreakdown(r) as HasilValidasi.Sah).nilai
        assertEquals(listOf("Riset dan kerangka", "Draf pertama", "Revisi dan pengiriman"), langkah.map { it.judul })
        assertEquals(listOf(1, 2, 3), langkah.map { it.urutan })
        assertEquals(4.0, langkah[0].keLangkah("x").durasiJam, 1e-9)
    }

    @Test
    fun breakdownDiLuarKontrakDitolak() {
        val satu = BreakdownResponse(listOf(LangkahDto(1, "Semua", 1.0, 2.0)))
        assertTrue(validasiBreakdown(satu) is HasilValidasi.Tolak)
        val terbalik = BreakdownResponse(listOf(LangkahDto(1, "A", 5.0, 2.0), LangkahDto(2, "B", 1.0, 2.0)))
        assertTrue(validasiBreakdown(terbalik) is HasilValidasi.Tolak)
        val nol = BreakdownResponse(listOf(LangkahDto(1, "A", 0.0, 2.0), LangkahDto(2, "B", 1.0, 2.0)))
        assertTrue(validasiBreakdown(nol) is HasilValidasi.Tolak)
        assertEquals(4, langkahGenerik().size)
    }

    // read-document

    @Test
    fun readDocumentContohPtd() {
        val r =
            parse(
                ReadDocumentResponse.serializer(),
                """
            {"acara":{"nama":"Lomba Contoh 2027","penyelenggara":"Himpunan Contoh"},
             "tanggal_penting":[
               {"jenis":"pengumpulan","judul":"Batas pengumpulan karya","mulai":"2027-02-20","selesai":"2027-02-20","jam":"23:59","keyakinan":0.9,"sumber":"poster, bagian bawah"},
               {"jenis":"final","judul":"Babak final","mulai":"2027-03-15","selesai":"2027-03-16","jam":null,"keyakinan":0.7,"sumber":"halaman 4"}
             ],"perlu_konfirmasi":["jam final","tahun"]}
        """,
            )
        val h = validasiReadDocument(r)
        assertEquals("Lomba Contoh 2027", h.namaAcara)
        assertEquals(2, h.tanggal.size)
        assertEquals(LocalTime.of(23, 59), h.tanggal[0].jam)
        assertEquals(JenisTanggal.FINAL, h.tanggal[1].jenis)
        assertEquals(LocalDate.of(2027, 3, 16), h.tanggal[1].selesai)
        assertEquals(0, h.dibuang)
    }

    @Test
    fun readDocumentMembuangYangTidakSah() {
        val baik = TanggalPentingDto("pendaftaran", "Daftar", "2027-01-10", null, null, 0.8, "hal 1")
        val r = ReadDocumentResponse(
            tanggalPenting = listOf(
                baik,
                baik.copy(mulai = "2027-02-30"), // tanggal tidak ada
                baik.copy(mulai = "2027-02-10", selesai = "2027-02-01"), // rentang terbalik
                baik.copy(sumber = " "), // tanpa sumber
                baik.copy(keyakinan = null), // tanpa keyakinan
                baik.copy(jenis = "seminar", mulai = null), // tahun tidak disebut
            ),
        )
        val h = validasiReadDocument(r)
        assertEquals(4, h.dibuang)
        assertEquals(LocalDate.of(2027, 1, 10), h.tanggal[0].selesai)
        assertFalse(h.tanggal[0].perluKonfirmasi)
        assertEquals(JenisTanggal.LAINNYA, h.tanggal[1].jenis)
        assertTrue(h.tanggal[1].perluKonfirmasi)
    }

    @Test
    fun readDocumentDibatasiTigaPuluh() {
        val t = TanggalPentingDto("lainnya", "X", "2027-01-10", null, null, 0.5, "hal 1")
        val h = validasiReadDocument(ReadDocumentResponse(tanggalPenting = List(35) { t }))
        assertEquals(30, h.tanggal.size)
        assertEquals(5, h.dibuang)
    }

    // explain-result

    private fun hasilJedaKurang(): HasilSimulasi {
        val kamis = LocalDate.of(2026, 12, 17)
        fun a(id: String, m: String, s: String) = Acara(
            id,
            id,
            KategoriAcara.KULIAH,
            kamis.atTime(LocalTime.parse(m)).atZone(zona).toInstant(),
            kamis.atTime(LocalTime.parse(s)).atZone(zona).toInstant(),
        )
        return simulasi(
            Kalender(listOf(a("kuliah", "16:00", "18:00"))),
            listOf(a("UKM", "18:10", "20:00")),
            ProfilKapasitas(),
            kamis.minusDays(3).atStartOfDay(zona).toInstant(),
        )
    }

    @Test
    fun permintaanPenjelasanHanyaBerisiHasilMesin() {
        val req = permintaanPenjelasan(hasilJedaKurang(), zona)
        assertEquals("bisa_dengan_syarat", req.keputusan)
        val pertama = req.alasan.first()
        assertEquals("\"BENTROK_LUNAK\"", pertama["kode"].toString())
        assertEquals("10", pertama["jeda_menit"].toString())
        assertNotNull(req.slotAlternatif.firstOrNull())
    }

    @Test
    fun penjelasanDenganAngkaKaranganDitolak() {
        val hasil = hasilJedaKurang()
        assertEquals(Keputusan.BISA_DENGAN_SYARAT, hasil.keputusan)
        val req = permintaanPenjelasan(hasil, zona)

        val baik =
            ExplainResultResponse(
                "Kegiatan ini muat, tetapi hari Kamis jedamu hanya 10 menit.",
                listOf("Geser sedikit supaya jeda 30 menit."),
            )
        assertTrue(validasiPenjelasan(baik, req))
        assertEquals(baik.ringkasan, pilihPenjelasan(baik, hasil, zona).ringkasan)

        val karangan = ExplainResultResponse("Jedamu hanya 10 menit dan tidurmu kurang 3 jam.")
        assertFalse(validasiPenjelasan(karangan, req))
        assertEquals(penjelasanTemplat(hasil, zona), pilihPenjelasan(karangan, hasil, zona))

        assertEquals(penjelasanTemplat(hasil, zona), pilihPenjelasan(ExplainResultResponse(""), hasil, zona))
        assertEquals(penjelasanTemplat(hasil, zona), pilihPenjelasan(null, hasil, zona))
    }
}
