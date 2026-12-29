package com.example.smartcalendar.engine

import java.time.Duration
import java.time.Instant
import java.time.LocalDate

/** One step of a broken-down activity. [durasiJam] is the midpoint of the AI estimate or the user's value. */
data class Langkah(val id: String, val urutan: Int, val judul: String, val durasiJam: Double) {
    init {
        require(durasiJam > 0) { "Langkah $id: durasi harus lebih dari 0" }
    }

    companion object {
        fun dariEstimasi(id: String, urutan: Int, judul: String, jamMin: Double, jamMaks: Double) =
            Langkah(id, urutan, judul, (jamMin + jamMaks) / 2)
    }
}

data class BlokKerja(val langkahId: String, val judul: String, val mulai: Instant, val selesai: Instant) {
    /** Placed blocks enter the calendar only as drafts, until the user confirms. */
    fun keAcaraDraf(id: String, tugasId: String?): Acara =
        Acara(id, judul, KategoriAcara.TUGAS, mulai, selesai, status = StatusAcara.DRAF, tugasId = tugasId)
}

sealed interface HasilPenyusunan {
    data class Rencana(val blok: List<BlokKerja>) : HasilPenyusunan

    /** Not everything fits. Nothing is forced; the UI suggests moving the deadline or cutting scope. */
    data class TidakMuat(
        val kekuranganJam: Double,
        val hariTerpadat: LocalDate?,
        val langkahTidakMuat: List<String>,
        /** Blocks that did fit, for showing a partial picture. */
        val blokTerpasang: List<BlokKerja>,
    ) : HasilPenyusunan
}

/**
 * F10 scheduler (PRD "Penyusunan jadwal"). Greedy, backwards from the deadline:
 * - the last workable day is [EngineConfig.PENYANGGA_HARI] before the deadline;
 * - steps go from last to first, each block ending before the block placed after it, so step order is kept;
 * - among days that still leave room for the earlier work, the day with the lowest S_d wins
 *   (ties go to the later day); the block takes the latest free gap on that day;
 * - a block is sized to what the day can take, between [EngineConfig.BLOK_MIN] and
 *   [EngineConfig.BLOK_MAKS], never leaving a remainder shorter than BLOK_MIN;
 * - a placement is refused if it creates a conflict, pushes the day to overload, or exceeds capacity.
 */
fun susunJadwal(
    kalender: Kalender,
    langkah: List<Langkah>,
    tenggat: Instant,
    profil: ProfilKapasitas,
    sekarang: Instant,
    tugasId: String? = null,
): HasilPenyusunan {
    val zona = profil.zona
    val urut = langkah.sortedBy { it.urutan }
    if (urut.isEmpty()) return HasilPenyusunan.Rencana(emptyList())
    val durasi = urut.map { durasiLangkah(it) }

    val hariMulai = sekarang.tanggal(zona)
    val hariAkhir = tenggat.tanggal(zona).minusDays(EngineConfig.PENYANGGA_HARI)
    if (hariAkhir.isBefore(hariMulai)) {
        return HasilPenyusunan.TidakMuat(
            kekuranganJam = durasi.sumOf { it.jam() },
            hariTerpadat = null,
            langkahTidakMuat = urut.map { it.id },
            blokTerpasang = emptyList(),
        )
    }

    val penyusun = Penyusun(
        acara = ekspansi(kalender.acaraAktif, hariMulai.minusDays(1), hariAkhir.plusDays(1), zona).toMutableList(),
        tugas = kalender.tugas,
        berslot = tugasBerslot(kalender) + listOfNotNull(tugasId),
        profil = profil,
        sekarang = sekarang,
        hariMulai = hariMulai,
        hariAkhir = hariAkhir,
    )

    var batas = minOf(tenggat, hariAkhir.plusDays(1).awal(zona))
    var sisaSebelum = durasi.fold(Duration.ZERO, Duration::plus)
    val terpasang = mutableListOf<BlokKerja>()
    val kurang = mutableMapOf<Langkah, Duration>()

    for (i in urut.indices.reversed()) {
        val langkah = urut[i]
        var sisaLangkah = durasi[i]
        sisaSebelum -= sisaLangkah
        while (!sisaLangkah.isZero) {
            val penempatan =
                penyusun.pilih("blok-${terpasang.size}", langkah.judul, tugasId, sisaLangkah, sisaSebelum, batas)
                    ?: break
            penyusun.tambah(penempatan)
            terpasang += BlokKerja(langkah.id, langkah.judul, penempatan.mulai, penempatan.selesai)
            sisaLangkah -= penempatan.durasi
            batas = penempatan.mulai
        }
        if (!sisaLangkah.isZero) kurang[langkah] = sisaLangkah
    }

    val blok = terpasang.sortedBy { it.mulai }
    if (kurang.isEmpty()) return HasilPenyusunan.Rencana(blok)
    return HasilPenyusunan.TidakMuat(
        kekuranganJam = kurang.values.sumOf { it.jam() },
        hariTerpadat = hariDalam(hariMulai, hariAkhir).maxByOrNull { penyusun.rincian(it).skor },
        langkahTidakMuat = kurang.keys.sortedBy { it.urutan }.map { it.id },
        blokTerpasang = blok,
    )
}

