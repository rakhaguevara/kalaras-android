package com.example.smartcalendar.ui.masuk

import com.example.smartcalendar.testing.AturanDispatcherUtama
import com.example.smartcalendar.testing.PreferensiPalsu
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class MasukViewModelTest {
    @get:Rule val dispatcher = AturanDispatcherUtama()

    private val preferensi = PreferensiPalsu()
    private val vm = MasukViewModel(preferensi)

    private fun isi(email: String, sandi: String, ulangi: String = sandi) {
        vm.onEvent(MasukEvent.IsiEmail(email))
        vm.onEvent(MasukEvent.IsiSandi(sandi))
        vm.onEvent(MasukEvent.IsiUlangiSandi(ulangi))
        vm.onEvent(MasukEvent.Kirim)
    }

    @Test
    fun `isian yang salah tidak masuk`() {
        vm.onEvent(MasukEvent.Buka(ModeMasuk.DAFTAR))
        listOf(
            Triple("bukan-email", "rahasia1", "rahasia1"),
            Triple("a@b.id", "12345", "12345"),
            Triple("a@b.id", "rahasia1", "rahasia2"),
        ).forEach { (email, sandi, ulangi) ->
            isi(email, sandi, ulangi)
            assertNotNull(vm.state.value.galat)
            assertFalse(preferensi.sesi.value.sudahMasuk)
        }
    }

    @Test
    fun `isian benar masuk dan tidak menyisakan kata sandi`() {
        isi("a@b.id", "rahasia1")

        assertTrue(preferensi.sesi.value.sudahMasuk)
        assertEquals(MasukUiState(), vm.state.value)
    }

    @Test
    fun `lupa kata sandi hanya memberi info`() {
        vm.onEvent(MasukEvent.Buka(ModeMasuk.LUPA))
        isi("a@b.id", "")

        assertNotNull(vm.state.value.info)
        assertFalse(preferensi.sesi.value.sudahMasuk)
    }

    @Test
    fun `kata sandi tidak ikut tercetak ke log`() {
        vm.onEvent(MasukEvent.IsiSandi("rahasia1"))

        assertFalse("rahasia1" in vm.state.value.toString())
        assertFalse("rahasia1" in MasukEvent.IsiSandi("rahasia1").toString())
    }
}
