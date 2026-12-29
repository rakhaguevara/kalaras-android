package com.example.smartcalendar.feature.kalender

import com.example.smartcalendar.core.ui.komponen.tanggal
import com.example.smartcalendar.engine.Acara
import com.example.smartcalendar.engine.AnalisisMinggu
import com.example.smartcalendar.engine.Bentrok
import com.example.smartcalendar.engine.KategoriBeban
import com.example.smartcalendar.engine.StatusAcara
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

internal enum class Tampilan { HARI, MINGGU, BULAN }

internal enum class Filter { SEMUA, BENTROK, PADAT, DRAF }

internal data class PilihanKalender(
    val dipilih: LocalDate,
    val tampilan: Tampilan = Tampilan.HARI,
    val filter: Filter = Filter.SEMUA,
)

/** The open event sheet; [induk] is the stored acara the occurrence came from. */
internal data class DetailAcara(val kejadian: Acara, val induk: Acara?, val konfirmasiHapus: Boolean = false)

/** The open import sheet. */
internal data class FormImpor(val tabGambar: Boolean = true, val setujuKirim: Boolean = false)

internal data class KalenderUiState(
    val zona: ZoneId,
    val sekarang: Instant,
    val hariIni: LocalDate,
    val pilihan: PilihanKalender,
    val analisis: AnalisisMinggu,
    /** Expanded active occurrences and drafts that start in the selected week. */
    val kejadian: List<Acara>,
    /** Conflicts per occurrence id. */
    val bentrokPer: Map<String, List<Bentrok>>,
    val jamKosong: Double,
    val kapasitasJam: Double,
    /** Dates of the selected month with any acara, for the dots on the month grid. */
    val hariBerAcara: Set<LocalDate> = emptySet(),
    val detail: DetailAcara? = null,
    val impor: FormImpor? = null,
) {
    val awal: LocalDate get() = analisis.awal
    val hariPadat: Int get() = analisis.harian.count { it.kategori != KategoriBeban.RINGAN }
    val jumlahDraf: Int get() = kejadian.count { it.status == StatusAcara.DRAF }
    val jumlahBentrok: Int get() = analisis.bentrok.size

    fun kejadianPada(tgl: LocalDate): List<Acara> = kejadian
        .filter { it.mulai.tanggal(zona) == tgl }
        .filter {
            when (pilihan.filter) {
                Filter.SEMUA -> true
                Filter.BENTROK -> bentrokPer.containsKey(it.id)
                Filter.PADAT ->
                    analisis.hari(it.mulai.tanggal(zona))
                        ?.kategori != KategoriBeban.RINGAN
                Filter.DRAF -> it.status == StatusAcara.DRAF
            }
        }
        .sortedBy { it.mulai }

    /** One-sentence summary under the greeting. */
    fun ringkasMinggu(): String {
        val berat = analisis.harian.filter { it.kategori != KategoriBeban.RINGAN }
        return when {
            analisis.rawan -> "Minggu ini perlu perhatian: beberapa hari padat berdekatan."
            berat.isEmpty() -> "Minggu ini masih lega."
            berat.size == 1 -> "Minggu ini padat di satu hari."
            else -> "Minggu ini padat di ${berat.size} hari."
        }
    }
}

internal sealed interface KalenderEvent {
    data class PilihTanggal(val tanggal: LocalDate) : KalenderEvent
    /** -1 previous, +1 next. */
    data class GeserMinggu(val arah: Int) : KalenderEvent
    data class GeserBulan(val arah: Int) : KalenderEvent
    data object KeHariIni : KalenderEvent
    data class UbahTampilan(val tampilan: Tampilan) : KalenderEvent
    data class UbahFilter(val filter: Filter) : KalenderEvent

    data class BukaDetail(val kejadian: Acara) : KalenderEvent
    data object TutupDetail : KalenderEvent
    data object MintaHapus : KalenderEvent
    data object BatalHapus : KalenderEvent
    /** The acara of the open sheet. */
    data object Hapus : KalenderEvent
    data object AktifkanDraf : KalenderEvent

    data object BukaImpor : KalenderEvent
    data object TutupImpor : KalenderEvent
    data class PilihTabImpor(val gambar: Boolean) : KalenderEvent
    data class SetujuKirim(val setuju: Boolean) : KalenderEvent
    data object PilihGambarKrs : KalenderEvent
}

internal sealed interface KalenderEfek {
    data object BukaPemilihGambar : KalenderEfek
}
