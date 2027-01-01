package com.example.smartcalendar.engine

import java.time.Instant

/** What the user sees on a task card, always derived from its steps and never stored. */
enum class TahapTugas { SELESAI, BERJALAN, AKAN_DATANG }

/** A task without steps counts as one step, so its progress is 0 or 100. */
val Tugas.kemajuanPersen: Int
    get() = when {
        status == StatusTugas.SELESAI -> 100
        langkah.isEmpty() -> 0
        else -> Math.round(langkah.count { it.selesai } * 100.0 / langkah.size).toInt()
    }

val Tugas.tahap: TahapTugas
    get() = when {
        status == StatusTugas.SELESAI -> TahapTugas.SELESAI
        langkah.any { it.selesai } -> TahapTugas.BERJALAN
        else -> TahapTugas.AKAN_DATANG
    }

/** Ticks or unticks one step; the task is finished exactly when every step is. */
fun Tugas.centang(langkahId: String): Tugas {
    val baru = langkah.map { if (it.id == langkahId) it.copy(selesai = !it.selesai) else it }
    return copy(
        langkah = baru,
        status = if (baru.isNotEmpty() && baru.all { it.selesai }) StatusTugas.SELESAI else StatusTugas.BELUM,
    )
}

fun Tugas.selesaikan(): Tugas = copy(status = StatusTugas.SELESAI, langkah = langkah.map { it.copy(selesai = true) })

/** Work blocks that ended while their task is still unfinished. */
fun blokTerlewat(kalender: Kalender, sekarang: Instant): List<Acara> {
    val belum = kalender.tugas.filter { it.status == StatusTugas.BELUM }.map { it.id }.toSet()
    return kalender.acaraAktif.filter { it.tugasId in belum && !it.selesai.isAfter(sekarang) }
}
