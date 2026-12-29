package com.example.smartcalendar.feature.beban

import com.example.smartcalendar.engine.AnalisisMinggu
import com.example.smartcalendar.engine.KategoriBeban
import com.example.smartcalendar.engine.Poin
import com.example.smartcalendar.engine.ProfilKapasitas
import com.example.smartcalendar.engine.RincianSkor
import com.example.smartcalendar.engine.TingkatCheckin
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
    val tab: TabBeban = TabBeban.MINGGU,
    /** Day whose detail card is shown under the seven-day map. */
    val tanggalDipilih: LocalDate,
    /** Day whose formula sheet is open. */
    val tanggalRincian: LocalDate? = null,
) {
    val checkinHariIni: TingkatCheckin? get() = checkin[hariIni]
    val hariDipilih: RincianSkor? get() = analisis.hari(tanggalDipilih)
    val hariRincian: RincianSkor? get() = tanggalRincian?.let { analisis.hari(it) }
    val hariPerhatian: List<RincianSkor> get() = analisis.harian.filter { it.kategori != KategoriBeban.RINGAN }
}

internal sealed interface BebanEvent {
    data class PilihTab(val tab: TabBeban) : BebanEvent
    data class PilihHari(val tanggal: LocalDate) : BebanEvent
    /** -1 previous week, +1 next week. */
    data class GeserMinggu(val arah: Int) : BebanEvent
    data class BukaRincian(val tanggal: LocalDate) : BebanEvent
    data object TutupRincian : BebanEvent
    data class Checkin(val tingkat: TingkatCheckin) : BebanEvent
}
