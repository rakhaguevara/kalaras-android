package com.example.smartcalendar.data.ai

import com.example.smartcalendar.data.demo.AiTersimpan
import com.example.smartcalendar.domain.ai.LayananAi
import com.example.smartcalendar.domain.ai.PecahanKegiatan
import com.example.smartcalendar.engine.HasilSimulasi
import java.time.ZoneId
import kotlinx.coroutines.delay
import kotlinx.serialization.KSerializer

/** Demo mode: no network, answers from [AiTersimpan] (PTD-Mobile 6.3 and 10). */
class LayananAiDemo(private val tersimpan: () -> AiTersimpan) : LayananAi {
    override val modeDemo = true

    override suspend fun ekstrakAcara(teks: String) =
        jawab(ExtractEventResponse.serializer(), tersimpan().ekstrakAcara(teks))?.let(::validasiExtractEvent)

    override suspend fun pecahKegiatan(judul: String): PecahanKegiatan? {
        val respons = jawab(BreakdownResponse.serializer(), tersimpan().pecahKegiatan(judul)) ?: return null
        val sah = validasiBreakdown(respons) as? HasilValidasi.Sah ?: return null
        return PecahanKegiatan(sah.nilai, respons.catatan)
    }

    override suspend fun bacaPosterContoh() =
        jawab(ReadDocumentResponse.serializer(), tersimpan().bacaPosterContoh())?.let(::validasiReadDocument)

    // explain-result is not called in demo mode, so this is always the template.
    override fun jelaskan(hasil: HasilSimulasi, zona: ZoneId) = pilihPenjelasan(null, hasil, zona)

    private suspend fun <T> jawab(serializer: KSerializer<T>, json: String?): T? {
        // A short pause so the "AI sedang menyusun" state is visible, as with a live call.
        delay(JEDA_DEMO_MS)
        return json?.let { runCatching { JsonAi.decodeFromString(serializer, it) }.getOrNull() }
    }

    private companion object {
        const val JEDA_DEMO_MS = 700L
    }
}
