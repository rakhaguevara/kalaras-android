package com.example.smartcalendar.data

import com.example.smartcalendar.data.demo.DataDemo
import com.example.smartcalendar.data.demo.Persona
import com.example.smartcalendar.engine.Acara
import com.example.smartcalendar.engine.Kalender
import com.example.smartcalendar.engine.ProfilKapasitas
import com.example.smartcalendar.engine.StatusTugas
import com.example.smartcalendar.engine.TingkatCheckin
import com.example.smartcalendar.engine.Tugas
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.time.LocalDate

data class Keadaan(
    val persona: Persona,
    val kalender: Kalender,
    val profil: ProfilKapasitas,
    val checkin: Map<LocalDate, TingkatCheckin>,
    val contohKalimat: List<String>,
)

/**
 * In-memory store for demo mode. The Supabase-backed version will keep the same operations;
 * screens only see [keadaan].
 */
class RepositoriKalaras(private val jam: JamDemo) {
    private val _keadaan = MutableStateFlow(muat(Persona.AKTIVIS, ProfilKapasitas(zona = jam.zona)))
    val keadaan: StateFlow<Keadaan> = _keadaan.asStateFlow()

    private var nomor = 0

    fun idBaru(awalan: String): String = "$awalan-${++nomor}"

    private fun muat(persona: Persona, profil: ProfilKapasitas): Keadaan {
        val s = DataDemo.skenario(persona, jam.awalMinggu, jam.zona)
        return Keadaan(persona, s.kalender, profil, s.checkin, s.contohKalimat)
    }

    fun pilihPersona(persona: Persona) = _keadaan.update { muat(persona, it.profil) }

    fun ulangDemo() = _keadaan.update { muat(it.persona, ProfilKapasitas(zona = jam.zona)) }

    /** Insert or replace by id. */
    fun simpanAcara(acara: List<Acara>) = _keadaan.update { k ->
        val ids = acara.map { it.id }.toSet()
        k.copy(kalender = k.kalender.copy(acara = k.kalender.acara.filter { it.id !in ids } + acara))
    }

    fun hapusAcara(id: String) = _keadaan.update { k ->
        k.copy(kalender = k.kalender.copy(acara = k.kalender.acara.filter { it.id != id }))
    }

    fun simpanTugas(tugas: List<Tugas>) = _keadaan.update { k ->
        val ids = tugas.map { it.id }.toSet()
        k.copy(kalender = k.kalender.copy(tugas = k.kalender.tugas.filter { it.id !in ids } + tugas))
    }

    /** Replaces every work block of a task, so scheduling it again does not stack blocks. */
    fun gantiBlokTugas(tugasId: String, blok: List<Acara>) = _keadaan.update { k ->
        k.copy(kalender = k.kalender.copy(acara = k.kalender.acara.filter { it.tugasId != tugasId } + blok))
    }

    fun tandaiSelesai(tugasId: String) = _keadaan.update { k ->
        k.copy(
            kalender = k.kalender.copy(
                tugas = k.kalender.tugas.map { if (it.id == tugasId) it.copy(status = StatusTugas.SELESAI) else it },
            ),
        )
    }

    fun ubahProfil(profil: ProfilKapasitas) = _keadaan.update { it.copy(profil = profil) }

    fun checkin(tanggal: LocalDate, tingkat: TingkatCheckin) =
        _keadaan.update { it.copy(checkin = it.checkin + (tanggal to tingkat)) }
}
