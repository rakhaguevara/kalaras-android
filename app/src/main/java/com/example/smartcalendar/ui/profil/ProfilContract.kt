package com.example.smartcalendar.ui.profil

import com.example.smartcalendar.data.Persona
import com.example.smartcalendar.engine.ProfilKapasitas

internal data class ProfilUiState(
    val persona: Persona,
    val profil: ProfilKapasitas,
    val pengingatAktif: Boolean = false,
)

internal enum class Pengaturan { KAPASITAS, TIDUR, JEDA, TRANSIT }

internal sealed interface ProfilEvent {
    data class PilihPersona(val persona: Persona) : ProfilEvent

    /** One press of minus (-1) or plus (+1). */
    data class Geser(val pengaturan: Pengaturan, val arah: Int) : ProfilEvent
    data object Ulang : ProfilEvent
    data class AturPengingat(val aktif: Boolean) : ProfilEvent
    data object Keluar : ProfilEvent
}
