package com.example.smartcalendar.ui.beban

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.smartcalendar.data.Jam
import com.example.smartcalendar.data.RepositoriKalaras
import com.example.smartcalendar.engine.AnalisisMinggu
import com.example.smartcalendar.engine.Poin
import com.example.smartcalendar.engine.ProfilKapasitas
import com.example.smartcalendar.engine.TingkatCheckin
import com.example.smartcalendar.engine.analisisMinggu
import com.example.smartcalendar.engine.hitungPoin
import com.example.smartcalendar.engine.nasihat
import com.example.smartcalendar.engine.perluSaranDukungan
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import java.time.LocalDate

enum class Lapisan { SKOR, POIN }

data class BebanUi(
    val hariIni: LocalDate,
    val minggu: LocalDate,
    val analisis: AnalisisMinggu,
    val profil: ProfilKapasitas,
    val checkin: Map<LocalDate, TingkatCheckin>,
    val lapisan: Lapisan,
    val poinHariIni: Poin?,
    val nasihat: String?,
    val perluDukungan: Boolean,
) {
    val checkinHariIni: TingkatCheckin? get() = checkin[hariIni]

    fun poin(tgl: LocalDate): Int? = analisis.hari(tgl)?.let { hitungPoin(it.skor, checkin[tgl]).nilai }
}

class BebanViewModel(private val repo: RepositoriKalaras, private val jam: Jam) : ViewModel() {
    private val minggu = MutableStateFlow(jam.hariIni())
    private val lapisan = MutableStateFlow(Lapisan.SKOR)

    val ui: StateFlow<BebanUi> = combine(repo.keadaan, minggu, lapisan) { k, m, l -> hitung(k.kalender, k.profil, k.checkin, m, l) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), repo.keadaan.value.let { hitung(it.kalender, it.profil, it.checkin, minggu.value, lapisan.value) })

    private fun hitung(
        kalender: com.example.smartcalendar.engine.Kalender,
        profil: ProfilKapasitas,
        checkin: Map<LocalDate, TingkatCheckin>,
        m: LocalDate,
        l: Lapisan,
    ): BebanUi {
        val hariIni = jam.hariIni()
        val analisis = analisisMinggu(kalender, m, profil)
        // Today's points need today's score even when another week is on screen.
        val skorHariIni = (analisis.hari(hariIni) ?: analisisMinggu(kalender, hariIni, profil).hari(hariIni))?.skor
        val poin = skorHariIni?.let { hitungPoin(it, checkin[hariIni]) }
        val riwayat = (0L until 7L).map { checkin[hariIni.minusDays(it)] }
        val dukungan = perluSaranDukungan(riwayat)
        return BebanUi(
            hariIni = hariIni,
            minggu = analisis.awal,
            analisis = analisis,
            profil = profil,
            checkin = checkin,
            lapisan = l,
            poinHariIni = poin,
            nasihat = poin?.let { nasihat(it.kategori, dukungan) },
            perluDukungan = dukungan,
        )
    }

    fun geserMinggu(arah: Int) = minggu.update { it.plusWeeks(arah.toLong()) }

    fun ubahLapisan(l: Lapisan) = lapisan.update { l }

    fun checkin(t: TingkatCheckin) = repo.checkin(jam.hariIni(), t)
}
