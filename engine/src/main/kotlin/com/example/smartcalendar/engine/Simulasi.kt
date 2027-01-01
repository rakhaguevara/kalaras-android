package com.example.smartcalendar.engine

import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import kotlin.math.abs

enum class Keputusan { AMAN, BISA_DENGAN_SYARAT, PERTIMBANGKAN_ULANG }

/**
 * Structured reasons behind a decision. These codes and numbers are what explain-result receives;
 * the LLM may only phrase them, never add numbers.
 */
sealed interface Alasan {
    val kode: String

    data class BentrokKeras(
        val tanggal: LocalDate,
        val judulDraf: String,
        val judulLain: String,
        val mulaiLain: Instant,
        val selesaiLain: Instant,
    ) : Alasan {
        override val kode get() = "BENTROK_KERAS"
    }

    data class JedaKurang(val tanggal: LocalDate, val jedaMenit: Long, val minimumMenit: Long) : Alasan {
        override val kode get() = "BENTROK_LUNAK"
    }

    data class IstirahatTerpotong(val tanggal: LocalDate, val jarakMenit: Long, val minimumMenit: Long) : Alasan {
        override val kode get() = "ISTIRAHAT_TERPOTONG"
    }

    data class HariBaruOverload(val tanggal: LocalDate, val dari: Int, val ke: Int) : Alasan {
        override val kode get() = "HARI_BARU_OVERLOAD"
    }

    data class KapasitasTerlewati(val tanggal: LocalDate, val jam: Double, val kapasitas: Double) : Alasan {
        override val kode get() = "KAPASITAS_TERLEWATI"
    }

    data class MingguMenjadiRawan(val dari: Int, val ke: Int) : Alasan {
        override val kode get() = "MINGGU_RAWAN"
    }

    data class SkorMingguanNaik(val dari: Int, val ke: Int) : Alasan {
        override val kode get() = "SKOR_MINGGUAN_NAIK"
    }

    /** Informational: how a day touched by the draft changed. Not a trigger. */
    data class SkorHari(val tanggal: LocalDate, val dari: Int, val ke: Int) : Alasan {
        override val kode get() = "SKOR_HARI"
    }

    /** Informational: weekly score change within the 5-point allowance. Not a trigger. */
    data class SkorMingguan(val dari: Int, val ke: Int) : Alasan {
        override val kode get() = "SKOR_MINGGUAN"
    }
}

data class SlotAlternatif(
    /** The draft occurrence this slot would replace. */
    val idKejadian: String,
    val mulai: Instant,
    val selesai: Instant,
    /** Score of the slot's day once the draft is moved there. */
    val skorHari: Int,
)

data class HasilSimulasi(
    val keputusan: Keputusan,
    val sebelum: AnalisisMinggu,
    val sesudah: AnalisisMinggu,
    /** Conflicts that involve the draft. */
    val bentrokDraf: List<Bentrok>,
    val alasan: List<Alasan>,
    val slotAlternatif: List<SlotAlternatif>,
)

/**
 * F6 "bagaimana kalau": compares the week with and without [draf] and decides (PRD "Aturan keputusan").
 * A draft whose id matches an existing acara replaces it, which is how "geser jadwal" is simulated.
 * [sekarang] keeps alternative slots out of the past.
 */
