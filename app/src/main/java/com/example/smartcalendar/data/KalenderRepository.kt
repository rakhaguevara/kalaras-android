package com.example.smartcalendar.data

import com.example.smartcalendar.engine.Acara
import com.example.smartcalendar.engine.Kalender
import com.example.smartcalendar.engine.ProfilKapasitas
import com.example.smartcalendar.engine.TingkatCheckin
import com.example.smartcalendar.engine.Tugas
import java.time.Instant
import java.time.LocalDate
import kotlinx.coroutines.flow.StateFlow

data class Keadaan(
    val persona: Persona,
    val kalender: Kalender,
    val profil: ProfilKapasitas,
    val checkin: Map<LocalDate, TingkatCheckin>,
    val contohKalimat: List<String>,
    /** Occurrence ids the user marked as not done; every other past acara counts as done. */
    val batal: Set<String> = emptySet(),
    /** Mondays whose capacity proposal was already accepted or declined. */
    val usulanDijawab: Set<LocalDate> = emptySet(),
    val grup: List<Grup> = emptyList(),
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

    /** Removes the task and its work blocks that have not ended by [sekarang]. */
    fun hapusTugas(id: String, sekarang: Instant)

    /** Replaces every work block of a task, so scheduling it again does not stack blocks. */
    fun gantiBlokTugas(tugasId: String, blok: List<Acara>)

    fun tandaiSelesai(tugasId: String)

    fun ubahProfil(profil: ProfilKapasitas)

    fun checkin(tanggal: LocalDate, tingkat: TingkatCheckin)

    /** [idKejadian] is the occurrence id, so one week of a weekly class can be marked alone. */
    fun tandaiTerlaksana(idKejadian: String, terlaksana: Boolean)

    fun jawabUsulan(minggu: LocalDate)

    fun aturBerbagi(grupId: String, aktif: Boolean)

    /** Insert at the top, or replace by id in place. */
    fun simpanAjakan(grupId: String, ajakan: Ajakan)

    fun hapusAjakan(grupId: String, ajakanId: String)

    /** Empties the calendar, the tasks, and the check-ins; the groups stay. */
    fun hapusData()
}
