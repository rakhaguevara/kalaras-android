package com.example.smartcalendar.ui.profil

import com.example.smartcalendar.data.Persona
import com.example.smartcalendar.data.Sesi
import com.example.smartcalendar.data.Tema
import com.example.smartcalendar.testing.AkunPalsu
import com.example.smartcalendar.testing.AturanDispatcherUtama
import com.example.smartcalendar.testing.LingkunganDemo
import com.example.smartcalendar.testing.PreferensiPalsu
import java.time.LocalDate
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class ProfilViewModelTest {
    @get:Rule
    val dispatcher = AturanDispatcherUtama()

    private val demo = LingkunganDemo()

    @Test
    fun profilMengubahRepositoryDanBerhentiDiBatas() {
        val vm = ProfilViewModel(demo.repo, PreferensiPalsu(), AkunPalsu(), demo.jam)
        repeat(30) { vm.onEvent(ProfilEvent.Geser(Pengaturan.KAPASITAS, 1)) }
        assertEquals(16.0, vm.state.value.profil.kapasitasJam, 0.0)
        vm.onEvent(ProfilEvent.PilihPersona(Persona.MABA))
        assertEquals(Persona.MABA, demo.repo.keadaan.value.persona)
    }

    @Test
    fun keluarKembaliKeOnboarding() = runTest {
        val preferensi = PreferensiPalsu()
        preferensi.selesaikanOnboarding()
        preferensi.masuk()
        val akun = AkunPalsu()
        val vm = ProfilViewModel(demo.repo, preferensi, akun, demo.jam)
        vm.onEvent(ProfilEvent.AturPengingat(true))
        assertEquals(true, vm.state.value.sesi.pengingatAktif)

        vm.onEvent(ProfilEvent.Keluar)
        assertEquals(listOf("keluar"), akun.panggilan)

        assertEquals(Sesi(onboardingSelesai = false, sudahMasuk = false), preferensi.sesi.value)
    }

    @Test
    fun temaTersimpan() {
        val preferensi = PreferensiPalsu()
        val vm = ProfilViewModel(demo.repo, preferensi, AkunPalsu(), demo.jam)
        assertEquals(Tema.PERANGKAT, vm.state.value.sesi.tema)
        vm.onEvent(ProfilEvent.AturTema(Tema.GELAP))
        assertEquals(Tema.GELAP, preferensi.sesi.value.tema)
        assertEquals(Tema.GELAP, vm.state.value.sesi.tema)
    }

    @Test
    fun kapasitasMenunjukkanHariLewatDanBisaDiurungkan() {
        val vm = ProfilViewModel(demo.repo, PreferensiPalsu(), AkunPalsu(), demo.jam)
        assertEquals(emptyList<LocalDate>(), vm.state.value.hariLewat)
        repeat(3) { vm.onEvent(ProfilEvent.Geser(Pengaturan.KAPASITAS, -1)) }
        // 6.5 hours: the demo Monday and Thursday have 7, Wednesday 7.5.
        assertEquals(3, vm.state.value.hariLewat.size)
        vm.onEvent(ProfilEvent.Urungkan)
        assertEquals(7.0, vm.state.value.profil.kapasitasJam, 0.0)
    }

    @Test
    fun hapusDataButuhKataHapus() {
        val vm = ProfilViewModel(demo.repo, PreferensiPalsu(), AkunPalsu(), demo.jam)
        vm.onEvent(ProfilEvent.BukaPanel(Panel.DATA))
        vm.onEvent(ProfilEvent.UbahIsianHapus("hapus"))
        vm.onEvent(ProfilEvent.HapusData)
        assertTrue(demo.repo.keadaan.value.kalender.acara.isNotEmpty())
        vm.onEvent(ProfilEvent.UbahIsianHapus("HAPUS"))
        vm.onEvent(ProfilEvent.HapusData)
        assertTrue(demo.repo.keadaan.value.kalender.acara.isEmpty())
        assertTrue(demo.repo.keadaan.value.kalender.tugas.isEmpty())
    }

    @Test
    fun hapusAkunGagalTidakMengeluarkanPengguna() = runTest {
        val preferensi = PreferensiPalsu()
        preferensi.masuk()
        val akun = AkunPalsu()
        val vm = ProfilViewModel(demo.repo, preferensi, akun, demo.jam)
        vm.onEvent(ProfilEvent.UbahIsianHapus("HAPUS"))
        akun.galat = "Tidak ada koneksi internet."
        vm.onEvent(ProfilEvent.HapusAkun)
        assertEquals("Tidak ada koneksi internet.", vm.state.value.galat)
        assertTrue(preferensi.sesi.value.sudahMasuk)
        akun.galat = null
        vm.onEvent(ProfilEvent.HapusAkun)
        assertFalse(preferensi.sesi.value.sudahMasuk)
    }
}
