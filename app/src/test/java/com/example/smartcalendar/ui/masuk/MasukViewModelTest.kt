package com.example.smartcalendar.ui.masuk

import com.example.smartcalendar.testing.AkunPalsu
import com.example.smartcalendar.testing.AturanDispatcherUtama
import com.example.smartcalendar.testing.PreferensiPalsu
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class MasukViewModelTest {
    @get:Rule val dispatcher = AturanDispatcherUtama()

    private val preferensi = PreferensiPalsu()
    private val akun = AkunPalsu()
    private val vm = MasukViewModel(akun, preferensi)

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
    fun `lupa kata sandi mengirim tautan tanpa masuk`() {
        vm.onEvent(MasukEvent.Buka(ModeMasuk.LUPA))
        isi("a@b.id", "")

        assertEquals(listOf("atur ulang a@b.id"), akun.panggilan)
        assertNotNull(vm.state.value.info)
        assertFalse(preferensi.sesi.value.sudahMasuk)
    }

    @Test
    fun `akun ditolak tetap di layar masuk dengan pesannya`() {
        akun.galat = "Email atau kata sandi salah."

        isi("a@b.id", "rahasia1")

        assertEquals(akun.galat, vm.state.value.galat)
        assertFalse(vm.state.value.memproses)
        assertFalse(preferensi.sesi.value.sudahMasuk)
    }

    @Test
    fun `nomor HP dibakukan lalu kode SMS memasukkan pengguna`() = runTest {
        vm.onEvent(MasukEvent.Buka(ModeMasuk.TELEPON))
        vm.onEvent(MasukEvent.IsiNomor("0812-3456-7890"))
        vm.onEvent(MasukEvent.Kirim)
        assertEquals(MasukEfek.KirimSms("+6281234567890"), vm.efek.first())

        vm.onEvent(MasukEvent.KodeTerkirim("v1"))
        vm.onEvent(MasukEvent.IsiKode("123456"))
        vm.onEvent(MasukEvent.Kirim)

        assertEquals(listOf("kode v1 123456"), akun.panggilan)
        assertTrue(preferensi.sesi.value.sudahMasuk)
    }

    @Test
    fun `menutup pilihan akun Google tidak memunculkan galat`() = runTest {
        vm.onEvent(MasukEvent.MasukGoogle)
        assertEquals(MasukEfek.BukaGoogle, vm.efek.first())

        vm.onEvent(MasukEvent.GagalLuar(null))

        assertEquals(MasukUiState(), vm.state.value)
    }

    @Test
    fun `kata sandi tidak ikut tercetak ke log`() {
        vm.onEvent(MasukEvent.IsiSandi("rahasia1"))

        assertFalse("rahasia1" in vm.state.value.toString())
        assertFalse("rahasia1" in MasukEvent.IsiSandi("rahasia1").toString())
    }
}
