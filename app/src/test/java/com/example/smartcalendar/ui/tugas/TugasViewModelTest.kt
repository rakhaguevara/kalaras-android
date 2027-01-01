package com.example.smartcalendar.ui.tugas

import com.example.smartcalendar.engine.HasilPenyusunan
import com.example.smartcalendar.engine.StatusTugas
import com.example.smartcalendar.testing.AturanDispatcherUtama
import com.example.smartcalendar.testing.LingkunganDemo
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class TugasViewModelTest {
    @get:Rule
    val dispatcher = AturanDispatcherUtama()

    private val demo = LingkunganDemo()

    private fun tugas(id: String) = demo.repo.keadaan.value.kalender.tugas.single { it.id == id }

    private fun blok(id: String) = demo.repo.keadaan.value.kalender.acara.filter { it.tugasId == id }

    @Test
    fun tugasFormDisimpanLaluDitutup() {
        val vm = TugasViewModel(demo.repo, demo.jam)
        val sebelum = vm.state.value.menunggu.size
        vm.onEvent(TugasEvent.BukaForm())
        vm.onEvent(TugasEvent.Simpan) // empty title: nothing happens
        assertNotNull(vm.state.value.form)
        vm.onEvent(TugasEvent.UbahForm { it.copy(judul = "Tugas uji", langkahBaru = "Langkah tertinggal") })
        vm.onEvent(TugasEvent.Simpan)
        assertNull(vm.state.value.form)
        assertEquals(sebelum + 1, vm.state.value.menunggu.size)
        val baru = demo.repo.keadaan.value.kalender.tugas.single { it.judul == "Tugas uji" }
        assertEquals(StatusTugas.BELUM, baru.status)
        assertEquals(listOf("Langkah tertinggal"), baru.langkah.map { it.judul })
        assertNull(baru.estimasiJamMin)
    }

    @Test
    fun mengubahJudulTidakMengubahRentangPerkiraan() {
        val vm = TugasViewModel(demo.repo, demo.jam)
        vm.onEvent(TugasEvent.BukaForm("a-esai"))
        vm.onEvent(TugasEvent.UbahForm { it.copy(judul = "Esai PKn") })
        vm.onEvent(TugasEvent.Simpan)
        assertEquals(5.0, tugas("a-esai").estimasiJamMin!!, 0.0)
        assertEquals(8.0, tugas("a-esai").estimasiJamMaks!!, 0.0)
    }

    @Test
    fun semuaLangkahDicentangMenyelesaikanTugasDanBisaDiurungkan() {
        val vm = TugasViewModel(demo.repo, demo.jam)
        vm.onEvent(TugasEvent.Centang("a-laporan", "a-laporan-2"))
        assertEquals(StatusTugas.BELUM, tugas("a-laporan").status)
        vm.onEvent(TugasEvent.Centang("a-laporan", "a-laporan-3"))
        assertEquals(StatusTugas.SELESAI, tugas("a-laporan").status)
        vm.onEvent(TugasEvent.Urungkan)
        assertEquals(StatusTugas.BELUM, tugas("a-laporan").status)
    }

    @Test
    fun waktuKosongBaruMasukKalenderSetelahDisetujui() {
        val vm = TugasViewModel(demo.repo, demo.jam)
        vm.onEvent(TugasEvent.BukaCari("a-erd"))
        assertNull("tanpa perkiraan, durasi ditanyakan", vm.state.value.cari?.hasil)
        repeat(3) { vm.onEvent(TugasEvent.UbahJamCari(LANGKAH_JAM)) } // 1 jam, 1.5, 2
        assertTrue(vm.state.value.cari?.hasil is HasilPenyusunan.Rencana)
        assertTrue(blok("a-erd").isEmpty())
        vm.onEvent(TugasEvent.PakaiWaktu)
        assertEquals(2.0, blok("a-erd").sumOf { it.durasi.toMinutes() } / 60.0, 0.0)
        assertTrue(vm.state.value.menunggu.none { it.tugas.id == "a-erd" })
        vm.onEvent(TugasEvent.Urungkan)
        assertTrue(blok("a-erd").isEmpty())
    }

    @Test
    fun hapusTugasIkutMenghapusWaktunyaDanBisaDiurungkan() {
        val vm = TugasViewModel(demo.repo, demo.jam)
        vm.onEvent(TugasEvent.Hapus("a-laporan"))
        assertTrue(blok("a-laporan").isEmpty())
        vm.onEvent(TugasEvent.Urungkan)
        assertEquals(1, blok("a-laporan").size)
        assertEquals(3, tugas("a-laporan").langkah.size)
    }
}
