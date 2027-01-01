package com.example.smartcalendar.engine

import java.time.Instant
import java.time.LocalDate

/** One safe move that lightens a day. Nothing changes until the user accepts it. */
data class SaranRingankan(
    val acara: Acara,
    val mulai: Instant,
    val selesai: Instant,
    val skorSebelum: Int,
    val skorSesudah: Int,
    val jamSebelum: Double,
    val jamSesudah: Double,
    /** The day that receives the work, before and after. */
    val skorTujuanSebelum: Int,
    val skorTujuanSesudah: Int,
) {
    val sesudahDipindah: Acara get() = acara.copy(mulai = mulai, selesai = selesai)
}

/**
 * Picks the user's own work block with the farthest deadline first, then a one-off flexible acara.
 * Classes and other fixed acara are never suggested. Null when nothing can be moved safely.
 */
fun saranRingankan(
    kalender: Kalender,
    tanggal: LocalDate,
    profil: ProfilKapasitas,
    sekarang: Instant,
): SaranRingankan? {
    val zona = profil.zona
    val minggu = analisisMinggu(kalender, tanggal, profil)
    val sebelum = minggu.hari(tanggal) ?: return null
    val deadline = kalender.tugas.associate { it.id to it.deadline }
    val calon = kalender.acaraAktif
        .filter { it.aturanUlang == null && it.mulai.tanggal(zona) == tanggal && it.mulai.isAfter(sekarang) }
        .filter { it.tugasId in deadline || it.fleksibel }
        .sortedByDescending { deadline[it.tugasId] ?: Instant.MIN }

    return calon.firstNotNullOfOrNull { acara ->
        val slot = slotHariLain(kalender, acara, tanggal, deadline[acara.tugasId], profil, sekarang)
            ?: return@firstNotNullOfOrNull null
        val dipindah = acara.copy(mulai = slot.mulai, selesai = slot.selesai)
        val kalenderBaru = kalender.copy(acara = kalender.acara.map { if (it.id == acara.id) dipindah else it })
        val tujuan = slot.mulai.tanggal(zona)
        val sesudah = analisisMinggu(kalenderBaru, tanggal, profil).hari(tanggal)
            ?: return@firstNotNullOfOrNull null
        SaranRingankan(
            acara = acara,
            mulai = slot.mulai,
            selesai = slot.selesai,
            skorSebelum = sebelum.skor,
            skorSesudah = sesudah.skor,
            jamSebelum = sebelum.totalJam,
            jamSesudah = sesudah.totalJam,
            skorTujuanSebelum = analisisMinggu(kalender, tujuan, profil).hari(tujuan)?.skor ?: 0,
            skorTujuanSesudah = analisisMinggu(kalenderBaru, tujuan, profil).hari(tujuan)?.skor ?: 0,
        )
    }
}

/** A conflict-free slot on another day, this week first and then the next, never past [batas]. */
private fun slotHariLain(
    kalender: Kalender,
    acara: Acara,
    tanggal: LocalDate,
    batas: Instant?,
    profil: ProfilKapasitas,
    sekarang: Instant,
): SlotAlternatif? {
    val zona = profil.zona
    val mingguIni = awalMinggu(tanggal)
    return listOf(mingguIni, mingguIni.plusWeeks(1)).firstNotNullOfOrNull { awal ->
        cariSlotAlternatif(
            target = acara,
            lainnya = ekspansi(kalender.acaraAktif, awal.minusDays(1), awal.plusDays(7), zona)
                .filter { it.id != acara.id },
            awal = awal,
            tugas = kalender.tugas,
            berslot = tugasBerslot(kalender),
            profil = profil,
            sekarang = sekarang,
            cocok = { mulai, selesai ->
                mulai.tanggal(zona) != tanggal && (batas == null || !selesai.isAfter(batas))
            },
        ).firstOrNull { muatKapasitas(kalender, acara, it, profil) }
    }
}

/** Moving work away must not push the other day over its capacity. */
private fun muatKapasitas(kalender: Kalender, acara: Acara, slot: SlotAlternatif, profil: ProfilKapasitas): Boolean {
    val tujuan = slot.mulai.tanggal(profil.zona)
    val dipindah = acara.copy(mulai = slot.mulai, selesai = slot.selesai)
    val sesudah = kalender.copy(acara = kalender.acara.map { if (it.id == acara.id) dipindah else it })
    return (analisisMinggu(sesudah, tujuan, profil).hari(tujuan)?.totalJam ?: 0.0) <= profil.kapasitasJam
}
