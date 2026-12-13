package com.example.smartcalendar.data.ai

import com.example.smartcalendar.data.demo.AiTersimpan
import kotlinx.coroutines.delay
import kotlinx.serialization.KSerializer

/**
 * Entry point to the Edge Functions. Every call returns null on failure, so callers always have a
 * fallback path (manual form, generic steps, template text). Responses are raw contract objects;
 * callers run the validators in ValidasiAi before using them.
 */
interface LayananAi {
    /** True when the answers come from stored demo responses instead of a live model. */
    val modeDemo: Boolean

    suspend fun ekstrakAcara(teks: String): ExtractEventResponse?
    suspend fun pecahKegiatan(judul: String): BreakdownResponse?
    suspend fun bacaPosterContoh(): ReadDocumentResponse?
}

/** Demo mode: no network, answers from [AiTersimpan] (PTD-Mobile 6.3 and 10). */
class LayananAiDemo(private val tersimpan: () -> AiTersimpan) : LayananAi {
    override val modeDemo = true

    override suspend fun ekstrakAcara(teks: String) =
        jawab(ExtractEventResponse.serializer(), tersimpan().ekstrakAcara(teks))

    override suspend fun pecahKegiatan(judul: String) =
        jawab(BreakdownResponse.serializer(), tersimpan().pecahKegiatan(judul))

    override suspend fun bacaPosterContoh() =
        jawab(ReadDocumentResponse.serializer(), tersimpan().bacaPosterContoh())

    private suspend fun <T> jawab(serializer: KSerializer<T>, json: String?): T? {
        // A short pause so the "AI sedang menyusun" state is visible, as with a live call.
        delay(JEDA_DEMO_MS)
        return json?.let { runCatching { JsonAi.decodeFromString(serializer, it) }.getOrNull() }
    }

    private companion object {
        const val JEDA_DEMO_MS = 700L
    }
}
