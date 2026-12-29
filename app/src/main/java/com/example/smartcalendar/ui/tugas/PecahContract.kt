package com.example.smartcalendar.feature.tugas

import com.example.smartcalendar.engine.HasilPenyusunan
import com.example.smartcalendar.engine.Langkah
import com.example.smartcalendar.engine.Tugas
import java.time.ZoneId

internal enum class SumberLangkah { AI, CADANGAN }

internal data class BarisLangkah(val langkah: Langkah, val estimasiMin: Double?, val estimasiMaks: Double?)

internal data class PecahUiState(
    val tugas: Tugas? = null,
    val zona: ZoneId,
    val memuat: Boolean = true,
    val sumber: SumberLangkah = SumberLangkah.AI,
    val catatanAi: String? = null,
    val langkah: List<BarisLangkah> = emptyList(),
    val menyusun: Boolean = false,
    val hasil: HasilPenyusunan? = null,
    /** True once the blocks are in the calendar, so a second tap does nothing. */
    val tersimpan: Boolean = false,
) {
    val totalJam: Double get() = langkah.sumOf { it.langkah.durasiJam }
}

internal sealed interface PecahEvent {
    data class UbahDurasi(val id: String, val selisihJam: Double) : PecahEvent
    data class Hapus(val id: String) : PecahEvent
    data object Susun : PecahEvent
    /** Back from the plan to the step list. */
    data object UbahLangkah : PecahEvent
    data object Masukkan : PecahEvent
}

internal sealed interface PecahEfek {
    data class Selesai(val pesan: String) : PecahEfek
}
