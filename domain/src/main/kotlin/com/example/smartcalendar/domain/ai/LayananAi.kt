package com.example.smartcalendar.domain.ai

import com.example.smartcalendar.engine.HasilSimulasi
import com.example.smartcalendar.engine.Penjelasan
import java.time.ZoneId

/**
 * What the screens may ask the AI. Implementations validate the model's output before returning it,
 * and return null on failure so callers always have a fallback (manual form, generic steps).
 */
interface LayananAi {
    /** True when the answers come from stored demo responses instead of a live model. */
    val modeDemo: Boolean

    suspend fun ekstrakAcara(teks: String): List<DrafEkstraksi>?

    suspend fun pecahKegiatan(judul: String): PecahanKegiatan?

    suspend fun bacaPosterContoh(): HasilBacaDokumen?

    /** Text that explains an engine result; never invents numbers. */
    fun jelaskan(hasil: HasilSimulasi, zona: ZoneId): Penjelasan
}
