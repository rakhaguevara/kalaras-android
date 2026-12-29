package com.example.smartcalendar.ui.kalender

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.smartcalendar.mvvm.KumpulkanEfek
import com.example.smartcalendar.ui.komponen.KartuPermukaan
import com.example.smartcalendar.ui.komponen.KontrolSegmen
import com.example.smartcalendar.ui.komponen.TombolSekunder
import com.example.smartcalendar.ui.komponen.TombolUtama
import com.example.smartcalendar.ui.komponen.rentangMinggu
import java.time.LocalDate
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun KalenderRoute(
    onAnalisis: () -> Unit,
    onTambahKegiatan: () -> Unit = {},
    onTempelWhatsApp: () -> Unit = {},
    onImportDokumen: (Array<String>) -> Unit,
) {
    val vm: KalenderViewModel = koinViewModel()
    val state by vm.state.collectAsStateWithLifecycle()
    KumpulkanEfek(vm.efek) { efek ->
        when (efek) {
            KalenderEfek.BukaPemilihGambar -> onImportDokumen(arrayOf("image/*"))
        }
    }
    KalenderScreen(state, vm::onEvent, onAnalisis, onTambahKegiatan, onTempelWhatsApp)
}

@Composable
internal fun KalenderScreen(
    ui: KalenderUiState,
    onEvent: (KalenderEvent) -> Unit,
    onAnalisis: () -> Unit,
    onTambahKegiatan: () -> Unit,
    onTempelWhatsApp: () -> Unit,
) {
    LazyColumn(
        contentPadding = PaddingValues(top = 8.dp, bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            HeaderKalender(
                minggu = rentangMinggu(ui.awal),
                ringkasan = ui.ringkasMinggu(),
            )
        }

        item {
            RingkasanMinggu(ui, onAnalisis)
        }

        item {
            AksiCepat(onEvent, onTambahKegiatan, onTempelWhatsApp)
        }

        item {
            PilihanTampilan(ui.pilihan.tampilan, onEvent)
        }

        item {
            TabFilter(ui) { onEvent(KalenderEvent.UbahFilter(it)) }
        }

        if (ui.pilihan.tampilan != Tampilan.BULAN) {
            item {
                KartuMinggu(ui, onEvent)
            }
        }

        kontenTampilan(ui, onEvent)
    }

    LembarKalender(ui, onEvent)
}

@Composable
private fun AksiCepat(onEvent: (KalenderEvent) -> Unit, onTambahKegiatan: () -> Unit, onTempelWhatsApp: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        TombolUtama(
            teks = "＋ Tambah kegiatan",
            onClick = onTambahKegiatan,
        )

        TombolSekunder(
            teks = "▢ Tempel WhatsApp",
            onClick = onTempelWhatsApp,
        )

        TombolSekunder(
            teks = "⇧ Import",
            onClick = { onEvent(KalenderEvent.BukaImpor) },
        )
    }
}

@Composable
private fun KartuMinggu(ui: KalenderUiState, onEvent: (KalenderEvent) -> Unit) {
    KartuPermukaan(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            NavigasiMinggu(
                ui = ui,
                onGeser = { onEvent(KalenderEvent.GeserMinggu(it)) },
                onHariIni = { onEvent(KalenderEvent.KeHariIni) },
            )

            if (ui.pilihan.tampilan == Tampilan.HARI) {
                JalurHari(ui) { onEvent(KalenderEvent.PilihTanggal(it)) }
            }
        }
    }
}

/** Agenda of one chosen date, shared by the day and month views. */
@Composable
private fun AgendaTerpilih(ui: KalenderUiState, tanggal: LocalDate, onEvent: (KalenderEvent) -> Unit) {
    AgendaHari(
        tanggal = tanggal,
        rincian = ui.analisis.hari(tanggal),
        acara = ui.kejadianPada(tanggal),
        zona = ui.zona,
        sekarang = ui.sekarang,
        hariIni = tanggal == ui.hariIni,
        bentrokPer = ui.bentrokPer,
        filter = ui.pilihan.filter,
        kapasitasJam = ui.kapasitasJam,
        tidakAdaAcaraMingguIni = ui.kejadian.isEmpty(),
        onAcaraKlik = { onEvent(KalenderEvent.BukaDetail(it)) },
    )
}

private fun LazyListScope.kontenTampilan(ui: KalenderUiState, onEvent: (KalenderEvent) -> Unit) {
    when (ui.pilihan.tampilan) {
        Tampilan.HARI -> {
            val tanggal = ui.pilihan.dipilih

            item {
                AgendaTerpilih(ui, tanggal, onEvent)
            }
        }

        Tampilan.MINGGU -> {
            (0L..6L).forEach { offset ->
                val tanggal = ui.awal.plusDays(offset)
                val acaraHari = ui.kejadianPada(tanggal)

                item(key = "agenda-$tanggal") {
                    KartuAgendaMinggu(ui, tanggal, acaraHari, onEvent)
                }
            }
        }

        Tampilan.BULAN -> {
            val tanggal = ui.pilihan.dipilih

            item {
                KalenderBulan(
                    tanggal = tanggal,
                    hariIni = ui.hariIni,
                    hariBerAcara = ui.hariBerAcara,
                    onPilihTanggal = { onEvent(KalenderEvent.PilihTanggal(it)) },
                    onGeserBulan = { onEvent(KalenderEvent.GeserBulan(it)) },
                )
            }

            item {
                AgendaTerpilih(ui, tanggal, onEvent)
            }
        }
    }
}

@Composable
private fun PilihanTampilan(terpilih: Tampilan, onEvent: (KalenderEvent) -> Unit) {
    KontrolSegmen(
        pilihan = listOf(
            Tampilan.HARI to "Hari",
            Tampilan.MINGGU to "Minggu",
            Tampilan.BULAN to "Bulan",
        ),
        terpilih = terpilih,
        onPilih = { onEvent(KalenderEvent.UbahTampilan(it)) },
        modifier = Modifier
            .padding(horizontal = 16.dp)
            .fillMaxWidth(),
    )
}

@Composable
private fun LembarKalender(ui: KalenderUiState, onEvent: (KalenderEvent) -> Unit) {
    ui.impor?.let { ModalImporJadwal(it, onEvent) }
    ui.detail?.let { detail ->
        SheetDetail(
            detail = detail,
            bentrok = ui.bentrokPer[detail.kejadian.id].orEmpty(),
            zona = ui.zona,
            onEvent = onEvent,
        )
    }
}
