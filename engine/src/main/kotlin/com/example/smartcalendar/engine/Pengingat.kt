package com.example.smartcalendar.engine

import java.time.Instant

/** F11: unfinished tasks due within [EngineConfig.JENDELA_DEADLINE] that have no work block yet. */
fun tugasPerluDiingatkan(kalender: Kalender, sekarang: Instant): List<Tugas> {
    val berslot = kalender.acaraAktif.mapNotNull { it.tugasId }.toSet()
    val batas = sekarang.plus(EngineConfig.JENDELA_DEADLINE)
    return kalender.tugas
        .filter { it.status == StatusTugas.BELUM && it.id !in berslot }
        .filter { it.deadline.isAfter(sekarang) && !it.deadline.isAfter(batas) }
        .sortedBy { it.deadline }
}
