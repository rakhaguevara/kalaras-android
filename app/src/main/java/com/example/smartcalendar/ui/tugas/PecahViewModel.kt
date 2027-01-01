package com.example.smartcalendar.ui.tugas

import androidx.lifecycle.viewModelScope
import com.example.smartcalendar.data.Jam
import com.example.smartcalendar.data.KalenderRepository
import com.example.smartcalendar.data.ai.LayananAi
import com.example.smartcalendar.engine.HasilPenyusunan
import com.example.smartcalendar.engine.LangkahTugas
import com.example.smartcalendar.engine.StatusAcara
import com.example.smartcalendar.engine.StatusTugas
import com.example.smartcalendar.engine.langkahGenerik
import com.example.smartcalendar.engine.susunJadwal
import com.example.smartcalendar.mvvm.BaseViewModel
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
        val baris =
            pecahan?.langkah?.map { langkah ->
                BarisLangkah(langkah.keLangkah(repo.idBaru("langkah")), langkah.estimasiJamMin, langkah.estimasiJamMaks)
            }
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

    private fun ubahDurasi(id: String, selisih: Double) = ubah { ui ->
        ui.copy(
            hasil = null,
            langkah = ui.langkah.map { baris ->
                if (baris.langkah.id != id) {
                    baris
                } else {
                    baris.copy(
                        langkah = baris.langkah.copy(
                            durasiJam = (baris.langkah.durasiJam + selisih).coerceIn(MIN_JAM, MAKS_JAM),
                        ),
                    )
                }
            },
        )
    }

    private fun hapus(id: String) = ubah { ui ->
        ui.copy(
            hasil = null,
            langkah = ui.langkah.filter { it.langkah.id != id }.mapIndexed { i, baris ->
                baris.copy(
                    langkah = baris.langkah.copy(
                        urutan =
                            i + 1,
                    ),
                )
            },
        )
    }

    private fun susun() {
        val ui = state.value
        val tugas = ui.tugas ?: return
        if (ui.langkah.isEmpty()) return
        ubah { it.copy(menyusun = true) }
        viewModelScope.launch {
            val keadaan = repo.keadaan.value
            // The task's old blocks are about to be replaced, so they do not occupy time.
            val kalender = keadaan.kalender.copy(acara = keadaan.kalender.acara.filter { it.tugasId != tugas.id })
            val hasil = withContext(Dispatchers.Default) {
                susunJadwal(
                    kalender,
                    ui.langkah.map {
                        it.langkah
                    },
                    tugas.deadline,
                    keadaan.profil,
                    jam.sekarang(),
                    tugas.id,
                )
            }
            ubah { it.copy(menyusun = false, hasil = hasil) }
        }
    }

    /** The user confirms the plan: the drafted blocks become active acara linked to the task. */
    private fun masukkan() {
        val ui = state.value
        val rencana = ui.hasil as? HasilPenyusunan.Rencana ?: return
        val tugas = ui.tugas ?: return
        if (ui.tersimpan) return
        repo.gantiBlokTugas(
            tugas.id,
            rencana.blok.map {
                it.keAcaraDraf(repo.idBaru("blok"), tugas.id).copy(status = StatusAcara.AKTIF)
            },
        )
        // Finished steps stay; the accepted ones become the task's checklist.
        val langkah = tugas.langkah.filter { it.selesai } +
            ui.langkah.map { LangkahTugas(it.langkah.id, it.langkah.judul) }
        repo.simpanTugas(listOf(tugas.copy(langkah = langkah, status = StatusTugas.BELUM)))
        ubah { it.copy(tersimpan = true) }
        kirim(PecahEfek.Selesai("${rencana.blok.size} blok kerja masuk kalender."))
    }

    private companion object {
        const val MIN_JAM = 0.5
        const val MAKS_JAM = 12.0
    }
}
