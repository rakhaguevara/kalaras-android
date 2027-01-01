package com.example.smartcalendar.data

import com.example.smartcalendar.data.demo.DataDemo
import com.example.smartcalendar.data.demo.grupDemo
import com.example.smartcalendar.engine.Acara
import com.example.smartcalendar.engine.Kalender
import com.example.smartcalendar.engine.ProfilKapasitas
import com.example.smartcalendar.engine.TingkatCheckin
import com.example.smartcalendar.engine.Tugas
import com.example.smartcalendar.engine.selesaikan
import java.time.Instant
import java.time.LocalDate
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/** In-memory [KalenderRepository] for demo mode. */
class RepositoriDemo(private val jam: JamDemo) : KalenderRepository {
    private val _keadaan = MutableStateFlow(muat(Persona.AKTIVIS, ProfilKapasitas(zona = jam.zona)))
    override val keadaan: StateFlow<Keadaan> = _keadaan.asStateFlow()

    private var nomor = 0

    override fun idBaru(awalan: String): String = "$awalan-${++nomor}"

    private fun muat(persona: Persona, profil: ProfilKapasitas): Keadaan {
        val skenario = DataDemo.skenario(persona, jam.awalMinggu, jam.zona)
        return Keadaan(
            persona,
            skenario.kalender,
            profil,
            skenario.checkin,
            skenario.contohKalimat,
            grup = grupDemo(jam.awalMinggu, jam.zona),
        )
    }

    override fun pilihPersona(persona: Persona) = _keadaan.update { muat(persona, it.profil) }

    override fun ulangDemo() = _keadaan.update { muat(it.persona, ProfilKapasitas(zona = jam.zona)) }

    override fun simpanAcara(acara: List<Acara>) = _keadaan.update { keadaan ->
        val ids = acara.map { it.id }.toSet()
        keadaan.copy(kalender = keadaan.kalender.copy(acara = keadaan.kalender.acara.filter { it.id !in ids } + acara))
    }

    override fun hapusAcara(id: String) = _keadaan.update { keadaan ->
        keadaan.copy(kalender = keadaan.kalender.copy(acara = keadaan.kalender.acara.filter { it.id != id }))
    }

    override fun simpanTugas(tugas: List<Tugas>) = _keadaan.update { keadaan ->
        val ids = tugas.map { it.id }.toSet()
        keadaan.copy(kalender = keadaan.kalender.copy(tugas = keadaan.kalender.tugas.filter { it.id !in ids } + tugas))
    }

    override fun hapusTugas(id: String, sekarang: Instant) = _keadaan.update { keadaan ->
        keadaan.copy(
            kalender = Kalender(
                acara = keadaan.kalender.acara.filter { it.tugasId != id || !it.selesai.isAfter(sekarang) },
                tugas = keadaan.kalender.tugas.filter { it.id != id },
            ),
        )
    }

    override fun gantiBlokTugas(tugasId: String, blok: List<Acara>) = _keadaan.update { keadaan ->
        keadaan.copy(
            kalender = keadaan.kalender.copy(
                acara =
                    keadaan.kalender.acara.filter { it.tugasId != tugasId } + blok,
            ),
        )
    }

    override fun tandaiSelesai(tugasId: String) = _keadaan.update { keadaan ->
        keadaan.copy(
            kalender = keadaan.kalender.copy(
                tugas = keadaan.kalender.tugas.map { if (it.id == tugasId) it.selesaikan() else it },
            ),
        )
    }

    override fun ubahProfil(profil: ProfilKapasitas) = _keadaan.update { it.copy(profil = profil) }

    override fun checkin(tanggal: LocalDate, tingkat: TingkatCheckin) =
        _keadaan.update { it.copy(checkin = it.checkin + (tanggal to tingkat)) }

    override fun tandaiTerlaksana(idKejadian: String, terlaksana: Boolean) = _keadaan.update {
        it.copy(batal = if (terlaksana) it.batal - idKejadian else it.batal + idKejadian)
    }

    override fun jawabUsulan(minggu: LocalDate) =
        _keadaan.update { it.copy(usulanDijawab = it.usulanDijawab + minggu) }

    private fun ubahGrup(id: String, perubahan: (Grup) -> Grup) = _keadaan.update { keadaan ->
        keadaan.copy(grup = keadaan.grup.map { if (it.id == id) perubahan(it) else it })
    }

    override fun aturBerbagi(grupId: String, aktif: Boolean) = ubahGrup(grupId) { it.copy(berbagi = aktif) }

    override fun simpanAjakan(grupId: String, ajakan: Ajakan) = ubahGrup(grupId) { grup ->
        val ada = grup.ajakan.any { it.id == ajakan.id }
        grup.copy(
            ajakan = if (ada) {
                grup.ajakan.map { if (it.id == ajakan.id) ajakan else it }
            } else {
                listOf(ajakan) + grup.ajakan
            },
        )
    }

    override fun hapusAjakan(grupId: String, ajakanId: String) = ubahGrup(grupId) { grup ->
        grup.copy(ajakan = grup.ajakan.filter { it.id != ajakanId })
    }

    override fun hapusData() = _keadaan.update {
        Keadaan(
            it.persona,
            Kalender(),
            ProfilKapasitas(zona = jam.zona),
            emptyMap(),
            it.contohKalimat,
            grup = it.grup,
        )
    }
}
