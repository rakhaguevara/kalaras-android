package com.example.smartcalendar.feature.tambah

import androidx.lifecycle.viewModelScope
import com.example.smartcalendar.core.mvvm.BaseViewModel
import com.example.smartcalendar.domain.Jam
import com.example.smartcalendar.domain.KalenderRepository
import com.example.smartcalendar.domain.ai.LayananAi
import com.example.smartcalendar.engine.Acara
import com.example.smartcalendar.engine.SlotAlternatif
import com.example.smartcalendar.engine.StatusAcara
import com.example.smartcalendar.engine.simulasi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

internal class TambahViewModel(
    private val repo: KalenderRepository,
    private val ai: LayananAi,
    private val jam: Jam,
) : BaseViewModel<TambahUiState, TambahEvent, TambahEfek>(
    TambahUiState(
        contoh = repo.keadaan.value.contohKalimat,
        zona = jam.zona,
        hariIni = jam.hariIni(),
    ),
) {
    override fun tangani(event: TambahEvent) = when (event) {
        is TambahEvent.PilihTab -> pilihTab(event.tab)
        is TambahEvent.UbahTeks -> ubah { it.copy(teks = event.teks) }
        is TambahEvent.UbahLokasi -> ubahLokasi(event.idForm, event.lokasi)
        TambahEvent.Ekstrak -> ekstrak()
        TambahEvent.IsiManual -> isiManual()
        TambahEvent.KembaliKeTulis -> kembaliKeTulis()
        TambahEvent.Kembali -> kembali()
        TambahEvent.Batal -> kirim(TambahEfek.Tutup(null))
        TambahEvent.HitungDampak -> hitungDampak()
        is TambahEvent.PakaiSlot -> pakaiSlot(event.slot)
        is TambahEvent.BeriKoreksi -> ubah { it.copy(koreksi = event.koreksi) }
        TambahEvent.Simpan -> simpan()
    }

    private fun pilihTab(tab: TabInput) {
        ubah { it.copy(tab = tab) }
        // Switching tabs goes back to the writing stage.
        if (state.value.tahap != Tahap.TULIS) kembaliKeTulis()
        if (tab == TabInput.MANUAL) isiManual()
    }

    private fun ubahLokasi(idForm: String, lokasi: String) = ubah { u ->
        u.copy(form = u.form.map { if (it.id == idForm) it.copy(lokasi = lokasi) else it })
    }

    private fun ekstrak() {
        val teks = state.value.teks.trim()
        if (teks.isEmpty()) return
        ubah { it.copy(tahap = Tahap.MEMBACA) }
        viewModelScope.launch {
            val hasil = ai.ekstrakAcara(teks).orEmpty()
            // Ids are drawn before the state update, which may run more than once.
            val form = if (hasil.isEmpty()) {
                listOf(FormDraf(id = repo.idBaru("draf"), judul = teks.take(60)))
            } else {
                hasil.map { keForm(it, repo.idBaru("draf"), jam.zona) }
            }
            ubah { it.copy(tahap = Tahap.PERIKSA, form = form) }
        }
    }

    private fun isiManual() {
        val form = listOf(FormDraf(id = repo.idBaru("draf")))
        ubah { it.copy(tahap = Tahap.PERIKSA, form = form) }
    }

    private fun kembaliKeTulis() = ubah { it.copy(tahap = Tahap.TULIS, form = emptyList(), hasil = null) }

    private fun kembali() {
        val u = state.value
        when (u.tahap) {
            Tahap.TULIS, Tahap.MEMBACA -> kirim(TambahEfek.Tutup(null))
            Tahap.PERIKSA -> kembaliKeTulis()
            // Opened straight from a draft: there is no form to return to.
            Tahap.MENGHITUNG, Tahap.KEPUTUSAN ->
                if (u.form.isEmpty()) kirim(TambahEfek.Tutup(null))
                else ubah { it.copy(tahap = Tahap.PERIKSA, hasil = null, koreksi = null) }
        }
    }

    private fun hitungDampak() {
        val u = state.value
        if (!u.semuaLengkap) return
        hitung(u.form.flatMap { keAcara(it, jam.hariIni(), jam.zona) })
    }

    private fun hitung(draf: List<Acara>) {
        ubah { it.copy(tahap = Tahap.MENGHITUNG, draf = draf) }
        viewModelScope.launch {
            val k = repo.keadaan.value
            val hasil = withContext(Dispatchers.Default) { simulasi(k.kalender, draf, k.profil, jam.sekarang()) }
            val penjelasan = ai.jelaskan(hasil, k.profil.zona)
            ubah { it.copy(tahap = Tahap.KEPUTUSAN, draf = draf, hasil = hasil, penjelasan = penjelasan) }
        }
    }

    /** Moves the problematic occurrence to [slot] and recomputes, so the user sees the new decision. */
    private fun pakaiSlot(slot: SlotAlternatif) {
        val baru = geserKeSlot(state.value.draf, slot, jam.zona)
        hitung(baru)
    }

    private fun simpan() {
        if (state.value.tersimpan) return
        repo.simpanAcara(state.value.draf.map { it.copy(status = StatusAcara.AKTIF) })
        ubah { it.copy(tersimpan = true) }
        kirim(TambahEfek.Tutup("Kegiatan masuk kalender."))
    }
}