/** Step length rounded up to the grid, at least one minimum block. */
internal fun durasiLangkah(langkah: Langkah): Duration {
    val grid = EngineConfig.GRID_MENIT
    val menit = Math.ceil(langkah.durasiJam * 60 / grid).toLong() * grid
    return Duration.ofMinutes(maxOf(menit, EngineConfig.BLOK_MIN.toMinutes()))
}

/**
 * Largest block size up to [maks] (grid-aligned) that leaves the rest of the step either empty or
 * at least [EngineConfig.BLOK_MIN]; null if no such size reaches BLOK_MIN.
 */
internal fun ukuranBlok(maks: Duration, sisaLangkah: Duration): Duration? {
    val grid = EngineConfig.GRID_MENIT
    val min = EngineConfig.BLOK_MIN
    var ukuran = Duration.ofMinutes(minOf(maks, EngineConfig.BLOK_MAKS, sisaLangkah).toMinutes() / grid * grid)
    val sisa = sisaLangkah - ukuran
    if (!sisa.isZero && sisa < min) ukuran = sisaLangkah - min
    return ukuran.takeIf { it >= min }
}

private class Penyusun(
    val acara: MutableList<Acara>,
    val tugas: List<Tugas>,
    val berslot: Set<String>,
    val profil: ProfilKapasitas,
    val sekarang: Instant,
    val hariMulai: LocalDate,
    val hariAkhir: LocalDate,
) {
    private val zona = profil.zona
    private val grid = Duration.ofMinutes(EngineConfig.GRID_MENIT)
    private val cache = mutableMapOf<LocalDate, RincianSkor>()

    private fun sekitar(tgl: LocalDate): List<Acara> {
        val awalRentang = tgl.minusDays(1).awal(zona)
        val akhirRentang = tgl.plusDays(2).awal(zona)
        return acara.filter { it.selesai.isAfter(awalRentang) && it.mulai.isBefore(akhirRentang) }
    }

    private fun skor(tgl: LocalDate, daftar: List<Acara>, bentrok: List<Bentrok>) =
        hitungSkorHarian(listOf(tgl), daftar, bentrok, tugas, berslot, profil).single()

    fun rincian(tgl: LocalDate): RincianSkor = cache.getOrPut(tgl) {
        val daftar = sekitar(tgl)
        skor(tgl, daftar, deteksiBentrok(daftar, profil))
    }

    fun tambah(blok: Acara) {
        acara += blok
        val tgl = blok.mulai.tanggal(zona)
        listOf(tgl.minusDays(1), tgl, tgl.plusDays(1)).forEach { cache.remove(it) }
    }

    private fun awalJendela(tgl: LocalDate): Instant =
        maxOf(tgl.pada(EngineConfig.JAM_SLOT_MULAI, zona), bulatkanAtas(sekarang, zona))

    private fun sisaKapasitas(tgl: LocalDate): Double = profil.kapasitasJam - rincian(tgl).totalJam

    /** Hours a day could still take, ignoring slot shapes. Used only to keep room for earlier work. */
    private fun ruang(tgl: LocalDate): Double {
        val jendela = Duration.between(awalJendela(tgl), tgl.pada(EngineConfig.JAM_SLOT_AKHIR, zona))
        if (jendela.isNegative) return 0.0
        return maxOf(0.0, minOf(sisaKapasitas(tgl), jendela.jam()))
    }

    private class Kandidat(val tanggal: LocalDate, val blok: Acara, val skorSebelum: Int)

    fun pilih(
        id: String,
        judul: String,
        tugasId: String?,
        sisaLangkah: Duration,
        sisaSebelum: Duration,
        batas: Instant,
    ): Acara? {
        val hariBatas = batas.minusNanos(1).tanggal(zona)
        val hari = hariDalam(hariMulai, if (hariBatas.isBefore(hariAkhir)) hariBatas else hariAkhir)
        val kandidat = hari.mapNotNull { tgl -> kandidatHari(tgl, id, judul, tugasId, sisaLangkah, batas) }
        if (kandidat.isEmpty()) return null

        // Room on the days before each candidate day, for the work that still has to come earlier.
        val ruangSebelumHari = mutableMapOf<LocalDate, Double>()
        var kumulatif = 0.0
        for (tgl in hari) {
            ruangSebelumHari[tgl] = kumulatif
            kumulatif += ruang(tgl)
        }
        val layak = kandidat.filter { calon ->
            val sisaSesudah = profil.kapasitasJam - rincian(calon.tanggal).totalJam - calon.blok.durasi.jam()
            val pagi = Duration.between(awalJendela(calon.tanggal), calon.blok.mulai).jam().coerceAtLeast(0.0)
            val ruangPagi = minOf(sisaSesudah, pagi).coerceAtLeast(0.0)
            val dibutuhkan = (sisaSebelum + sisaLangkah - calon.blok.durasi).jam()
            ruangSebelumHari.getValue(calon.tanggal) + ruangPagi >= dibutuhkan - 1e-9
        }
        val pilihan = if (layak.isNotEmpty()) {
            layak.minWith(compareBy<Kandidat> { it.skorSebelum }.thenByDescending { it.tanggal })
        } else {
            kandidat.maxBy { it.tanggal }
        }
        return pilihan.blok
    }

    /** The largest block in the latest free gap of [tgl], if the day can take one at all. */
    private fun kandidatHari(
        tgl: LocalDate,
        id: String,
        judul: String,
        tugasId: String?,
        sisaLangkah: Duration,
        batas: Instant,
    ): Kandidat? {
        val sebelum = rincian(tgl)
        val kapasitas = durasiJam(sisaKapasitas(tgl))
        val maks = ukuranBlok(kapasitas, sisaLangkah) ?: return null

        val sekitarHari = sekitar(tgl)
        for ((awalCelah, akhirCelah) in celahKosong(tgl, sekitarHari, batas)) {
            var ukuran = ukuranBlok(minOf(maks, Duration.between(awalCelah, akhirCelah)), sisaLangkah)
            while (ukuran != null) {
                val mulai = akhirCelah.minus(ukuran)
                val calon = Acara(id, judul, KategoriAcara.TUGAS, mulai, akhirCelah, tugasId = tugasId)
                val daftar = sekitarHari + calon
                val bentrok = deteksiBentrok(daftar, profil)
                // A conflict here is the rest rule at the edge of the day; an earlier gap may still work.
                if (bentrok.any { it.melibatkan(id) }) break
                if (skor(tgl, daftar, bentrok).skor <
                    EngineConfig.AMBANG_OVERLOAD
                ) {
                    return Kandidat(tgl, calon, sebelum.skor)
                }
                ukuran = ukuranBlok(ukuran - grid, sisaLangkah)
            }
        }
        return null
    }

    /** Free gaps of [tgl]'s window (grid-aligned, keeping the minimum break around acara), latest first. */
    private fun celahKosong(tgl: LocalDate, sekitarHari: List<Acara>, batas: Instant): List<Pair<Instant, Instant>> {
        val awal = awalJendela(tgl)
        val akhir = minOf(tgl.pada(EngineConfig.JAM_SLOT_AKHIR, zona), batas)
        if (!akhir.isAfter(awal)) return emptyList()

        val sibuk = sekitarHari
            .map { it.mulai.minus(profil.jedaMin) to it.selesai.plus(profil.jedaMin) }
            .filter { (dari, sampai) -> dari.isBefore(akhir) && sampai.isAfter(awal) }
            .sortedBy { it.first }
        val celah = mutableListOf<Pair<Instant, Instant>>()
        var kursor = awal
        for ((dari, sampai) in sibuk) {
            if (dari.isAfter(kursor)) celah += kursor to dari
            if (sampai.isAfter(kursor)) kursor = sampai
        }
        if (akhir.isAfter(kursor)) celah += kursor to akhir
        return celah
            .map { (dari, sampai) -> bulatkanAtas(dari, zona) to bulatkanBawah(minOf(sampai, akhir), zona) }
            .filter { (dari, sampai) -> Duration.between(dari, sampai) >= EngineConfig.BLOK_MIN }
            .reversed()
    }
}
