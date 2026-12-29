package com.example.smartcalendar.ui.tambah

import com.example.smartcalendar.data.ai.DrafEkstraksi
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

internal fun keForm(ekstraksi: DrafEkstraksi, id: String, zona: ZoneId): FormDraf {
    val mulai = ekstraksi.mulai?.atZone(zona)
    val hari = ekstraksi.aturanUlang?.hari ?: setOfNotNull(mulai?.dayOfWeek)
    return FormDraf(
        id = id,
        judul = ekstraksi.judul.orEmpty(),
        kategori = ekstraksi.kategori,
        hari = hari,
        ulang = ekstraksi.aturanUlang != null,
        jamMulai = mulai?.toLocalTime(),
        jamSelesai = ekstraksi.selesai?.atZone(zona)?.toLocalTime(),
        lokasi = ekstraksi.lokasi.orEmpty(),
    )
}

/**
 * Each chosen weekday lands on its next date from [hariIni]. A weekly event is one acara starting on
 * the earliest of those dates; otherwise every day becomes its own one-off acara. Always drafts.
 * [f] must be complete ([FormDraf.lengkap]).
 */
internal fun keAcara(form: FormDraf, hariIni: LocalDate, zona: ZoneId): List<Acara> {
    val tanggal = form.hari.associateWith { tanggalBerikut(hariIni, it) }
    fun buat(id: String, pada: LocalDate, ulang: AturanUlang?): Acara {
        val mulai = pada.atTime(form.jamMulai!!).atZone(zona).toInstant()
        var selesai = pada.atTime(form.jamSelesai!!).atZone(zona).toInstant()
        if (!selesai.isAfter(mulai)) selesai = selesai.plus(Duration.ofDays(1))
        return Acara(
            id,
            form.judul.trim(),
            form.kategori!!,
            mulai,
            selesai,
            form.lokasi.trim().ifEmpty {
                null
            },
            StatusAcara.DRAF,
            ulang,
        )
    }
    return if (form.ulang) {
        listOf(buat(form.id, tanggal.values.min(), AturanUlang(form.hari)))
    } else {
        tanggal.entries.sortedBy { it.value }.mapIndexed { i, (_, pada) ->
            buat(
                if (i ==
                    0
                ) {
                    form.id
                } else {
                    "${form.id}-$i"
                },
                pada,
                null,
            )
        }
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
