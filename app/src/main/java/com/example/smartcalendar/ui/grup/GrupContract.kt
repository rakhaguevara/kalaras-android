package com.example.smartcalendar.ui.grup

import com.example.smartcalendar.data.Ajakan
import com.example.smartcalendar.data.Grup
import com.example.smartcalendar.data.JawabanAjakan
import com.example.smartcalendar.engine.Rentang
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

internal enum class TampilanGrup { HARI, MINGGU }

/** One person in the group; [sibuk] holds their busy hours per day, null while they are not shown. */
internal data class Orang(
    val nama: String,
    val inisial: String,
    val aku: Boolean,
    val sibuk: Map<LocalDate, List<Rentang>>?,
) {
    fun jamSibuk(tanggal: LocalDate): Double? = sibuk?.get(tanggal)?.sumOf { it.jam }
}

/** An invitation with the user's own event it clashes with; only the user ever sees that title. */
internal data class KartuAjakan(val ajakan: Ajakan, val bentrokDengan: String?)

/** An invitation outside its group page. */
internal data class NotifikasiAjakan(val namaGrup: String, val jumlahOrang: Int, val kartu: KartuAjakan)

/** "Ajak grup": a time inside the free band [kosong]. */
internal data class FormAjakan(
    val kosong: Rentang,
    val mulai: Instant,
    val jam: Double,
    val judul: String = "",
    val galat: String? = null,
)

/** Other times for an invitation: several for the one who cannot come, exactly one for its sender. */
internal data class PilihWaktu(
    val ajakan: Ajakan,
    val pilihan: List<Rentang>,
    val terpilih: Set<Rentang>,
    val galat: String? = null,
) {
    val punyaku: Boolean get() = ajakan.pengirim == null
}

internal data class GrupUiState(
    val zona: ZoneId,
    val hariIni: LocalDate,
    val pekan: List<LocalDate>,
    val dipilih: LocalDate,
    val daftar: List<Grup>,
    /** Null only when the user is in no group. */
    val grup: Grup?,
    val orang: List<Orang> = emptyList(),
    /** Time everyone who shares has free, per day. */
    val kosong: Map<LocalDate, List<Rentang>> = emptyMap(),
    val ajakan: List<KartuAjakan> = emptyList(),
    /** Invitations of every group. */
    val notifikasi: List<NotifikasiAjakan> = emptyList(),
    val tampilan: TampilanGrup = TampilanGrup.HARI,
    val form: FormAjakan? = null,
    val pilihWaktu: PilihWaktu? = null,
) {
    val kosongHariIni: List<Rentang> get() = kosong[dipilih].orEmpty()

    /** The form while its time belongs to the chosen day and group. */
    val formCocok: FormAjakan? get() = form?.takeIf { it.kosong in kosongHariIni }
    val jumlahBerbagi: Int get() = orang.count { it.sibuk != null }
}

internal sealed interface GrupEvent {
    data class PilihGrup(val id: String) : GrupEvent
    data class PilihTampilan(val tampilan: TampilanGrup) : GrupEvent

    /** Also leaves the week table for that day. */
    data class PilihHari(val tanggal: LocalDate) : GrupEvent

    /** Tells the title behind one of the user's own blocks. */
    data class LihatMilikku(val blok: Rentang) : GrupEvent
    data class AturBerbagi(val aktif: Boolean) : GrupEvent

    /** Keeps a form open for the chosen day, starting at the first day with a shared free time. */
    data object MulaiAcaraBareng : GrupEvent

    data class BukaForm(val kosong: Rentang) : GrupEvent
    data class UbahJudul(val judul: String) : GrupEvent

    /** One press of minus (-1) or plus (+1), half an hour each. */
    data class GeserMulai(val arah: Int) : GrupEvent
    data class GeserLama(val arah: Int) : GrupEvent
    data object KirimAjakan : GrupEvent

    data class Jawab(val id: String, val jawaban: JawabanAjakan) : GrupEvent
    data class UbahJawaban(val id: String) : GrupEvent
    data class CariWaktuBaru(val id: String) : GrupEvent
    data class PilihWaktuLain(val waktu: Rentang) : GrupEvent
    data object KirimWaktu : GrupEvent
    data object TutupLembar : GrupEvent
    data object Urungkan : GrupEvent
}

internal sealed interface GrupEfek {
    /** With [bisaUrung] the message offers "Urungkan", which comes back as [GrupEvent.Urungkan]. */
    data class Pesan(
        val teks: String,
        val bisaUrung: Boolean = true,
        /** A new invitation is on its way, so its page can close. */
        val terkirim: Boolean = false,
    ) : GrupEfek
}
