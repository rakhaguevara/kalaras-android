package com.example.smartcalendar.ui.tambah

import com.example.smartcalendar.engine.Acara
import com.example.smartcalendar.engine.HasilSimulasi
import com.example.smartcalendar.engine.KategoriAcara
import com.example.smartcalendar.engine.Penjelasan
import com.example.smartcalendar.engine.SlotAlternatif
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId

internal enum class Tahap { TULIS, MEMBACA, PERIKSA, MENGHITUNG, KEPUTUSAN }

internal enum class TabInput(val label: String) { KALIMAT("Kalimat"), TEMPEL_WA("Tempel WA"), MANUAL("Atur sendiri") }

internal enum class Koreksi { TERLALU_KETAT, TERLALU_LONGGAR }

/** One extracted (or manual) event the user checks before simulation. */
internal data class FormDraf(
    val id: String,
    val judul: String = "",
    val kategori: KategoriAcara? = null,
    val hari: Set<DayOfWeek> = emptySet(),
    val ulang: Boolean = false,
    val jamMulai: LocalTime? = null,
    val jamSelesai: LocalTime? = null,
    val lokasi: String = "",
) {
    val lengkap: Boolean
        get() = judul.isNotBlank() && kategori != null && hari.isNotEmpty() &&
            jamMulai != null && jamSelesai != null && jamMulai != jamSelesai
}

internal data class TambahUiState(
    val tahap: Tahap = Tahap.TULIS,
    val tab: TabInput = TabInput.KALIMAT,
    val teks: String = "",
    val contoh: List<String> = emptyList(),
    val form: List<FormDraf> = emptyList(),
    val draf: List<Acara> = emptyList(),
    val hasil: HasilSimulasi? = null,
    val penjelasan: Penjelasan? = null,
    val koreksi: Koreksi? = null,
    /** True once saved, so a second tap does nothing. */
    val tersimpan: Boolean = false,
    val zona: ZoneId,
    val hariIni: LocalDate,
) {
    val semuaLengkap: Boolean get() = form.isNotEmpty() && form.all { it.lengkap }

    /** Each form on the next date of each chosen weekday, for the preview cards. */
    val sesiPratinjau: List<Pair<FormDraf, LocalDate>>
        get() = form.flatMap { draf ->
            val tanggal = draf.hari.sortedBy { it.value }.map { tanggalBerikut(hariIni, it) }
            (tanggal.ifEmpty { listOf(hariIni) }).map { draf to it }
        }
}

internal sealed interface TambahEvent {
    data class PilihTab(val tab: TabInput) : TambahEvent
    data class UbahTeks(val teks: String) : TambahEvent
    data class UbahLokasi(val idForm: String, val lokasi: String) : TambahEvent
    data object Ekstrak : TambahEvent
    data object IsiManual : TambahEvent
    data object KembaliKeTulis : TambahEvent

    /** System back, close button, or tap outside: one step back, or close. */
    data object Kembali : TambahEvent
    data object Batal : TambahEvent
    data object HitungDampak : TambahEvent
    data class PakaiSlot(val slot: SlotAlternatif) : TambahEvent
    data class BeriKoreksi(val koreksi: Koreksi) : TambahEvent
    data object Simpan : TambahEvent
}

internal sealed interface TambahEfek {
    /** Close the screen; [pesan] is shown on the screen underneath. */
    data class Tutup(val pesan: String?) : TambahEfek
}
