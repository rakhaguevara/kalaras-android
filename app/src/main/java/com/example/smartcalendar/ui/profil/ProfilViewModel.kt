package com.example.smartcalendar.ui.profil

import androidx.lifecycle.viewModelScope
import com.example.smartcalendar.data.AkunRepository
import com.example.smartcalendar.data.KalenderRepository
import com.example.smartcalendar.data.PreferensiRepository
import com.example.smartcalendar.engine.ProfilKapasitas
import com.example.smartcalendar.mvvm.BaseViewModel
import java.time.Duration
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch

internal class ProfilViewModel(
    private val repo: KalenderRepository,
    private val preferensi: PreferensiRepository,
    private val akun: AkunRepository,
) :
    BaseViewModel<ProfilUiState, ProfilEvent, Nothing>(
        repo.keadaan.value.let { ProfilUiState(it.persona, it.profil) },
    ) {
    init {
        repo.keadaan.onEach { keadaan ->
            ubah { it.copy(persona = keadaan.persona, profil = keadaan.profil) }
        }.launchIn(viewModelScope)
        preferensi.sesi.onEach { sesi ->
            ubah { it.copy(pengingatAktif = sesi.pengingatAktif) }
        }.launchIn(viewModelScope)
    }

    override fun tangani(event: ProfilEvent) = when (event) {
        is ProfilEvent.PilihPersona -> repo.pilihPersona(event.persona)
        is ProfilEvent.Geser -> repo.ubahProfil(geser(repo.keadaan.value.profil, event.pengaturan, event.arah))
        ProfilEvent.Ulang -> repo.ulangDemo()
        is ProfilEvent.AturPengingat -> aturPengingat(event.aktif)
        ProfilEvent.Keluar -> keluar()
    }

    private fun aturPengingat(aktif: Boolean) {
        viewModelScope.launch { preferensi.aturPengingat(aktif) }
    }

    private fun keluar() {
        akun.keluar()
        viewModelScope.launch { preferensi.keluar() }
    }

    private fun geser(profil: ProfilKapasitas, pengaturan: Pengaturan, arah: Int): ProfilKapasitas = when (pengaturan) {
        Pengaturan.KAPASITAS -> profil.copy(kapasitasJam = (profil.kapasitasJam + arah * 0.5).coerceIn(2.0, 16.0))

        Pengaturan.TIDUR -> profil.copy(
            tidurMin = profil.tidurMin.geser(arah, 30).coerceIn(Duration.ofHours(4), Duration.ofHours(10)),
        )

        Pengaturan.JEDA -> profil.copy(
            jedaMin = profil.jedaMin.geser(arah, 5).coerceIn(Duration.ZERO, Duration.ofMinutes(120)),
        )

        Pengaturan.TRANSIT -> profil.copy(
            transit = profil.transit.geser(arah, 5).coerceIn(Duration.ZERO, Duration.ofMinutes(120)),
        )
    }

    private fun Duration.geser(arah: Int, menit: Long): Duration = plusMinutes(arah * menit)
}
