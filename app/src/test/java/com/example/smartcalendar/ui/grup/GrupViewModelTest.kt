package com.example.smartcalendar.ui.grup

import com.example.smartcalendar.data.JawabanAjakan
import com.example.smartcalendar.testing.AturanDispatcherUtama
import com.example.smartcalendar.testing.LingkunganDemo
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class GrupViewModelTest {
    @get:Rule
    val dispatcher = AturanDispatcherUtama()

    private val demo = LingkunganDemo()
    private val vm by lazy { GrupViewModel(demo.repo, demo.jam) }
    private val ui get() = vm.state.value

    private fun ajakan(id: String) = ui.ajakan.first { it.ajakan.id == id }.ajakan

    @Test
    fun berhentiBerbagiMenyembunyikanJamOrangLain() {
        assertTrue(ui.orang.any { !it.aku && it.sibuk != null })
        vm.onEvent(GrupEvent.AturBerbagi(false))
        assertTrue(ui.orang.filterNot { it.aku }.all { it.sibuk == null })
        assertNotNull(ui.orang.first { it.aku }.sibuk)

        vm.onEvent(GrupEvent.Urungkan)
        assertTrue(ui.orang.any { !it.aku && it.sibuk != null })
    }

    @Test
    fun ajakanMelewatiWaktuKosongDitolak() {
        val jumlah = ui.ajakan.size
        val kosong = ui.kosong.values.flatten().first { it.jam in 1.0..14.0 }
        vm.onEvent(GrupEvent.BukaForm(kosong))
        vm.onEvent(GrupEvent.UbahJudul("Rapat kecil"))
        // As long as the whole band, then started later: the end falls outside it.
        repeat(40) { vm.onEvent(GrupEvent.GeserLama(1)) }
        vm.onEvent(GrupEvent.GeserMulai(1))
        vm.onEvent(GrupEvent.KirimAjakan)
        assertNotNull(ui.form?.galat)
        assertEquals(jumlah, ui.ajakan.size)

        vm.onEvent(GrupEvent.GeserMulai(-1))
        vm.onEvent(GrupEvent.KirimAjakan)
        assertNull(ui.form)
        assertEquals(jumlah + 1, ui.ajakan.size)
    }

    @Test
    fun jawabanBisaDiurungkan() {
        val semula = ajakan("j-dieng")
        vm.onEvent(GrupEvent.Jawab("j-dieng", JawabanAjakan.BISA))
        assertEquals(semula.bisa + 1, ajakan("j-dieng").bisa)
        vm.onEvent(GrupEvent.Urungkan)
        assertEquals(semula, ajakan("j-dieng"))
    }

    private fun acaraDi(id: String) = demo.repo.keadaan.value.kalender.acara.any { it.id == "acara-$id" }

    @Test
    fun jawabanMenyamakanKalender() {
        vm.onEvent(GrupEvent.Jawab("j-dieng", JawabanAjakan.BISA))
        assertTrue(acaraDi("j-dieng"))
        vm.onEvent(GrupEvent.UbahJawaban("j-dieng"))
        assertFalse(acaraDi("j-dieng"))
        vm.onEvent(GrupEvent.Jawab("j-dieng", JawabanAjakan.BISA))
        vm.onEvent(GrupEvent.Urungkan)
        assertFalse(acaraDi("j-dieng"))
    }

    @Test
    fun notifikasiMenjawabAjakanDariGrupLain() {
        vm.onEvent(GrupEvent.PilihGrup("g-uiux"))
        assertTrue(ui.ajakan.isEmpty())
        assertTrue(ui.notifikasi.any { it.kartu.ajakan.id == "j-dieng" })
        vm.onEvent(GrupEvent.Jawab("j-dieng", JawabanAjakan.BISA))
        assertTrue(acaraDi("j-dieng"))

        // A new time for the user's own invitation opens with the free time of its own group.
        vm.onEvent(GrupEvent.CariWaktuBaru("j-evaluasi"))
        assertEquals("g-seminar", ui.grup?.id)
        vm.onEvent(GrupEvent.KirimWaktu)
        assertTrue(acaraDi("j-evaluasi"))
    }

    @Test
    fun acaraBarengMengikutiHariDanMasukKalender() {
        vm.onEvent(GrupEvent.MulaiAcaraBareng)
        assertNotNull(ui.formCocok)
        vm.onEvent(GrupEvent.UbahJudul("Belajar bareng"))
        vm.onEvent(GrupEvent.PilihHari(ui.pekan[4]))
        assertEquals("Belajar bareng", ui.formCocok?.judul)
        vm.onEvent(GrupEvent.PilihGrup("g-uiux"))
        assertEquals("Belajar bareng", ui.formCocok?.judul)

        vm.onEvent(GrupEvent.KirimAjakan)
        val terkirim = ui.ajakan.first().ajakan
        assertEquals("Belajar bareng", terkirim.judul)
        assertTrue(acaraDi(terkirim.id))
        vm.onEvent(GrupEvent.Urungkan)
        assertFalse(acaraDi(terkirim.id))
    }
}
