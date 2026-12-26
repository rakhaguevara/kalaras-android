package com.example.smartcalendar.ui.kalender

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.smartcalendar.data.Jam
import com.example.smartcalendar.data.RepositoriKalaras
import com.example.smartcalendar.data.demo.Persona
import com.example.smartcalendar.engine.Acara
import com.example.smartcalendar.engine.AnalisisMinggu
import com.example.smartcalendar.engine.Bentrok
import com.example.smartcalendar.engine.KategoriBeban
import com.example.smartcalendar.engine.StatusAcara
import com.example.smartcalendar.engine.StatusTugas
import com.example.smartcalendar.engine.Tugas
import com.example.smartcalendar.engine.analisisMinggu
import com.example.smartcalendar.engine.awalMinggu
import com.example.smartcalendar.engine.ekspansi
import com.example.smartcalendar.ui.komponen.tanggal
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

enum class Tampilan { HARI, MINGGU, BULAN }

enum class Filter { SEMUA, BENTROK, PADAT, DRAF }

data class PilihanKalender(
    val dipilih: LocalDate,
    val tampilan: Tampilan = Tampilan.HARI,
    val filter: Filter = Filter.SEMUA,
)

data class KalenderUi(
    val persona: Persona,
    val zona: ZoneId,
    val sekarang: Instant,
    val hariIni: LocalDate,
    val pilihan: PilihanKalender,
    val analisis: AnalisisMinggu,
    /** Expanded active occurrences and drafts that start in the selected week. */
    val kejadian: List<Acara>,
    /** Conflicts per occurrence id. */
    val bentrokPer: Map<String, List<Bentrok>>,
    val tugasDekat: List<Tugas>,
    val jamKosong: Double,
    val kapasitasJam: Double,
    /** Dates of the selected month with any acara, for the dots on the month grid. */
    val hariBerAcara: Set<LocalDate> = emptySet(),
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

class KalenderViewModel(private val repo: RepositoriKalaras, private val jam: Jam) : ViewModel() {
    private val pilihan = MutableStateFlow(PilihanKalender(dipilih = jam.hariIni()))

    val ui: StateFlow<KalenderUi> = combine(repo.keadaan, pilihan) { k, p ->
        val zona = k.profil.zona
        val analisis = analisisMinggu(k.kalender, p.dipilih, k.profil)
        val awal = analisis.awal
        val akhir = awal.plusDays(6)
        val draf = ekspansi(k.kalender.acara.filter { it.status == StatusAcara.DRAF }, awal, akhir, zona)
        val kejadian = (analisis.acara + draf).filter {
            val t = it.mulai.tanggal(zona)
            !t.isBefore(awal) && !t.isAfter(akhir)
        }
        val bentrokPer = buildMap<String, MutableList<Bentrok>> {
            analisis.bentrok.forEach { b -> b.acara.forEach { a -> getOrPut(a.id) { mutableListOf() } += b } }
        }
        val sekarang = jam.sekarang()
        val tugasDekat = k.kalender.tugas.filter {
            it.status == StatusTugas.BELUM && !it.deadline.isBefore(sekarang) &&
                it.deadline.isBefore(sekarang.plus(Duration.ofDays(7)))
        }
        val jamKosong = analisis.harian.sumOf { maxOf(0.0, k.profil.kapasitasJam - it.totalJam) }
        val bulan = p.dipilih.withDayOfMonth(1)
        val hariBerAcara = ekspansi(k.kalender.acara, bulan, bulan.plusMonths(1).minusDays(1), zona)
            .map { it.mulai.tanggal(zona) }.toSet()
        KalenderUi(
            k.persona, zona, sekarang, jam.hariIni(), p, analisis, kejadian, bentrokPer, tugasDekat, jamKosong,
            k.profil.kapasitasJam, hariBerAcara,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), awal())

    private fun awal(): KalenderUi {
        val k = repo.keadaan.value
        val hari = jam.hariIni()
        return KalenderUi(
            k.persona, k.profil.zona, jam.sekarang(), hari, pilihan.value,
            analisisMinggu(k.kalender, hari, k.profil), emptyList(), emptyMap(), emptyList(), 0.0,
            k.profil.kapasitasJam,
        )
    }

    fun pilihTanggal(tgl: LocalDate) = pilihan.update { it.copy(dipilih = tgl) }

    fun geserMinggu(arah: Int) = pilihan.update {
        val baru = it.dipilih.plusWeeks(arah.toLong())
        // Land on today when returning to the current week, else on Monday.
        val hari = if (awalMinggu(baru) == awalMinggu(jam.hariIni())) jam.hariIni() else awalMinggu(baru)
        it.copy(dipilih = hari)
    }
    fun geserBulan(arah: Int) = pilihan.update {
        val baru = it.dipilih.plusMonths(arah.toLong())
        val hari = minOf(it.dipilih.dayOfMonth, baru.lengthOfMonth())
        it.copy(dipilih = baru.withDayOfMonth(hari))
    }

    fun keHariIni() = pilihan.update { it.copy(dipilih = jam.hariIni()) }

    fun ubahTampilan(t: Tampilan) = pilihan.update { it.copy(tampilan = t) }

    fun ubahFilter(f: Filter) = pilihan.update { it.copy(filter = f) }

    fun acaraInduk(idKejadian: String): Acara? =
        repo.keadaan.value.kalender.acara.firstOrNull { it.id == idKejadian.substringBefore(Acara.PEMISAH_KEJADIAN) }

    fun hapus(idInduk: String) = repo.hapusAcara(idInduk)

    fun aktifkanDraf(idInduk: String) {
        val a = repo.keadaan.value.kalender.acara.firstOrNull { it.id == idInduk } ?: return
        repo.simpanAcara(listOf(a.copy(status = StatusAcara.AKTIF)))
    }
}