fun simulasi(
    kalender: Kalender,
    draf: List<Acara>,
    profil: ProfilKapasitas,
    sekarang: Instant,
    tanggalDalamMinggu: LocalDate? = null,
): HasilSimulasi {
    require(draf.isNotEmpty()) { "Simulasi butuh minimal satu draf" }
    val zona = profil.zona
    val awal = awalMinggu(tanggalDalamMinggu ?: draf.minOf { it.mulai }.tanggal(zona))
    val dari = awal.minusDays(1)
    val sampai = awal.plusDays(7)

    val idDraf = draf.map { it.id }.toSet()
    val dasar = kalender.copy(acara = kalender.acara.filter { it.id !in idDraf })
    val drafAktif = draf.map { it.copy(status = StatusAcara.AKTIF) }

    val aktifEksp = ekspansi(dasar.acaraAktif, dari, sampai, zona)
    val drafEksp = ekspansi(drafAktif, dari, sampai, zona)
    val idKejadianDraf = drafEksp.map { it.id }.toSet()
    val berslotSebelum = tugasBerslot(dasar)
    val berslotSesudah = berslotSebelum + drafAktif.mapNotNull { it.tugasId }

    val sebelum = analisisDariEkspansi(awal, aktifEksp, dasar.tugas, berslotSebelum, profil)
    val sesudah = analisisDariEkspansi(awal, aktifEksp + drafEksp, dasar.tugas, berslotSesudah, profil)

    val bentrokDraf = sesudah.bentrok.filter { baru -> baru.acara.any { it.id in idKejadianDraf } }
    val keras = bentrokDraf.filterIsInstance<Bentrok.Keras>()
    val lunak = bentrokDraf.filter { it !is Bentrok.Keras }

    val hariBaruOverload = sesudah.harian.zip(sebelum.harian)
        .filter { (lama, baru) -> lama.kategori == KategoriBeban.OVERLOAD && baru.kategori != KategoriBeban.OVERLOAD }
        .map { (lama, baru) -> Alasan.HariBaruOverload(lama.tanggal, baru.skor, lama.skor) }
    val kapasitasTerlewati = sesudah.harian.zip(sebelum.harian)
        .filter { (baru, lama) -> baru.totalJam > profil.kapasitasJam && lama.totalJam <= profil.kapasitasJam }
        .map { (baru, _) -> Alasan.KapasitasTerlewati(baru.tanggal, baru.totalJam, profil.kapasitasJam) }
    val menjadiRawan = sesudah.rawan && !sebelum.rawan
    val naikMingguan = sesudah.skor - sebelum.skor > EngineConfig.BATAS_KENAIKAN_MINGGUAN

    val bermasalah = keras.flatMap { it.acara } + lunak.flatMap { it.acara }
    val kejadianBermasalah = bermasalah.firstOrNull { it.id in idKejadianDraf }
        ?: drafEksp.sortedBy { it.mulai }.firstOrNull { kejadian ->
            hariBaruOverload.any { it.tanggal == kejadian.mulai.tanggal(zona) }
        }
    val slot = kejadianBermasalah?.let { target ->
        cariSlotAlternatif(
            target = target,
            lainnya = aktifEksp + drafEksp.filter { it.id != target.id },
            awal = awal,
            tugas = dasar.tugas,
            berslot = berslotSesudah,
            profil = profil,
            sekarang = sekarang,
        )
    }.orEmpty()

    val keputusan = when {
        (keras.isNotEmpty() && slot.isEmpty()) || menjadiRawan || hariBaruOverload.size >= 2 ->
            Keputusan.PERTIMBANGKAN_ULANG

        keras.isNotEmpty() || lunak.isNotEmpty() || hariBaruOverload.size == 1 || naikMingguan ||
            kapasitasTerlewati.isNotEmpty() ->
            Keputusan.BISA_DENGAN_SYARAT

        else -> Keputusan.AMAN
    }

    val alasan = buildList {
        keras.forEach { baru ->
            val (d, lain) = if (baru.a.id in idKejadianDraf) baru.a to baru.b else baru.b to baru.a
            add(Alasan.BentrokKeras(baru.tanggal, d.judul, lain.judul, lain.mulai, lain.selesai))
        }
        if (menjadiRawan) add(Alasan.MingguMenjadiRawan(sebelum.skor, sesudah.skor))
        addAll(hariBaruOverload)
        addAll(kapasitasTerlewati)
        lunak.forEach { baru ->
            when (baru) {
                is Bentrok.JedaKurang -> add(
                    Alasan.JedaKurang(baru.tanggal, baru.jeda.toMinutes(), baru.minimum.toMinutes()),
                )

                is Bentrok.IstirahatTerpotong ->
                    add(Alasan.IstirahatTerpotong(baru.tanggal, baru.jarak.toMinutes(), baru.minimum.toMinutes()))

                is Bentrok.Keras -> Unit
            }
        }
        if (naikMingguan) add(Alasan.SkorMingguanNaik(sebelum.skor, sesudah.skor))

        val hariDraf = drafEksp.map { it.mulai.tanggal(zona) }.toSet()
        val sudahDisebut = hariBaruOverload.map { it.tanggal }.toSet()
        sesudah.harian.zip(sebelum.harian)
            .filter { (lama, _) -> lama.tanggal in hariDraf && lama.tanggal !in sudahDisebut }
            .forEach { (lama, baru) -> add(Alasan.SkorHari(lama.tanggal, baru.skor, lama.skor)) }
        if (!naikMingguan) add(Alasan.SkorMingguan(sebelum.skor, sesudah.skor))
    }

    return HasilSimulasi(keputusan, sebelum, sesudah, bentrokDraf, alasan, slot)
}

