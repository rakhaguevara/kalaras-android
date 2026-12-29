package com.example.smartcalendar.feature.tugas

import androidx.lifecycle.viewModelScope
import com.example.smartcalendar.core.mvvm.BaseViewModel
import com.example.smartcalendar.domain.Jam
import com.example.smartcalendar.domain.KalenderRepository
import com.example.smartcalendar.domain.ai.LayananAi
import com.example.smartcalendar.engine.HasilPenyusunan
import com.example.smartcalendar.engine.StatusAcara
import com.example.smartcalendar.engine.langkahGenerik
import com.example.smartcalendar.engine.susunJadwal
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** Breakdown and scheduling (F10). */
internal class PecahViewModel(
    private val tugasId: String,
    private val repo: KalenderRepository,
    private val ai: LayananAi,
    private val jam: Jam,
) : BaseViewModel<PecahUiState, PecahEvent, PecahEfek>(
    PecahUiState(zona = jam.zona, tugas = repo.keadaan.value.kalender.tugas.firstOrNull { it.id == tugasId }),
) {
    init {
        viewModelScope.launch { muatLangkah() }
    }

    override fun tangani(event: PecahEvent) = when (event) {
        is PecahEvent.UbahDurasi -> ubahDurasi(event.id, event.selisihJam)
        is PecahEvent.Hapus -> hapus(event.id)
        PecahEvent.Susun -> susun()
        PecahEvent.UbahLangkah -> ubah { it.copy(hasil = null) }
        PecahEvent.Masukkan -> masukkan()
    }

    private suspend fun muatLangkah() {
        val tugas = state.value.tugas ?: return
        ubah { it.copy(memuat = true, hasil = null) }
        val pecahan = ai.pecahKegiatan(tugas.judul)
        // Ids are drawn before the state update, which may run more than once.
        val baris = pecahan?.langkah?.map { l -> BarisLangkah(l.keLangkah(repo.idBaru("langkah")), l.estimasiJamMin, l.estimasiJamMaks) }
            ?: langkahGenerik().map { BarisLangkah(it.copy(id = repo.idBaru("langkah")), null, null) }
        ubah {
            it.copy(
                memuat = false,
                sumber = if (pecahan != null) SumberLangkah.AI else SumberLangkah.CADANGAN,
                catatanAi = pecahan?.catatan,
                langkah = baris,
            )
        }
    }

    private fun ubahDurasi(id: String, selisih: Double) = ubah { u ->
        u.copy(
            hasil = null,
            langkah = u.langkah.map { b ->
                if (b.langkah.id != id) b
                else b.copy(langkah = b.langkah.copy(durasiJam = (b.langkah.durasiJam + selisih).coerceIn(MIN_JAM, MAKS_JAM)))
            },
        )
    }

    private fun hapus(id: String) = ubah { u ->
        u.copy(hasil = null, langkah = u.langkah.filter { it.langkah.id != id }.mapIndexed { i, b -> b.copy(langkah = b.langkah.copy(urutan = i + 1)) })
    }

    private fun susun() {
        val u = state.value
        val tugas = u.tugas ?: return
        if (u.langkah.isEmpty()) return
        ubah { it.copy(menyusun = true) }
        viewModelScope.launch {
            val k = repo.keadaan.value
            // The task's old blocks are about to be replaced, so they do not occupy time.
            val kalender = k.kalender.copy(acara = k.kalender.acara.filter { it.tugasId != tugas.id })
            val hasil = withContext(Dispatchers.Default) {
                susunJadwal(kalender, u.langkah.map { it.langkah }, tugas.deadline, k.profil, jam.sekarang(), tugas.id)
            }
            ubah { it.copy(menyusun = false, hasil = hasil) }
        }
    }

    /** The user confirms the plan: the drafted blocks become active acara linked to the task. */
    private fun masukkan() {
        val u = state.value
        val rencana = u.hasil as? HasilPenyusunan.Rencana ?: return
        val tugas = u.tugas ?: return
        if (u.tersimpan) return
        repo.gantiBlokTugas(tugas.id, rencana.blok.map { it.keAcaraDraf(repo.idBaru("blok"), tugas.id).copy(status = StatusAcara.AKTIF) })
        ubah { it.copy(tersimpan = true) }
        kirim(PecahEfek.Selesai("${rencana.blok.size} blok kerja masuk kalender."))
    }

    private companion object {
        const val MIN_JAM = 0.5
        const val MAKS_JAM = 12.0
    }
}
