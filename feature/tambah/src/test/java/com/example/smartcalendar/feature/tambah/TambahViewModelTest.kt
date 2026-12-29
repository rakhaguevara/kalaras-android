package com.example.smartcalendar.feature.tambah

import com.example.smartcalendar.core.testing.AturanDispatcherUtama
import com.example.smartcalendar.core.testing.LingkunganDemo
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertNotNull
import org.junit.Rule
import org.junit.Test

class TambahViewModelTest {
    @get:Rule
    val dispatcher = AturanDispatcherUtama()

    private val demo = LingkunganDemo()

    @Test
    fun tambahDariKalimatSampaiTersimpan() = runTest {
        val vm = TambahViewModel(demo.repo, demo.ai, demo.jam)
        vm.onEvent(TambahEvent.UbahTeks(vm.state.value.contoh.first()))
        vm.onEvent(TambahEvent.Ekstrak)
        vm.state.first { it.tahap == Tahap.PERIKSA }
        vm.onEvent(TambahEvent.HitungDampak)
        vm.state.first { it.tahap == Tahap.KEPUTUSAN }
        vm.onEvent(TambahEvent.Simpan)
        assertNotNull((vm.efek.first() as TambahEfek.Tutup).pesan)
    }
}