/**
 * Same-length slots in the same week where [target] causes no conflict and its day stays below
 * overload. At most one slot per day, best first: lowest day score, then closest to the original time.
 */
internal fun cariSlotAlternatif(
    target: Acara,
    lainnya: List<Acara>,
    awal: LocalDate,
    tugas: List<Tugas>,
    berslot: Set<String>,
    profil: ProfilKapasitas,
    sekarang: Instant,
    cocok: (mulai: Instant, selesai: Instant) -> Boolean = { _, _ -> true },
): List<SlotAlternatif> {
    val zona = profil.zona
    val durasi = target.durasi
    val langkah = Duration.ofMinutes(EngineConfig.LANGKAH_SLOT_ALTERNATIF_MENIT)
    val menitAsli = target.mulai.atZone(zona).toLocalTime().toSecondOfDay() / 60

    val terbaikPerHari = hariDalam(awal, awal.plusDays(6)).mapNotNull { tgl ->
        val sekitar = lainnya.filter {
            it.selesai.isAfter(tgl.minusDays(1).awal(zona)) && it.mulai.isBefore(tgl.plusDays(2).awal(zona))
        }
        val batasAkhir = tgl.pada(EngineConfig.JAM_SLOT_AKHIR, zona)
        generateSequence(tgl.pada(EngineConfig.JAM_SLOT_MULAI, zona)) { it.plus(langkah) }
            .takeWhile { !it.plus(durasi).isAfter(batasAkhir) }
            .filter { !it.isBefore(sekarang) && it != target.mulai && cocok(it, it.plus(durasi)) }
            .mapNotNull { mulai ->
                val calon = target.copy(mulai = mulai, selesai = mulai.plus(durasi))
                val acara = sekitar + calon
                val bentrok = deteksiBentrok(acara, profil)
                if (bentrok.any { it.melibatkan(calon.id) }) return@mapNotNull null
                val skor = hitungSkorHarian(listOf(tgl), acara, bentrok, tugas, berslot, profil).single().skor
                if (skor >= EngineConfig.AMBANG_OVERLOAD) return@mapNotNull null
                val menit = mulai.atZone(zona).toLocalTime().toSecondOfDay() / 60
                Triple(SlotAlternatif(target.id, mulai, calon.selesai, skor), skor, abs(menit - menitAsli))
            }
            .minWithOrNull(compareBy({ it.second }, { it.third }, { it.first.mulai }))
    }
    return terbaikPerHari
        .sortedWith(compareBy({ it.second }, { it.third }, { it.first.mulai }))
        .take(EngineConfig.SLOT_ALTERNATIF_MAKS)
        .map { it.first }
}
