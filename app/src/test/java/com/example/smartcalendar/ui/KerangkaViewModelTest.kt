package com.example.smartcalendar.ui

import com.example.smartcalendar.data.Sesi
import com.example.smartcalendar.testing.AturanDispatcherUtama
import com.example.smartcalendar.testing.LingkunganDemo
import com.example.smartcalendar.testing.PreferensiPalsu
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class KerangkaViewModelTest {
    @get:Rule val dispatcher = AturanDispatcherUtama()

    @Test
    fun `onboarding selesai tersimpan untuk pembukaan berikutnya`() {
        val preferensi = PreferensiPalsu()
        val vm = KerangkaViewModel(preferensi, LingkunganDemo().repo)
        assertEquals(Sesi(onboardingSelesai = false, sudahMasuk = false), vm.state.value.sesi)

        vm.onEvent(KerangkaEvent.SelesaikanOnboarding)

        val berikutnya = KerangkaViewModel(preferensi, LingkunganDemo().repo)
        assertEquals(Sesi(onboardingSelesai = true, sudahMasuk = false), berikutnya.state.value.sesi)
    }
}
