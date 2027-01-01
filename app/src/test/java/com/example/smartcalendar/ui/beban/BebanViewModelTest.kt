package com.example.smartcalendar.ui.beban

import com.example.smartcalendar.testing.AturanDispatcherUtama
import com.example.smartcalendar.testing.LingkunganDemo
import com.example.smartcalendar.testing.PreferensiPalsu
import com.example.smartcalendar.ui.komponen.tanggal
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test

class BebanViewModelTest {
    @get:Rule
    val dispatcher = AturanDispatcherUtama()

    private val demo = LingkunganDemo()

    @Test
    fun bebanGeserMingguMemindahkanHariTerpilih() {
        val vm = BebanViewModel(demo.repo, PreferensiPalsu(), demo.jam)
        val awal = vm.state.value.minggu
        vm.onEvent(BebanEvent.GeserMinggu(1))
        assertEquals(awal.plusWeeks(1), vm.state.value.minggu)
        assertEquals(awal.plusWeeks(1), vm.state.value.tanggalDipilih)
        vm.onEvent(BebanEvent.GeserMinggu(-1))
        assertEquals(demo.jam.hariIni(), vm.state.value.tanggalDipilih)
    }

    @Test
    fun ringankanMenurunkanSkorLaluBisaDiurungkan() {
        val vm = BebanViewModel(demo.repo, PreferensiPalsu(), demo.jam)
        val saran = vm.state.value.saran!!
        val sebelum = vm.state.value.hariDipilih!!.skor
        vm.onEvent(BebanEvent.TerimaSaran)
        assertEquals(saran.skorSesudah, vm.state.value.hariDipilih!!.skor)
        val tujuan = vm.state.value.analisis.hari(saran.mulai.tanggal(demo.jam.zona))!!
        assertEquals(saran.skorTujuanSesudah, tujuan.skor)
        vm.onEvent(BebanEvent.Urungkan)
        assertEquals(sebelum, vm.state.value.hariDipilih!!.skor)
    }

    @Test
    fun semesterBerisi16MingguDenganMingguDemoKe11() {
        val vm = BebanViewModel(demo.repo, PreferensiPalsu(), demo.jam)
        vm.onEvent(BebanEvent.PilihTab(TabBeban.SEMESTER))
        val semester = vm.state.value.semester
        assertEquals(16, semester.size)
        assertEquals(demo.jam.awalMinggu, semester[10].awal)
        vm.onEvent(BebanEvent.BukaMinggu(semester[2].awal))
        assertEquals(TabBeban.MINGGU, vm.state.value.tab)
        assertEquals(semester[2].awal, vm.state.value.minggu)
    }

    @Test
    fun reviewMengusulkanKapasitasSekaliSeminggu() {
        val vm = BebanViewModel(demo.repo, PreferensiPalsu(), demo.jam)
        val acara = vm.state.value.review.acara
        assertEquals(demo.jam.awalMinggu.minusWeeks(1), vm.state.value.review.analisis.awal)
        assertEquals(100, vm.state.value.review.realisasi.persen)
        assertNull(vm.state.value.review.usulKapasitas)
        acara.take(3).forEach { vm.onEvent(BebanEvent.TandaiTerlaksana(it.id, false)) }
        assertEquals(7.0, vm.state.value.review.usulKapasitas!!, 0.0)
        vm.onEvent(BebanEvent.JawabUsulan(terima = true))
        assertEquals(7.0, demo.repo.keadaan.value.profil.kapasitasJam, 0.0)
        assertNull(vm.state.value.review.usulKapasitas)
        // The current week is not over, so it cannot be reviewed.
        vm.onEvent(BebanEvent.GeserReview(1))
        assertEquals(demo.jam.awalMinggu.minusWeeks(1), vm.state.value.review.analisis.awal)
    }
}
