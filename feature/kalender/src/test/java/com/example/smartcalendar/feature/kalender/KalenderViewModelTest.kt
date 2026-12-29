package com.example.smartcalendar.feature.kalender

import com.example.smartcalendar.core.testing.AturanDispatcherUtama
import com.example.smartcalendar.core.testing.LingkunganDemo
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test

class KalenderViewModelTest {
    @get:Rule
    val dispatcher = AturanDispatcherUtama()

    private val demo = LingkunganDemo()

    @Test
    fun kalenderDetailDanImporHidupDiState() {
        val vm = KalenderViewModel(demo.repo, demo.jam)
        val kejadian = vm.state.value.kejadian.first()
        vm.onEvent(KalenderEvent.BukaDetail(kejadian))
        assertNotNull(vm.state.value.detail?.induk)
        vm.onEvent(KalenderEvent.MintaHapus)
        assertEquals(true, vm.state.value.detail?.konfirmasiHapus)
        vm.onEvent(KalenderEvent.Hapus)
        assertNull(vm.state.value.detail)
        assertNull(demo.repo.keadaan.value.kalender.acara.firstOrNull { it.id == kejadian.idInduk })

        vm.onEvent(KalenderEvent.BukaImpor)
        // No consent yet: the sheet stays open.
        vm.onEvent(KalenderEvent.PilihGambarKrs)
        assertNotNull(vm.state.value.impor)
    }
}
