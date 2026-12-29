package com.example.smartcalendar.feature.beban

import com.example.smartcalendar.core.testing.AturanDispatcherUtama
import com.example.smartcalendar.core.testing.LingkunganDemo
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class BebanViewModelTest {
    @get:Rule
    val dispatcher = AturanDispatcherUtama()

    private val demo = LingkunganDemo()

    @Test
    fun bebanGeserMingguMemindahkanHariTerpilih() {
        val vm = BebanViewModel(demo.repo, demo.jam)
        val awal = vm.state.value.minggu
        vm.onEvent(BebanEvent.GeserMinggu(1))
        assertEquals(awal.plusWeeks(1), vm.state.value.minggu)
        assertEquals(awal.plusWeeks(1), vm.state.value.tanggalDipilih)
        vm.onEvent(BebanEvent.GeserMinggu(-1))
        assertEquals(demo.jam.hariIni(), vm.state.value.tanggalDipilih)
    }
}
