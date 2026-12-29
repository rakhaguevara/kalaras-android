package com.example.smartcalendar.domain

import com.example.smartcalendar.engine.Acara
import com.example.smartcalendar.engine.Kalender
import com.example.smartcalendar.engine.ProfilKapasitas
import com.example.smartcalendar.engine.TingkatCheckin
import com.example.smartcalendar.engine.Tugas
import java.time.LocalDate
import kotlinx.coroutines.flow.StateFlow

data class Keadaan(
    val persona: Persona,
    val kalender: Kalender,
    val profil: ProfilKapasitas,
    val checkin: Map<LocalDate, TingkatCheckin>,
    val contohKalimat: List<String>,
)

/**
 * The single source of truth for all screens (the Model in MVVM). Demo mode implements it in
 * memory; the Supabase version implements the same operations.
 */
interface KalenderRepository {
    val keadaan: StateFlow<Keadaan>

    fun idBaru(awalan: String): String

    fun pilihPersona(persona: Persona)

    fun ulangDemo()

    /** Insert or replace by id. */
    fun simpanAcara(acara: List<Acara>)

    fun hapusAcara(id: String)

    fun simpanTugas(tugas: List<Tugas>)

    /** Replaces every work block of a task, so scheduling it again does not stack blocks. */
    fun gantiBlokTugas(tugasId: String, blok: List<Acara>)

    fun tandaiSelesai(tugasId: String)

    fun ubahProfil(profil: ProfilKapasitas)

    fun checkin(tanggal: LocalDate, tingkat: TingkatCheckin)
}
