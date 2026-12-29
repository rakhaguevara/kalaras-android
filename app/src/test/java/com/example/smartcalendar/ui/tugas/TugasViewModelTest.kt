package com.example.smartcalendar.ui.tugas

import com.example.smartcalendar.engine.StatusTugas
import com.example.smartcalendar.testing.AturanDispatcherUtama
import com.example.smartcalendar.testing.LingkunganDemo
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test

class TugasViewModelTest {
    @get:Rule
    val dispatcher = AturanDispatcherUtama()

    private val demo = LingkunganDemo()

    @Test
    fun tugasFormDisimpanLaluDitutup() {
        val vm = TugasViewModel(demo.repo, demo.jam)
        val sebelum = vm.state.value.belum.size
        vm.onEvent(TugasEvent.BukaForm)
        vm.onEvent(TugasEvent.Simpan) // empty title: nothing happens
        assertNotNull(vm.state.value.form)
        vm.onEvent(TugasEvent.UbahJudul("Tugas uji ViewModel"))
        vm.onEvent(TugasEvent.Simpan)
        assertNull(vm.state.value.form)
        assertEquals(sebelum + 1, vm.state.value.belum.size)
        assertEquals(
            StatusTugas.BELUM,
            vm.state.value.belum.single {
                it.tugas.judul == "Tugas uji ViewModel"
            }.tugas.status,
        )
    }
}
