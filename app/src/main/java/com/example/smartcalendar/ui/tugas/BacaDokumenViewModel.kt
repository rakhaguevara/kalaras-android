package com.example.smartcalendar.ui.tugas

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.smartcalendar.data.Jam
import com.example.smartcalendar.data.RepositoriKalaras
import com.example.smartcalendar.data.ai.HasilBacaDokumen
import com.example.smartcalendar.data.ai.LayananAi
import com.example.smartcalendar.data.ai.TanggalPenting
import com.example.smartcalendar.data.ai.validasiReadDocument
import com.example.smartcalendar.engine.Tugas
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId

enum class TahapBaca { AWAL, MEMBACA, TINJAU, GAGAL }

data class BacaUi(
    val tahap: TahapBaca = TahapBaca.AWAL,
    val modeDemo: Boolean = true,
    val zona: ZoneId,
    val hariIni: LocalDate,
    val hasil: HasilBacaDokumen? = null,
    /** Indexes into hasil.tanggal the user picked. Nothing is saved before this. */
    val dipilih: Set<Int> = emptySet(),
    /** Dates the user filled in for items the document did not state clearly. */
    val tanggalIsian: Map<Int, LocalDate> = emptyMap(),
    val selesai: String? = null,
) {
    fun tanggalAkhir(i: Int): LocalDate? = tanggalIsian[i] ?: hasil?.tanggal?.getOrNull(i)?.let { it.selesai ?: it.mulai }
    fun bisaDipilih(i: Int): Boolean = tanggalAkhir(i) != null
}

/** F16: poster or guidebook to important dates. The user reviews and picks; picked dates become deadlines. */
class BacaDokumenViewModel(
    private val repo: RepositoriKalaras,
    private val ai: LayananAi,
    private val jam: Jam,
) : ViewModel() {
    private val _ui = MutableStateFlow(BacaUi(modeDemo = ai.modeDemo, zona = jam.zona, hariIni = jam.hariIni()))
    val ui: StateFlow<BacaUi> = _ui.asStateFlow()

    fun bacaContoh() {
        _ui.update { it.copy(tahap = TahapBaca.MEMBACA) }
        viewModelScope.launch {
            val hasil = ai.bacaPosterContoh()?.let(::validasiReadDocument)
            _ui.update {
                if (hasil == null || hasil.tanggal.isEmpty()) it.copy(tahap = TahapBaca.GAGAL)
                else it.copy(tahap = TahapBaca.TINJAU, hasil = hasil, dipilih = emptySet(), tanggalIsian = emptyMap())
            }
        }
    }

    fun pilih(i: Int) = _ui.update { u ->
        if (!u.bisaDipilih(i)) u else u.copy(dipilih = if (i in u.dipilih) u.dipilih - i else u.dipilih + i)
    }

    fun isiTanggal(i: Int, tgl: LocalDate) = _ui.update { it.copy(tanggalIsian = it.tanggalIsian + (i to tgl), dipilih = it.dipilih + i) }

    fun masukkan() {
        val u = _ui.value
        val hasil = u.hasil ?: return
        if (u.selesai != null) return
        val tugas = u.dipilih.sorted().mapNotNull { i ->
            val t = hasil.tanggal[i]
            val tgl = u.tanggalAkhir(i) ?: return@mapNotNull null
            Tugas(
                id = repo.idBaru("tenggat"),
                judul = judulTenggat(t, hasil.namaAcara),
                deadline = tgl.atTime(t.jam ?: AKHIR_HARI).atZone(jam.zona).toInstant(),
            )
        }
        if (tugas.isEmpty()) return
        repo.simpanTugas(tugas)
        _ui.update { it.copy(selesai = "${tugas.size} tanggal masuk sebagai tenggat.") }
    }

    private fun judulTenggat(t: TanggalPenting, acara: String?) = if (acara == null) t.judul else "${t.judul} · $acara"

    private companion object {
        val AKHIR_HARI: LocalTime = LocalTime.of(23, 59)
    }
}
