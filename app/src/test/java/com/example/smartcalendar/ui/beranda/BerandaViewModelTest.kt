package com.example.smartcalendar.ui.beranda

import com.example.smartcalendar.data.JawabanAjakan
import com.example.smartcalendar.engine.ProfilKapasitas
import com.example.smartcalendar.engine.SuasanaPet
import com.example.smartcalendar.engine.TingkatCheckin
import com.example.smartcalendar.testing.AturanDispatcherUtama
import com.example.smartcalendar.testing.LingkunganDemo
import com.example.smartcalendar.testing.PreferensiPalsu
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class BerandaViewModelTest {
    @get:Rule
    val dispatcher = AturanDispatcherUtama()

    private val demo = LingkunganDemo()
    private val preferensi = PreferensiPalsu()

    private fun vm() = BerandaViewModel(demo.repo, preferensi, demo.jam)

    @Test
    fun petMengikutiHariDipilihDanCheckinDibalasDenganBesok() {
        val vm = vm()
        val besok = demo.jam.hariIni().plusDays(1)
        assertEquals(demo.jam.hariIni(), vm.state.value.pet.tanggal)
        vm.onEvent(BerandaEvent.PilihHari(besok))
        assertEquals(besok, vm.state.value.pet.tanggal)
        assertEquals(SuasanaPet.SEGAR, vm.state.value.pet.suasana)
        vm.onEvent(BerandaEvent.Checkin(TingkatCheckin.BERAT))
        assertEquals(besok, vm.state.value.balasan!!.besok.tanggal)
        assertTrue("tiga jawaban berat beruntun", vm.state.value.balasan!!.perluDukungan)
        assertNull("besok tidak padat", vm.state.value.balasan!!.saran)
    }

    @Test
    fun saranBesokBisaDiterimaLaluDiurungkan() {
        // With little capacity tomorrow is over the limit; a flexible acara is the only thing that may move.
        demo.repo.ubahProfil(ProfilKapasitas(kapasitasJam = 4.0, zona = demo.jam.zona))
        val besok = demo.jam.hariIni().plusDays(1)
        val acara = demo.repo.keadaan.value.kalender.acara.single { it.id == "a-futsal" }
        val geser = java.time.Duration.ofDays(4)
        val futsal =
            acara.copy(mulai = acara.mulai.minus(geser), selesai = acara.selesai.minus(geser), fleksibel = true)
        demo.repo.simpanAcara(listOf(futsal))
        val vm = vm()
        vm.onEvent(BerandaEvent.Checkin(TingkatCheckin.SEDANG))
        val saran = vm.state.value.balasan!!.saran!!
        assertEquals(besok, vm.state.value.balasan!!.besok.tanggal)
        vm.onEvent(BerandaEvent.TerimaSaran)
        assertEquals(saran.mulai, demo.repo.keadaan.value.kalender.acara.single { it.id == "a-futsal" }.mulai)
        vm.onEvent(BerandaEvent.Urungkan)
        assertEquals(futsal, demo.repo.keadaan.value.kalender.acara.single { it.id == "a-futsal" })
    }

    @Test
    fun bulanMenampilkanSemuaHariDanTetapPadaPilihan() {
        val vm = vm()
        assertEquals(7, vm.state.value.petak.size)
        vm.onEvent(BerandaEvent.GantiTampilan)
        val dipilih = vm.state.value.dipilih
        assertEquals(demo.jam.hariIni(), dipilih)
        val sebulan = vm.state.value.petak.filter { it.tanggal.month == dipilih.month }
        assertEquals(dipilih.lengthOfMonth(), sebulan.size)
        vm.onEvent(BerandaEvent.GantiTampilan)
        assertEquals(7, vm.state.value.petak.size)
    }

    @Test
    fun undanganGrupTampilSampaiDijawab() {
        val vm = vm()
        val undangan = vm.state.value.undangan.single()
        assertEquals("Trip Dieng", undangan.ajakan.judul)
        demo.repo.simpanAjakan(undangan.grupId, undangan.ajakan.copy(jawabanku = JawabanAjakan.BISA))
        assertTrue(vm.state.value.undangan.isEmpty())
    }

    @Test
    fun acaraYangBertumpukBerbagiLebar() {
        val senin = demo.repo.keadaan.value.kalender.acara.single { it.id == "a-laporan-blok" }
        fun acara(mulaiMenit: Long, lama: Long) = senin.copy(
            mulai = senin.mulai.plusSeconds(mulaiMenit * 60),
            selesai = senin.mulai.plusSeconds((mulaiMenit + lama) * 60),
        )
        assertEquals(
            listOf(Lajur(0, 2), Lajur(1, 2), Lajur(0, 2), Lajur(0, 1)),
            bagiLajur(listOf(acara(0, 60), acara(30, 90), acara(60, 30), acara(120, 30))),
        )
    }

    @Test
    fun kalenderKosongTidakMembuatKlaim() {
        demo.repo.hapusData()
        val state = vm().state.value
        assertFalse(state.pet.adaJadwal)
        assertTrue(state.catatan.isEmpty())
        assertEquals("Isi jadwalmu dulu, nanti aku ikut menyesuaikan.", state.alasanPet())
    }
}
