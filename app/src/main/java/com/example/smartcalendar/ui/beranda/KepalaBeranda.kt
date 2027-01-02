package com.example.smartcalendar.ui.beranda

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.smartcalendar.engine.KategoriBeban
import com.example.smartcalendar.engine.angkaJam
import com.example.smartcalendar.engine.namaHari
import com.example.smartcalendar.ui.komponen.BatasLanskap
import com.example.smartcalendar.ui.komponen.Ikon
import com.example.smartcalendar.ui.komponen.Lanskap
import com.example.smartcalendar.ui.komponen.LatarLanskap
import com.example.smartcalendar.ui.komponen.Pemandangan
import com.example.smartcalendar.ui.komponen.PenghuniLanskap
import com.example.smartcalendar.ui.komponen.TombolNotifikasi
import com.example.smartcalendar.ui.komponen.bulan
import com.example.smartcalendar.ui.komponen.hariSingkat
import com.example.smartcalendar.ui.komponen.label
import com.example.smartcalendar.ui.komponen.panjang
import com.example.smartcalendar.ui.komponen.terasHari
import com.example.smartcalendar.ui.theme.Bentuk
import com.example.smartcalendar.ui.theme.Warna
import java.time.LocalDate

/** Hours the full height stands for, unless the limit or a day needs more. */
private const val JAM_PENUH = 10.0

/** The sky with the day in words, and below it the week as land or the whole month. */
@Composable
internal fun KepalaBeranda(ui: BerandaUiState, onEvent: (BerandaEvent) -> Unit) {
    if (ui.bulanTerbuka) {
        LatarLanskap(Pemandangan.JAWA, Modifier.fillMaxWidth()) {
            Column {
                KalimatHari(ui) { onEvent(BerandaEvent.GantiTampilan) }
                KisiBulan(ui) { onEvent(BerandaEvent.PilihHari(it)) }
            }
        }
        return
    }
    Lanskap(
        Pemandangan.JAWA,
        teras = ui.petak.map { petak ->
            terasHari(
                petak.tanggal,
                petak.jam,
                if (petak.jam > ui.kapasitasJam) KategoriBeban.OVERLOAD else KategoriBeban.RINGAN,
                ui.keteranganPetak(petak),
            )
        },
        dipilih = ui.petak.indexOfFirst { it.tanggal == ui.dipilih },
        batas = BatasLanskap(ui.kapasitasJam, "Batas ${angkaJam(ui.kapasitasJam)} jam"),
        maksimum = maxOf(JAM_PENUH, ui.kapasitasJam + 1, ui.petak.maxOf { it.jam }),
        tinggi = 190.dp,
        penghuni = if (ui.petTampil) {
            PenghuniLanskap(ui.pet.suasana, "Laras ${ui.pet.suasana.label}. ${ui.alasanPet()}") {
                onEvent(BerandaEvent.BukaAlasanPet)
            }
        } else {
            null
        },
        onPilih = { onEvent(BerandaEvent.PilihHari(ui.petak[it].tanggal)) },
    ) {
        KalimatHari(ui) { onEvent(BerandaEvent.GantiTampilan) }
    }
}

private fun BerandaUiState.keteranganPetak(petak: PetakHari): String =
    (if (petak.tanggal == hariIni) "hari ini, " else "") +
        "${angkaJam(petak.jam)} dari ${angkaJam(kapasitasJam)} jam"

@Composable
private fun KalimatHari(ui: BerandaUiState, onGanti: () -> Unit) {
    Column(Modifier.statusBarsPadding().padding(start = 16.dp).padding(top = 12.dp, bottom = 8.dp)) {
        Row(Modifier.padding(end = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(
                if (ui.dipilih == ui.hariIni) "Hari ini" else namaHari(ui.dipilih),
                style = MaterialTheme.typography.displayMedium,
                color = Warna.ink,
                modifier = Modifier.weight(1f),
            )
            TombolNotifikasi()
        }
        Row(Modifier.padding(end = 16.dp)) {
            Text(
                kalimatHari(ui),
                style = MaterialTheme.typography.titleMedium,
                color = Warna.ink,
                modifier = Modifier.weight(1f).padding(top = 4.dp),
            )
            TombolBulan(ui, onGanti)
        }
    }
}

@Composable
private fun TombolBulan(ui: BerandaUiState, onGanti: () -> Unit) {
    val putaran by animateFloatAsState(if (ui.bulanTerbuka) 180f else 0f, label = "panah bulan")
    Row(
        Modifier
            .clip(Bentuk.md)
            .clickable(role = Role.Button, onClick = onGanti)
            .semantics { stateDescription = if (ui.bulanTerbuka) "Tampilan bulan" else "Tampilan minggu" }
            .heightIn(min = 48.dp)
            .padding(start = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(ui.dipilih.bulan(), style = MaterialTheme.typography.titleMedium, color = Warna.ink)
        Icon(Ikon.Bawah, contentDescription = null, Modifier.size(22.dp).rotate(putaran), tint = Warna.ink)
    }
}

/** The month in the place of the landscape; every day keeps its hours in numbers. */
@Composable
private fun KisiBulan(ui: BerandaUiState, onPilih: (LocalDate) -> Unit) {
    Column(
        Modifier.padding(horizontal = 16.dp).padding(top = 4.dp, bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        Row {
            ui.petak.take(7).forEach {
                Text(
                    it.tanggal.hariSingkat(),
                    style = MaterialTheme.typography.labelSmall,
                    color = Warna.ink,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f).clearAndSetSemantics { },
                )
            }
        }
        ui.petak.chunked(7).forEach { pekan ->
            Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                pekan.forEach { petak ->
                    if (petak.tanggal.month != ui.dipilih.month) {
                        Spacer(Modifier.weight(1f))
                    } else {
                        SelHari(petak, ui, Modifier.weight(1f)) { onPilih(petak.tanggal) }
                    }
                }
            }
        }
    }
}

@Composable
private fun SelHari(petak: PetakHari, ui: BerandaUiState, modifier: Modifier, onPilih: () -> Unit) {
    val dipilih = petak.tanggal == ui.dipilih
    val (latar, teks) = when {
        dipilih -> Warna.primary to Warna.onPrimary
        petak.jam > ui.kapasitasJam -> Warna.lewat to Warna.onNowLine
        else -> Warna.surface to Warna.onSurface
    }
    Column(
        modifier
            .clip(Bentuk.sm)
            .background(latar)
            .clickable(role = Role.Button, onClick = onPilih)
            .clearAndSetSemantics {
                selected = dipilih
                contentDescription = "${petak.tanggal.panjang()}, ${ui.keteranganPetak(petak)}"
                onClick {
                    onPilih()
                    true
                }
            }
            .heightIn(min = 48.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            "${petak.tanggal.dayOfMonth}",
            style = MaterialTheme.typography.titleLarge,
            color = teks,
            textDecoration = if (petak.tanggal == ui.hariIni) TextDecoration.Underline else null,
        )
        if (petak.jam > 0) {
            Text("${angkaJam(petak.jam)} j", style = MaterialTheme.typography.labelSmall, color = teks, maxLines = 1)
        }
    }
}
