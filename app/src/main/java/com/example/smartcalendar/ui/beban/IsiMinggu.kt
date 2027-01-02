package com.example.smartcalendar.ui.beban

import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.smartcalendar.engine.EngineConfig
import com.example.smartcalendar.engine.kategori
import com.example.smartcalendar.ui.komponen.BatasLanskap
import com.example.smartcalendar.ui.komponen.ChipBeban
import com.example.smartcalendar.ui.komponen.Ikon
import com.example.smartcalendar.ui.komponen.Lanskap
import com.example.smartcalendar.ui.komponen.Pemandangan
import com.example.smartcalendar.ui.komponen.PenghuniLanskap
import com.example.smartcalendar.ui.komponen.label
import com.example.smartcalendar.ui.komponen.rentangMingguTanpaTahun
import com.example.smartcalendar.ui.komponen.terasHari
import com.example.smartcalendar.ui.theme.Warna

internal const val SKOR_PENUH = 100.0
internal val BATAS_OVERLOAD =
    BatasLanskap(EngineConfig.AMBANG_OVERLOAD.toDouble(), "Overload ${EngineConfig.AMBANG_OVERLOAD}")

/** The week as land, then everything about the chosen day. */
@Composable
internal fun IsiMinggu(
    ui: BebanUiState,
    onEvent: (BebanEvent) -> Unit,
    onKapasitas: () -> Unit,
    kepala: @Composable () -> Unit,
) {
    LanskapMinggu(ui, onEvent, kepala)
    Column(Modifier.padding(horizontal = 16.dp)) {
        ui.hariDipilih?.let { hari ->
            RincianHari(hari, ui, onKapasitas)
            if (ui.perluDiringankan) KartuRingankan(ui, onTerima = { onEvent(BebanEvent.TerimaSaran) })
            TombolCaraHitung { onEvent(BebanEvent.BukaRincian(hari.tanggal)) }
        }
        BagianCheckin(ui, onCheckin = { onEvent(BebanEvent.Checkin(it)) })
    }
}

@Composable
private fun LanskapMinggu(ui: BebanUiState, onEvent: (BebanEvent) -> Unit, kepala: @Composable () -> Unit) {
    val harian = ui.analisis.harian
    Lanskap(
        Pemandangan.BROMO,
        teras = harian.map { hari ->
            terasHari(hari.tanggal, hari.skor.toDouble(), hari.kategori, "skor ${hari.skor}, ${hari.kategori.label}")
        },
        dipilih = harian.indexOfFirst { it.tanggal == ui.tanggalDipilih },
        batas = BATAS_OVERLOAD,
        maksimum = SKOR_PENUH,
        tinggi = 214.dp,
        penghuni = ui.pet?.let { pet ->
            PenghuniLanskap(pet.suasana, "Laras ${pet.suasana.label}. Cara hitung skor") {
                onEvent(BebanEvent.BukaRincian(ui.tanggalDipilih))
            }
        },
        onPilih = { onEvent(BebanEvent.PilihHari(harian[it].tanggal)) },
    ) {
        kepala()
        PindahMinggu(
            rentangMingguTanpaTahun(ui.minggu),
            onSebelumnya = { onEvent(BebanEvent.GeserMinggu(-1)) },
            onBerikutnya = { onEvent(BebanEvent.GeserMinggu(1)) },
        )
        SkorMinggu(ui)
    }
}

/** A week in words between two arrows; an arrow without an action is dimmed. */
@Composable
internal fun PindahMinggu(teks: String, onSebelumnya: () -> Unit, onBerikutnya: (() -> Unit)?) {
    Row(Modifier.padding(horizontal = 4.dp), verticalAlignment = Alignment.CenterVertically) {
        IconButton(onSebelumnya) { Icon(Ikon.Kiri, "Minggu sebelumnya", tint = Warna.ink) }
        Text(teks, style = MaterialTheme.typography.titleMedium, color = Warna.ink)
        IconButton({ onBerikutnya?.invoke() }, enabled = onBerikutnya != null) {
            Icon(Ikon.Kanan, "Minggu berikutnya")
        }
    }
}

@Composable
private fun SkorMinggu(ui: BebanUiState) {
    val skor by animateIntAsState(ui.analisis.skor, tween(420), label = "skor minggu")
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text("$skor", style = MaterialTheme.typography.displayLarge, color = Warna.ink)
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            ChipBeban(ui.analisis.skor, kategori(ui.analisis.skor), tampilkanSkor = false)
            Text(kalimatMinggu(ui), style = MaterialTheme.typography.titleMedium, color = Warna.ink)
        }
    }
}

private fun kalimatMinggu(ui: BebanUiState): String {
    val dijaga = ui.hariPerhatian.size
    return when {
        dijaga == 0 -> "Semua hari masih lapang."
        ui.analisis.rawan -> "$dijaga dari 7 hari perlu dijaga, dan letaknya berdekatan."
        else -> "$dijaga dari 7 hari perlu dijaga."
    }
}
