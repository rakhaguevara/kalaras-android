package com.example.smartcalendar.ui.profil

import com.example.smartcalendar.data.Persona
import com.example.smartcalendar.data.Sesi
import com.example.smartcalendar.data.Tema
import com.example.smartcalendar.engine.KeadaanPet
import com.example.smartcalendar.engine.ProfilKapasitas
import com.example.smartcalendar.engine.RincianSkor
import java.time.LocalDate

/** What the user must type before anything is deleted for good. */
internal const val KATA_HAPUS = "HAPUS"

internal enum class Panel(val judul: String) {
    IDENTITAS("Profil"),
    TEMA("Tema"),
    PENGINGAT("Pengingat dan widget"),
    PET("Kapibara"),
    CONTOH("Data contoh"),
    DATA("Data dan privasi"),
    SKOR("Cara hitung skor"),
    AKUN("Akun"),
}

internal data class ProfilUiState(
    val persona: Persona,
    val profil: ProfilKapasitas,
    val sesi: Sesi,
    val hariIni: LocalDate,
    val harian: List<RincianSkor>,
    val pet: KeadaanPet,
    val panel: Panel? = null,
    val isianNama: String = "",
    val isianProdi: String = "",
    val isianHapus: String = "",
    val menghapus: Boolean = false,
    val galat: String? = null,
) {
    val nama: String get() = sesi.nama.ifBlank { persona.nama }

    /** Days of this week over the capacity as it is set now. */
    val hariLewat: List<LocalDate> get() = harian.filter { it.totalJam > profil.kapasitasJam }.map { it.tanggal }
    val bolehHapus: Boolean get() = isianHapus.trim() == KATA_HAPUS && !menghapus
}

internal enum class Pengaturan { KAPASITAS, TIDUR, JEDA, TRANSIT }

internal sealed interface ProfilEvent {
    data class BukaPanel(val panel: Panel) : ProfilEvent
    data object TutupPanel : ProfilEvent

    data class UbahNama(val nama: String) : ProfilEvent
    data class UbahProdi(val prodi: String) : ProfilEvent
    data object SimpanIdentitas : ProfilEvent

    /** One press of minus (-1) or plus (+1). */
    data class Geser(val pengaturan: Pengaturan, val arah: Int) : ProfilEvent
    data class AturPengingat(val aktif: Boolean) : ProfilEvent
    data class AturTema(val tema: Tema) : ProfilEvent
    data class AturPet(val tampil: Boolean) : ProfilEvent

    data class PilihPersona(val persona: Persona) : ProfilEvent
    data object Ulang : ProfilEvent

    data class UbahIsianHapus(val teks: String) : ProfilEvent
    data object HapusData : ProfilEvent
    data object HapusAkun : ProfilEvent
    data object Keluar : ProfilEvent
    data object Urungkan : ProfilEvent
}

internal sealed interface ProfilEfek {
    /** With [bisaUrung] the message offers "Urungkan", which comes back as [ProfilEvent.Urungkan]. */
    data class Pesan(val teks: String, val bisaUrung: Boolean = false) : ProfilEfek
}
