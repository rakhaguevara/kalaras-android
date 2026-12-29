package com.example.smartcalendar.engine

import java.time.Duration
import java.time.Instant
import org.junit.Assert.assertEquals
import org.junit.Test

class PengingatTest {
    private val sekarang = Instant.parse("2026-01-05T00:00:00Z")

    private fun tugas(id: String, jam: Long, status: StatusTugas = StatusTugas.BELUM) =
        Tugas(id, id, sekarang.plus(Duration.ofHours(jam)), status = status)

    private fun blok(tugasId: String, status: StatusAcara) = Acara(
        "blok-$tugasId",
        "Kerja",
        KategoriAcara.TUGAS,
        sekarang,
        sekarang.plusSeconds(3600),
        status = status,
        tugasId = tugasId,
    )

    @Test
    fun `hanya tugas dekat tenggat yang belum punya slot`() {
        val kalender = Kalender(
            acara = listOf(blok("berslot", StatusAcara.AKTIF), blok("draf", StatusAcara.DRAF)),
            tugas = listOf(
                tugas("batas", 48),
                tugas("draf", 10),
                tugas("berslot", 10),
                tugas("jauh", 49),
                tugas("lewat", -1),
                tugas("selesai", 10, StatusTugas.SELESAI),
            ),
        )

        assertEquals(listOf("draf", "batas"), tugasPerluDiingatkan(kalender, sekarang).map { it.id })
    }
}
