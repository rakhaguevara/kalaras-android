package com.example.smartcalendar.feature.profil

import com.example.smartcalendar.domain.Persona
import com.example.smartcalendar.engine.ProfilKapasitas

internal data class ProfilUiState(val persona: Persona, val profil: ProfilKapasitas)

internal enum class Pengaturan { KAPASITAS, TIDUR, JEDA, TRANSIT }

internal sealed interface ProfilEvent {
    data class PilihPersona(val persona: Persona) : ProfilEvent
    /** One press of minus (-1) or plus (+1). */
    data class Geser(val pengaturan: Pengaturan, val arah: Int) : ProfilEvent
    data object Ulang : ProfilEvent
}
