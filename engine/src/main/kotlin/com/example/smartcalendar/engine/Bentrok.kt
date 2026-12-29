package com.example.smartcalendar.engine

import java.time.Duration
import java.time.LocalDate

/**
 * Hard and soft conflicts (PRD "Tiga level bentrok"). The third level, load pressure,
 * comes from [RincianSkor] and [AnalisisMinggu.rawan].
 */
sealed interface Bentrok {
    /** The day the conflict is reported on. */
    val tanggal: LocalDate
    val acara: List<Acara>

    fun melibatkan(id: String): Boolean = acara.any { it.id == id }

    /** Two acara overlap in time. */
    data class Keras(val a: Acara, val b: Acara, override val tanggal: LocalDate, val irisan: Duration) : Bentrok {
        override val acara get() = listOf(a, b)
    }

    /** Gap shorter than the minimum break (plus transit when the locations differ). */
    data class JedaKurang(
        val sebelum: Acara,
        val sesudah: Acara,
        override val tanggal: LocalDate,
        val jeda: Duration,
        val minimum: Duration,
    ) : Bentrok {
        override val acara get() = listOf(sebelum, sesudah)
    }

    /** Last acara of [tanggal] ends too close to the first acara of the next day. */
    data class IstirahatTerpotong(
        val terakhir: Acara,
        val pertamaBesok: Acara,
        override val tanggal: LocalDate,
        val jarak: Duration,
        val minimum: Duration,
    ) : Bentrok {
        override val acara get() = listOf(terakhir, pertamaBesok)
    }
}

internal fun lokasiBerbeda(a: Acara, b: Acara): Boolean {
    val la = a.lokasi?.trim()?.takeIf { it.isNotEmpty() } ?: return false
    val lb = b.lokasi?.trim()?.takeIf { it.isNotEmpty() } ?: return false
    return !la.equals(lb, ignoreCase = true)
}

/**
 * Consecutive non-overlapping pairs within each start day. "Previous" is the acara with the latest
 * end so far, so a long acara is not skipped by a short one nested inside it.
 */
internal fun pasanganBerurutan(acara: List<Acara>, profil: ProfilKapasitas): List<Pair<Acara, Acara>> =
    acara.groupBy { it.mulai.tanggal(profil.zona) }.values.flatMap { hariIni ->
        val urut = hariIni.sortedWith(compareBy({ it.mulai }, { it.selesai }))
        val hasil = mutableListOf<Pair<Acara, Acara>>()
        var prev: Acara? = null
        for (b in urut) {
            val sebelumnya = prev
            if (sebelumnya != null && !b.mulai.isBefore(sebelumnya.selesai)) hasil += sebelumnya to b
            if (sebelumnya == null || b.selesai.isAfter(sebelumnya.selesai)) prev = b
        }
        hasil
    }

/** [acara] must already be expanded occurrences of active acara. */
fun deteksiBentrok(acara: List<Acara>, profil: ProfilKapasitas): List<Bentrok> {
    val zona = profil.zona
    val hasil = mutableListOf<Bentrok>()

    val urut = acara.sortedBy { it.mulai }
    for (i in urut.indices) {
        val a = urut[i]
        for (j in i + 1 until urut.size) {
            val b = urut[j]
            if (!b.mulai.isBefore(a.selesai)) break
            val irisan = Duration.between(b.mulai, minOf(a.selesai, b.selesai))
            hasil += Bentrok.Keras(a, b, b.mulai.tanggal(zona), irisan)
        }
    }

    for ((a, b) in pasanganBerurutan(acara, profil)) {
        val minimum = profil.jedaMin + if (lokasiBerbeda(a, b)) profil.transit else Duration.ZERO
        val jeda = Duration.between(a.selesai, b.mulai)
        if (jeda < minimum) hasil += Bentrok.JedaKurang(a, b, a.mulai.tanggal(zona), jeda, minimum)
    }

    val perHari = acara.groupBy { it.mulai.tanggal(zona) }
    val minimumIstirahat = profil.tidurMin + EngineConfig.PERSIAPAN_PAGI
    for ((tgl, hariIni) in perHari) {
        val besok = perHari[tgl.plusDays(1)] ?: continue
        val terakhir = hariIni.maxBy { it.selesai }
        val pertama = besok.minBy { it.mulai }
        val jarak = Duration.between(terakhir.selesai, pertama.mulai)
        // A negative gap is an overlap, already reported as Keras.
        if (!jarak.isNegative && jarak < minimumIstirahat) {
            hasil += Bentrok.IstirahatTerpotong(terakhir, pertama, tgl, jarak, minimumIstirahat)
        }
    }
    return hasil
}
