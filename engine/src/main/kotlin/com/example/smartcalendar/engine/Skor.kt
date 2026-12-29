package com.example.smartcalendar.engine

import java.time.LocalDate
import kotlin.math.roundToInt

/** S_d and the four factors behind it, so the UI can show why a day is heavy. */
data class RincianSkor(
    val tanggal: LocalDate,
    val jamTerikat: Double,
    val jamTugas: Double,
    val jamTransit: Double,
    val r: Double,
    val j: Double,
    val m: Double,
    val q: Double,
    val skor: Int,
) {
    val kategori: KategoriBeban get() = kategori(skor)
    val totalJam: Double get() = jamTerikat + jamTugas + jamTransit
}

/**
 * Daily scores for [hari]. [acara] are expanded active occurrences (include the day before and
 * after [hari] so rest and gap rules see their neighbours); [bentrok] is [deteksiBentrok] of them.
 * [tugasBerslot] are task ids that already have a work block.
 */
internal fun hitungSkorHarian(
    hari: List<LocalDate>,
    acara: List<Acara>,
    bentrok: List<Bentrok>,
    tugas: List<Tugas>,
    tugasBerslot: Set<String>,
    profil: ProfilKapasitas,
): List<RincianSkor> {
    val zona = profil.zona
    val transitPerHari = pasanganBerurutan(acara, profil)
        .filter { (a, b) -> lokasiBerbeda(a, b) }
        .groupingBy { (a, _) -> a.mulai.tanggal(zona) }
        .eachCount()

    return hari.map { tgl ->
        var terikat = 0.0
        var kerjaTugas = 0.0
        for (a in acara) {
            val jam = jamPadaHari(a.mulai, a.selesai, tgl, zona)
            if (a.kategori == KategoriAcara.TUGAS) kerjaTugas += jam else terikat += jam
        }
        val transit = (transitPerHari[tgl] ?: 0) * profil.transit.jam()
        val r = (terikat + kerjaTugas + transit) / profil.kapasitasJam

        val jedaKurang = bentrok.count { it is Bentrok.JedaKurang && it.tanggal == tgl }
        val j = minOf(1.0, jedaKurang / EngineConfig.PEMBAGI_J)

        val m = if (bentrok.any { it is Bentrok.IstirahatTerpotong && it.tanggal == tgl }) 1.0 else 0.0

        val awal = tgl.awal(zona)
        val batas = awal.plus(EngineConfig.JENDELA_DEADLINE)
        val tanpaSlot = tugas.count {
            it.status == StatusTugas.BELUM && it.id !in tugasBerslot &&
                !it.deadline.isBefore(awal) && it.deadline.isBefore(batas)
        }
        val q = minOf(1.0, tanpaSlot / EngineConfig.PEMBAGI_Q)

        val mentah = EngineConfig.BOBOT_R * r + EngineConfig.BOBOT_J * j +
            EngineConfig.BOBOT_M * m + EngineConfig.BOBOT_Q * q
        RincianSkor(tgl, terikat, kerjaTugas, transit, r, j, m, q, minOf(100.0, mentah).roundToInt())
    }
}

internal fun tugasBerslot(kalender: Kalender): Set<String> =
    kalender.acaraAktif.mapNotNullTo(mutableSetOf()) { it.tugasId }

/** One week (Monday to Sunday) of the active calendar. */
data class AnalisisMinggu(
    val awal: LocalDate,
    /** Expanded active occurrences touching the week and its neighbouring days. */
    val acara: List<Acara>,
    /** Conflicts reported on days of this week. */
    val bentrok: List<Bentrok>,
    val harian: List<RincianSkor>,
    val skor: Int,
    val rawan: Boolean,
) {
    fun hari(tanggal: LocalDate): RincianSkor? = harian.firstOrNull { it.tanggal == tanggal }
}

/** W = 0.5·mean(S_d) + 0.5·max(S_d). */
fun skorMingguan(harian: List<RincianSkor>): Int {
    if (harian.isEmpty()) return 0
    val skor = harian.map { it.skor }
    return (0.5 * skor.average() + 0.5 * skor.max()).roundToInt()
}

/** Two or more overload days, or three days in a row at padat or above. */
fun mingguRawan(harian: List<RincianSkor>): Boolean {
    val urut = harian.sortedBy { it.tanggal }
    if (urut.count { it.kategori == KategoriBeban.OVERLOAD } >= EngineConfig.HARI_OVERLOAD_RAWAN) return true
    var beruntun = 0
    for (hari in urut) {
        beruntun = if (hari.kategori != KategoriBeban.RINGAN) beruntun + 1 else 0
        if (beruntun >= EngineConfig.HARI_PADAT_BERTURUT_RAWAN) return true
    }
    return false
}

fun analisisMinggu(kalender: Kalender, tanggalDalamMinggu: LocalDate, profil: ProfilKapasitas): AnalisisMinggu {
    val awal = awalMinggu(tanggalDalamMinggu)
    val acara = ekspansi(kalender.acaraAktif, awal.minusDays(1), awal.plusDays(7), profil.zona)
    return analisisDariEkspansi(awal, acara, kalender.tugas, tugasBerslot(kalender), profil)
}

internal fun analisisDariEkspansi(
    awal: LocalDate,
    acara: List<Acara>,
    tugas: List<Tugas>,
    tugasBerslot: Set<String>,
    profil: ProfilKapasitas,
): AnalisisMinggu {
    val hari = hariDalam(awal, awal.plusDays(6))
    val bentrok = deteksiBentrok(acara, profil)
    val harian = hitungSkorHarian(hari, acara, bentrok, tugas, tugasBerslot, profil)
    return AnalisisMinggu(
        awal = awal,
        acara = acara,
        bentrok = bentrok.filter { it.tanggal in hari },
        harian = harian,
        skor = skorMingguan(harian),
        rawan = mingguRawan(harian),
    )
}
