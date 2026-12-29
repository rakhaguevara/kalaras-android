package com.example.smartcalendar.feature.tambah

import com.example.smartcalendar.domain.ai.DrafEkstraksi
import com.example.smartcalendar.engine.Acara
import com.example.smartcalendar.engine.AturanUlang
import com.example.smartcalendar.engine.SlotAlternatif
import com.example.smartcalendar.engine.StatusAcara
import java.time.DayOfWeek
import java.time.Duration
import java.time.LocalDate
import java.time.ZoneId

// Pure conversions used by TambahViewModel: AI draft -> form -> engine acara.

internal fun tanggalBerikut(dari: LocalDate, hari: DayOfWeek): LocalDate =
    (0L..6L).map { dari.plusDays(it) }.first { it.dayOfWeek == hari }

internal fun keForm(d: DrafEkstraksi, id: String, z: ZoneId): FormDraf {
    val mulai = d.mulai?.atZone(z)
    val hari = d.aturanUlang?.hari ?: setOfNotNull(mulai?.dayOfWeek)
    return FormDraf(
        id = id,
        judul = d.judul.orEmpty(),
        kategori = d.kategori,
        hari = hari,
        ulang = d.aturanUlang != null,
        jamMulai = mulai?.toLocalTime(),
        jamSelesai = d.selesai?.atZone(z)?.toLocalTime(),
        lokasi = d.lokasi.orEmpty(),
    )
}

/**
 * Each chosen weekday lands on its next date from [hariIni]. A weekly event is one acara starting on
 * the earliest of those dates; otherwise every day becomes its own one-off acara. Always drafts.
 * [f] must be complete ([FormDraf.lengkap]).
 */
internal fun keAcara(f: FormDraf, hariIni: LocalDate, z: ZoneId): List<Acara> {
    val tanggal = f.hari.associateWith { tanggalBerikut(hariIni, it) }
    fun buat(id: String, tgl: LocalDate, ulang: AturanUlang?): Acara {
        val mulai = tgl.atTime(f.jamMulai!!).atZone(z).toInstant()
        var selesai = tgl.atTime(f.jamSelesai!!).atZone(z).toInstant()
        if (!selesai.isAfter(mulai)) selesai = selesai.plus(Duration.ofDays(1))
        return Acara(id, f.judul.trim(), f.kategori!!, mulai, selesai, f.lokasi.trim().ifEmpty { null }, StatusAcara.DRAF, ulang)
    }
    return if (f.ulang) {
        listOf(buat(f.id, tanggal.values.min(), AturanUlang(f.hari)))
    } else {
        tanggal.entries.sortedBy { it.value }.mapIndexed { i, (_, tgl) -> buat(if (i == 0) f.id else "${f.id}-$i", tgl, null) }
    }
}

/**
 * Applies an alternative slot to the drafts. For a weekly draft only the problematic weekday moves:
 * that day leaves the original rule and becomes its own weekly acara at the slot's day and time.
 */
internal fun geserKeSlot(draf: List<Acara>, slot: SlotAlternatif, zona: ZoneId): List<Acara> {
    val idInduk = slot.idKejadian.substringBefore(Acara.PEMISAH_KEJADIAN)
    val asli = draf.firstOrNull { it.id == idInduk } ?: return draf
    val aturan = asli.aturanUlang
        ?: return draf.map { if (it.id == idInduk) it.copy(mulai = slot.mulai, selesai = slot.selesai) else it }

    val hariLama = LocalDate.parse(slot.idKejadian.substringAfter(Acara.PEMISAH_KEJADIAN)).dayOfWeek
    val hariBaru = slot.mulai.atZone(zona).dayOfWeek
    val sisa = aturan.hari - hariLama
    val pindahan = asli.copy(
        id = if (sisa.isEmpty()) asli.id else "${asli.id}-${hariBaru.name.lowercase()}",
        mulai = slot.mulai,
        selesai = slot.selesai,
        aturanUlang = AturanUlang(setOf(hariBaru), aturan.sampai),
    )
    if (sisa.isEmpty()) return draf.map { if (it.id == idInduk) pindahan else it }
    return draf.map { if (it.id == idInduk) it.copy(aturanUlang = aturan.copy(hari = sisa)) else it } + pindahan
}
