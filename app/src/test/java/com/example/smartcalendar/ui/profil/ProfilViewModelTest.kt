package com.example.smartcalendar.ui.profil

import com.example.smartcalendar.data.Persona
import com.example.smartcalendar.testing.AturanDispatcherUtama
import com.example.smartcalendar.testing.LingkunganDemo
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class ProfilViewModelTest {
    @get:Rule
    val dispatcher = AturanDispatcherUtama()

    private val demo = LingkunganDemo()

    @Test
    fun profilMengubahRepositoryDanBerhentiDiBatas() {
        val vm = ProfilViewModel(demo.repo)
        repeat(30) { vm.onEvent(ProfilEvent.Geser(Pengaturan.KAPASITAS, 1)) }
        assertEquals(16.0, vm.state.value.profil.kapasitasJam, 0.0)
        vm.onEvent(ProfilEvent.PilihPersona(Persona.MABA))
        assertEquals(Persona.MABA, demo.repo.keadaan.value.persona)
    }
}
