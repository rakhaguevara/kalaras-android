package com.example.smartcalendar.ui.beban

import com.example.smartcalendar.engine.Acara
import com.example.smartcalendar.engine.AnalisisMinggu
import com.example.smartcalendar.engine.KategoriBeban
import com.example.smartcalendar.engine.KeadaanPet
import com.example.smartcalendar.engine.Poin
import com.example.smartcalendar.engine.ProfilKapasitas
import com.example.smartcalendar.engine.Realisasi
import com.example.smartcalendar.engine.RincianSkor
import com.example.smartcalendar.engine.SaranRingankan
import com.example.smartcalendar.engine.TingkatCheckin
import com.example.smartcalendar.engine.TingkatPeringatan
import java.time.LocalDate

internal enum class TabBeban { MINGGU, SEMESTER, REVIEW }

internal data class BebanUiState(
    val hariIni: LocalDate,
    val minggu: LocalDate,
    val analisis: AnalisisMinggu,
    val profil: ProfilKapasitas,
    val checkin: Map<LocalDate, TingkatCheckin>,
    val poinHariIni: Poin?,
    val nasihat: String?,
    val peringatan: TingkatPeringatan,
    /** Null when there are too few check-ins to know what is usual. */
    val lebihBerat: Boolean?,
    /** Offered only on a heavy day that is not over yet; null when nothing can be moved safely. */
    val saran: SaranRingankan? = null,
    /** Filled while the Semester tab is open. */
    val semester: List<AnalisisMinggu> = emptyList(),
    /** Monday of the week chosen on the semester map. */
    val mingguSemester: LocalDate,
    /** The capybara on the chosen day; null when the user hides it. */
    val pet: KeadaanPet? = null,
    val review: ReviewMinggu,
    val tab: TabBeban = TabBeban.MINGGU,
    /** Day whose details are shown under the landscape. */
    val tanggalDipilih: LocalDate,
    /** Day whose formula sheet is open. */
    val tanggalRincian: LocalDate? = null,
) {
    val checkinHariIni: TingkatCheckin? get() = checkin[hariIni]
    val hariDipilih: RincianSkor? get() = analisis.hari(tanggalDipilih)
    val perluDiringankan: Boolean
        get() = !tanggalDipilih.isBefore(hariIni) &&
            hariDipilih?.let { it.kategori != KategoriBeban.RINGAN || it.totalJam > profil.kapasitasJam } == true
    val hariRincian: RincianSkor? get() = tanggalRincian?.let { analisis.hari(it) }
    val hariPerhatian: List<RincianSkor> get() = analisis.harian.filter { it.kategori != KategoriBeban.RINGAN }
}

/** One finished week: what was planned, what the user unticked, and the capacity it suggests. */
internal data class ReviewMinggu(
    val analisis: AnalisisMinggu,
    val acara: List<Acara>,
    val batal: Set<String>,
    val realisasi: Realisasi,
    val malamTerpotong: Int,
    val hariBeratBerikutnya: List<RincianSkor>,
    val usulKapasitas: Double?,
)

internal sealed interface BebanEvent {
    data class PilihTab(val tab: TabBeban) : BebanEvent
    data class PilihHari(val tanggal: LocalDate) : BebanEvent

    /** -1 previous week, +1 next week. */
    data class GeserMinggu(val arah: Int) : BebanEvent
    data class BukaRincian(val tanggal: LocalDate) : BebanEvent
    data object TutupRincian : BebanEvent
    data class Checkin(val tingkat: TingkatCheckin) : BebanEvent
    data object TerimaSaran : BebanEvent

    data class PilihMinggu(val awal: LocalDate) : BebanEvent

    /** Opens the days of a week from the semester map. */
    data class BukaMinggu(val awal: LocalDate) : BebanEvent
    data class GeserReview(val arah: Int) : BebanEvent
    data class TandaiTerlaksana(val idKejadian: String, val terlaksana: Boolean) : BebanEvent
    data class JawabUsulan(val terima: Boolean) : BebanEvent
    data object Urungkan : BebanEvent
}

internal sealed interface BebanEfek {
    /** Shown with "Urungkan", which comes back as [BebanEvent.Urungkan]. */
    data class Pesan(val teks: String) : BebanEfek
}
