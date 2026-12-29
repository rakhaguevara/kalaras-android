package com.example.smartcalendar.data.demo

import com.example.smartcalendar.data.Persona
import com.example.smartcalendar.data.ai.BreakdownResponse
import com.example.smartcalendar.data.ai.ExtractEventResponse
import com.example.smartcalendar.data.ai.HasilValidasi
import com.example.smartcalendar.data.ai.JsonAi
import com.example.smartcalendar.data.ai.ReadDocumentResponse
import com.example.smartcalendar.data.ai.keAcara
import com.example.smartcalendar.data.ai.validasiBreakdown
import com.example.smartcalendar.data.ai.validasiExtractEvent
import com.example.smartcalendar.data.ai.validasiReadDocument
import com.example.smartcalendar.engine.HasilPenyusunan
import com.example.smartcalendar.engine.HasilSimulasi
import com.example.smartcalendar.engine.Keputusan
import com.example.smartcalendar.engine.ProfilKapasitas
import com.example.smartcalendar.engine.penjelasanTemplat
import com.example.smartcalendar.engine.simulasi
import com.example.smartcalendar.engine.susunJadwal
import java.time.LocalDate
import java.time.ZoneId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DataDemoTest {
    private val zona = ZoneId.of("Asia/Jakarta")
    private val senin = LocalDate.of(2026, 12, 14)
    private val sekarang = senin.atTime(7, 0).atZone(zona).toInstant()
    private val profil = ProfilKapasitas()
    private val ai = AiTersimpan(senin, zona)

    private fun hasil(persona: Persona, kalimat: String): HasilSimulasi {
        val s = DataDemo.skenario(persona, senin, zona)
        val json = ai.ekstrakAcara(kalimat) ?: error("Tidak ada respons tersimpan: $kalimat")
        val draf = validasiExtractEvent(JsonAi.decodeFromString(ExtractEventResponse.serializer(), json))
            .mapIndexed { i, d -> d.keAcara("draf-$i") ?: error("Draf tidak lengkap: $kalimat") }
        return simulasi(s.kalender, draf, profil, sekarang)
    }

    private fun keputusan(persona: Persona, kalimat: String): Keputusan = hasil(persona, kalimat).keputusan

    @Test
    fun templatMempertahankanHurufKapitalNamaHari() {
        val ringkasan = penjelasanTemplat(hasil(Persona.AKTIVIS, DataDemo.KALIMAT_UKM), zona).ringkasan
        assertTrue(ringkasan, ringkasan.startsWith("Bisa, dengan satu penyesuaian: Kamis naik"))
    }

    @Test
    fun tiapPersonaMenunjukkanCabangKeputusanBerbeda() {
        assertEquals(Keputusan.BISA_DENGAN_SYARAT, keputusan(Persona.AKTIVIS, DataDemo.KALIMAT_UKM))
        assertEquals(Keputusan.PERTIMBANGKAN_ULANG, keputusan(Persona.KERJA, DataDemo.KALIMAT_SHIFT))
        assertEquals(Keputusan.AMAN, keputusan(Persona.MABA, DataDemo.KALIMAT_FOTOGRAFI))
    }

    @Test
    fun semuaContohKalimatPunyaResponsTersimpan() {
        Persona.entries.forEach { p ->
            DataDemo.skenario(p, senin, zona).contohKalimat.forEach { k ->
                keputusan(p, k) // parses, validates and simulates without throwing
            }
        }
    }

    @Test
    fun posterContohLolosValidasiDenganSatuDibuang() {
        val r = validasiReadDocument(JsonAi.decodeFromString(ReadDocumentResponse.serializer(), ai.bacaPosterContoh()))
        assertEquals(5, r.tanggal.size)
        assertEquals(1, r.dibuang)
        assertTrue(r.tanggal.single { it.mulai == null }.perluKonfirmasi)
    }

    @Test
    fun pecahEsaiMuatSebelumTenggat() {
        val s = DataDemo.skenario(Persona.AKTIVIS, senin, zona)
        val esai = s.kalender.tugas.single { it.id == "a-esai" }
        val r =
            validasiBreakdown(JsonAi.decodeFromString(BreakdownResponse.serializer(), ai.pecahKegiatan(esai.judul)!!))
        val langkah = (r as HasilValidasi.Sah).nilai.mapIndexed { i, l -> l.keLangkah("l$i") }
        val hasil = susunJadwal(s.kalender, langkah, esai.deadline, profil, sekarang, esai.id)
        assertTrue(hasil is HasilPenyusunan.Rencana)
    }
}
