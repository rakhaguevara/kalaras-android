package com.example.smartcalendar.ui.tugas

import com.example.smartcalendar.data.ai.HasilBacaDokumen
import java.time.LocalDate
import java.time.ZoneId

internal enum class TahapBaca { AWAL, MEMBACA, TINJAU, GAGAL }

internal data class BacaUiState(
    val tahap: TahapBaca = TahapBaca.AWAL,
    val modeDemo: Boolean = true,
    val zona: ZoneId,
    val hariIni: LocalDate,
    val hasil: HasilBacaDokumen? = null,
    /** Indexes into hasil.tanggal the user picked. Nothing is saved before this. */
    val dipilih: Set<Int> = emptySet(),
    /** Dates the user filled in for items the document did not state clearly. */
    val tanggalIsian: Map<Int, LocalDate> = emptyMap(),
    /** Item whose date picker is open. */
    val mengisiTanggal: Int? = null,
    /** True once the deadlines are saved, so a second tap does nothing. */
    val tersimpan: Boolean = false,
) {
    fun tanggalAkhir(indeks: Int): LocalDate? =
        tanggalIsian[indeks] ?: hasil?.tanggal?.getOrNull(indeks)?.let { it.selesai ?: it.mulai }
    fun bisaDipilih(indeks: Int): Boolean = tanggalAkhir(indeks) != null
}

internal sealed interface BacaEvent {
    data object BacaContoh : BacaEvent
    data class Pilih(val indeks: Int) : BacaEvent
    data class BukaPilihTanggal(val indeks: Int) : BacaEvent
    data object TutupPilihTanggal : BacaEvent
    data class IsiTanggal(val indeks: Int, val tanggal: LocalDate) : BacaEvent
    data object Masukkan : BacaEvent
}

internal sealed interface BacaEfek {
    data class Selesai(val pesan: String) : BacaEfek
}
