package com.example.smartcalendar.ui.beban

import androidx.lifecycle.viewModelScope
import com.example.smartcalendar.data.Jam
import com.example.smartcalendar.data.KalenderRepository
import com.example.smartcalendar.data.Keadaan
import com.example.smartcalendar.engine.analisisMinggu
import com.example.smartcalendar.engine.hitungPoin
import com.example.smartcalendar.engine.nasihat
import com.example.smartcalendar.engine.perluSaranDukungan
import com.example.smartcalendar.mvvm.BaseViewModel
import java.time.LocalDate
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach

internal class BebanViewModel(private val repo: KalenderRepository, private val jam: Jam) :
    BaseViewModel<BebanUiState, BebanEvent, Nothing>(hitung(repo.keadaan.value, jam.hariIni(), jam.hariIni())) {

    init {
        repo.keadaan.onEach { muat(it, state.value.minggu) }.launchIn(viewModelScope)
    }

    override fun tangani(event: BebanEvent) = when (event) {
        is BebanEvent.PilihTab -> ubah { it.copy(tab = event.tab) }
        is BebanEvent.PilihHari -> ubah { it.copy(tanggalDipilih = event.tanggal) }
        is BebanEvent.GeserMinggu -> muat(repo.keadaan.value, state.value.minggu.plusWeeks(event.arah.toLong()))
        is BebanEvent.BukaRincian -> ubah { it.copy(tanggalRincian = event.tanggal) }
        BebanEvent.TutupRincian -> ubah { it.copy(tanggalRincian = null) }
        is BebanEvent.Checkin -> repo.checkin(jam.hariIni(), event.tingkat)
    }

    /** Recomputes the data for [minggu] and keeps the user's tab and selection. */
    private fun muat(keadaan: Keadaan, minggu: LocalDate) {
        val baru = hitung(keadaan, jam.hariIni(), minggu)
        ubah {
            baru.copy(
                tab = it.tab,
                tanggalRincian = it.tanggalRincian,
                // A new week starts on today when it contains today, otherwise on its Monday.
                tanggalDipilih = if (baru.minggu == it.minggu) it.tanggalDipilih else baru.tanggalDipilih,
            )
        }
    }

    private companion object {
        fun hitung(keadaan: Keadaan, hariIni: LocalDate, minggu: LocalDate): BebanUiState {
            val analisis = analisisMinggu(keadaan.kalender, minggu, keadaan.profil)
            // Today's points need today's score even when another week is on screen.
            val skorHariIni = (
                analisis.hari(
                    hariIni,
                ) ?: analisisMinggu(keadaan.kalender, hariIni, keadaan.profil).hari(hariIni)
                )?.skor
            val poin = skorHariIni?.let { hitungPoin(it, keadaan.checkin[hariIni]) }
            val riwayat = (0L until 7L).map { keadaan.checkin[hariIni.minusDays(it)] }
            val dukungan = perluSaranDukungan(riwayat)
            return BebanUiState(
                hariIni = hariIni,
                minggu = analisis.awal,
                analisis = analisis,
                profil = keadaan.profil,
                checkin = keadaan.checkin,
                poinHariIni = poin,
                nasihat = poin?.let { nasihat(it.kategori, dukungan) },
                tanggalDipilih = if (analisis.hari(hariIni) != null) hariIni else analisis.awal,
            )
        }
    }
}
