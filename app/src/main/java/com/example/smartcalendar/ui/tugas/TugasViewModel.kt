package com.example.smartcalendar.ui.tugas

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.smartcalendar.data.Jam
import com.example.smartcalendar.data.RepositoriKalaras
import com.example.smartcalendar.data.ai.HasilValidasi
import com.example.smartcalendar.data.ai.LayananAi
import com.example.smartcalendar.data.ai.keLangkah
import com.example.smartcalendar.data.ai.langkahCadangan
import com.example.smartcalendar.data.ai.validasiBreakdown
import com.example.smartcalendar.engine.EngineConfig
import com.example.smartcalendar.engine.HasilPenyusunan
import com.example.smartcalendar.engine.Langkah
import com.example.smartcalendar.engine.StatusAcara
import com.example.smartcalendar.engine.StatusTugas
import com.example.smartcalendar.engine.Tugas
import com.example.smartcalendar.engine.susunJadwal
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.Instant
import java.time.ZoneId

// Task list

data class BarisTugas(val tugas: Tugas, val jamTerjadwal: Double, val tanpaSlotDekat: Boolean)

data class TugasUi(val zona: ZoneId, val sekarang: Instant, val belum: List<BarisTugas>, val selesai: List<Tugas>)

class TugasViewModel(private val repo: RepositoriKalaras, private val jam: Jam) : ViewModel() {
    val ui: StateFlow<TugasUi> = repo.keadaan.map { k ->
        val sekarang = jam.sekarang()
        val blok = k.kalender.acaraAktif.filter { it.tugasId != null }
        val belum = k.kalender.tugas.filter { it.status == StatusTugas.BELUM }.sortedBy { it.deadline }.map { t ->
            val terjadwal = blok.filter { it.tugasId == t.id }.sumOf { it.durasi.toMinutes() } / 60.0
            val dekat = t.deadline.isBefore(sekarang.plus(EngineConfig.JENDELA_DEADLINE))
            BarisTugas(t, terjadwal, tanpaSlotDekat = terjadwal == 0.0 && dekat)
        }
        TugasUi(k.profil.zona, sekarang, belum, k.kalender.tugas.filter { it.status == StatusTugas.SELESAI })
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), TugasUi(jam.zona, jam.sekarang(), emptyList(), emptyList()))

    fun tambah(judul: String, tenggat: Instant) = repo.simpanTugas(listOf(Tugas(repo.idBaru("tugas"), judul.trim(), tenggat)))

    fun selesai(id: String) = repo.tandaiSelesai(id)
}

// Breakdown and scheduling (F10)

enum class SumberLangkah { AI, CADANGAN }

data class BarisLangkah(val langkah: Langkah, val estimasiMin: Double?, val estimasiMaks: Double?)

data class PecahUi(
    val tugas: Tugas? = null,
    val zona: ZoneId,
    val memuat: Boolean = true,
    val sumber: SumberLangkah = SumberLangkah.AI,
    val catatanAi: String? = null,
    val langkah: List<BarisLangkah> = emptyList(),
    val menyusun: Boolean = false,
    val hasil: HasilPenyusunan? = null,
    val selesai: String? = null,
) {
    val totalJam: Double get() = langkah.sumOf { it.langkah.durasiJam }
}

class PecahViewModel(
    private val tugasId: String,
    private val repo: RepositoriKalaras,
    private val ai: LayananAi,
    private val jam: Jam,
) : ViewModel() {
    private val _ui = MutableStateFlow(PecahUi(zona = jam.zona, tugas = repo.keadaan.value.kalender.tugas.firstOrNull { it.id == tugasId }))
    val ui: StateFlow<PecahUi> = _ui.asStateFlow()

    init {
        viewModelScope.launch { muatLangkah() }
    }

    private suspend fun muatLangkah() {
        val tugas = _ui.value.tugas ?: return
        _ui.update { it.copy(memuat = true, hasil = null) }
        val respons = ai.pecahKegiatan(tugas.judul)
        val sah = respons?.let(::validasiBreakdown) as? HasilValidasi.Sah
        _ui.update { u ->
            if (sah != null) {
                u.copy(
                    memuat = false,
                    sumber = SumberLangkah.AI,
                    catatanAi = respons.catatan,
                    langkah = sah.nilai.map { l -> BarisLangkah(l.keLangkah(repo.idBaru("langkah")), l.estimasiJamMin, l.estimasiJamMaks) },
                )
            } else {
                u.copy(
                    memuat = false,
                    sumber = SumberLangkah.CADANGAN,
                    catatanAi = null,
                    langkah = langkahCadangan().map { BarisLangkah(it.copy(id = repo.idBaru("langkah")), null, null) },
                )
            }
        }
    }

    fun ubahDurasi(id: String, selisih: Double) = _ui.update { u ->
        u.copy(
            hasil = null,
            langkah = u.langkah.map { b ->
                if (b.langkah.id != id) b
                else b.copy(langkah = b.langkah.copy(durasiJam = (b.langkah.durasiJam + selisih).coerceIn(MIN_JAM, MAKS_JAM)))
            },
        )
    }

    fun hapus(id: String) = _ui.update { u ->
        u.copy(hasil = null, langkah = u.langkah.filter { it.langkah.id != id }.mapIndexed { i, b -> b.copy(langkah = b.langkah.copy(urutan = i + 1)) })
    }

    fun susun() {
        val u = _ui.value
        val tugas = u.tugas ?: return
        if (u.langkah.isEmpty()) return
        _ui.update { it.copy(menyusun = true) }
        viewModelScope.launch {
            val k = repo.keadaan.value
            // The task's old blocks are about to be replaced, so they do not occupy time.
            val kalender = k.kalender.copy(acara = k.kalender.acara.filter { it.tugasId != tugas.id })
            val hasil = withContext(Dispatchers.Default) {
                susunJadwal(kalender, u.langkah.map { it.langkah }, tugas.deadline, k.profil, jam.sekarang(), tugas.id)
            }
            _ui.update { it.copy(menyusun = false, hasil = hasil) }
        }
    }

    fun ubahLangkah() = _ui.update { it.copy(hasil = null) }

    /** The user confirms the plan: the drafted blocks become active acara linked to the task. */
    fun masukkan() {
        val u = _ui.value
        val rencana = u.hasil as? HasilPenyusunan.Rencana ?: return
        val tugas = u.tugas ?: return
        if (u.selesai != null) return
        repo.gantiBlokTugas(tugas.id, rencana.blok.map { it.keAcaraDraf(repo.idBaru("blok"), tugas.id).copy(status = StatusAcara.AKTIF) })
        _ui.update { it.copy(selesai = "${rencana.blok.size} blok kerja masuk kalender.") }
    }

    private companion object {
        const val MIN_JAM = 0.5
        const val MAKS_JAM = 12.0
    }
}
