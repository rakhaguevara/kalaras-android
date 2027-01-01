package com.example.smartcalendar.ui.beranda

import com.example.smartcalendar.data.Ajakan
import com.example.smartcalendar.engine.Acara
import com.example.smartcalendar.engine.KeadaanPet
import com.example.smartcalendar.engine.Rentang
import com.example.smartcalendar.engine.RingkasanHari
import com.example.smartcalendar.engine.SaranRingankan
import com.example.smartcalendar.engine.TingkatCheckin
import com.example.smartcalendar.engine.TingkatPeringatan
import com.example.smartcalendar.engine.Tugas
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

/** One cell of the week strip or the month grid. */
internal data class PetakHari(val tanggal: LocalDate, val jam: Double)

/** One task note. */
internal data class CatatanTugas(val tugas: Tugas, val terjadwal: Boolean)

/** The answer to today's check-in: how tomorrow looks, and one move the user may accept. */
internal data class BalasanCheckin(
    val jawaban: TingkatCheckin,
    val besok: KeadaanPet,
    val peringatan: TingkatPeringatan,
    val saran: SaranRingankan?,
    val perluDukungan: Boolean,
)

/** A group invitation the user has not answered yet; [inisial] belongs to the sender. */
internal data class UndanganGrup(val grupId: String, val inisial: String, val ajakan: Ajakan)

internal data class BerandaUiState(
    val zona: ZoneId,
    val sekarang: Instant,
    val hariIni: LocalDate,
    val petTampil: Boolean,
    /** All of these describe the chosen day. */
    val ringkas: RingkasanHari,
    val pet: KeadaanPet,
    val dipilih: LocalDate,
    val petak: List<PetakHari>,
    val acara: List<Acara>,
    /** Free gaps of the chosen day long enough to name. */
    val celah: List<Rentang>,
    val catatan: List<CatatanTugas>,
    val undangan: List<UndanganGrup>,
    val balasan: BalasanCheckin?,
    val bulanTerbuka: Boolean = false,
    val alasanPetTerbuka: Boolean = false,
    val saranDilewati: Boolean = false,
) {
    val kapasitasJam: Double get() = ringkas.kapasitasJam
}

internal sealed interface BerandaEvent {
    data class PilihHari(val tanggal: LocalDate) : BerandaEvent

    /** Week strip or whole month, in the same place. */
    data object GantiTampilan : BerandaEvent
    data object BukaAlasanPet : BerandaEvent
    data object TutupAlasanPet : BerandaEvent
    data class Checkin(val tingkat: TingkatCheckin) : BerandaEvent
    data object TerimaSaran : BerandaEvent
    data object LewatiSaran : BerandaEvent
    data object Urungkan : BerandaEvent
}

internal sealed interface BerandaEfek {
    /** Shown with "Urungkan", which comes back as [BerandaEvent.Urungkan]. */
    data class Dipindah(val pesan: String) : BerandaEfek
}
