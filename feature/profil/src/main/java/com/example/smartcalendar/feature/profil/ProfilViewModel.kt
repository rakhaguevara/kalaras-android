package com.example.smartcalendar.feature.profil

import androidx.lifecycle.viewModelScope
import com.example.smartcalendar.core.mvvm.BaseViewModel
import com.example.smartcalendar.domain.KalenderRepository
import com.example.smartcalendar.engine.ProfilKapasitas
import java.time.Duration
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach

internal class ProfilViewModel(private val repo: KalenderRepository) : BaseViewModel<ProfilUiState, ProfilEvent, Nothing>(
    repo.keadaan.value.let { ProfilUiState(it.persona, it.profil) },
) {
    init {
        repo.keadaan.onEach { k -> ubah { ProfilUiState(k.persona, k.profil) } }.launchIn(viewModelScope)
    }

    override fun tangani(event: ProfilEvent) = when (event) {
        is ProfilEvent.PilihPersona -> repo.pilihPersona(event.persona)
        is ProfilEvent.Geser -> repo.ubahProfil(geser(repo.keadaan.value.profil, event.pengaturan, event.arah))
        ProfilEvent.Ulang -> repo.ulangDemo()
    }

    private fun geser(p: ProfilKapasitas, pengaturan: Pengaturan, arah: Int): ProfilKapasitas = when (pengaturan) {
        Pengaturan.KAPASITAS -> p.copy(kapasitasJam = (p.kapasitasJam + arah * 0.5).coerceIn(2.0, 16.0))
        Pengaturan.TIDUR -> p.copy(tidurMin = p.tidurMin.geser(arah, 30).coerceIn(Duration.ofHours(4), Duration.ofHours(10)))
        Pengaturan.JEDA -> p.copy(jedaMin = p.jedaMin.geser(arah, 5).coerceIn(Duration.ZERO, Duration.ofMinutes(120)))
        Pengaturan.TRANSIT -> p.copy(transit = p.transit.geser(arah, 5).coerceIn(Duration.ZERO, Duration.ofMinutes(120)))
    }

    private fun Duration.geser(arah: Int, menit: Long): Duration = plusMinutes(arah * menit)
}
