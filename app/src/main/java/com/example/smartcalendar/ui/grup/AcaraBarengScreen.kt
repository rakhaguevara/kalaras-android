package com.example.smartcalendar.ui.grup

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.smartcalendar.data.Grup
import com.example.smartcalendar.engine.angkaJam
import com.example.smartcalendar.mvvm.KumpulkanEfek
import com.example.smartcalendar.ui.TampilkanPesan
import com.example.smartcalendar.ui.komponen.BarisSaklar
import com.example.smartcalendar.ui.komponen.ChipPilih
import com.example.smartcalendar.ui.komponen.Ikon
import com.example.smartcalendar.ui.komponen.LingkaranOrang
import com.example.smartcalendar.ui.komponen.TombolNotifikasi
import com.example.smartcalendar.ui.komponen.TombolUtama
import com.example.smartcalendar.ui.komponen.rentangJam
import com.example.smartcalendar.ui.theme.Warna
import org.koin.compose.viewmodel.koinViewModel

@Composable
internal fun AcaraBarengRoute(onSelesai: () -> Unit, tampilkanPesan: TampilkanPesan) {
    val vm: GrupViewModel = koinViewModel()
    val state by vm.state.collectAsStateWithLifecycle()
    KumpulkanEfek(vm.efek) { efek ->
        when (efek) {
            is GrupEfek.Pesan -> {
                if (efek.terkirim) onSelesai()
                tampilkanPesan(efek.teks, if (efek.bisaUrung) ({ vm.onEvent(GrupEvent.Urungkan) }) else null)
            }
        }
    }
    LaunchedEffect(Unit) { vm.onEvent(GrupEvent.MulaiAcaraBareng) }
    AcaraBarengScreen(state, vm::onEvent, onSelesai)
}

/** A new event with friends: whose calendars to match, then a time everyone has free. */
@Composable
internal fun AcaraBarengScreen(ui: GrupUiState, onEvent: (GrupEvent) -> Unit, onKembali: () -> Unit) {
    val grup = ui.grup
    Column(Modifier.fillMaxSize().imePadding()) {
        Column(Modifier.fillMaxWidth().background(Warna.langit).statusBarsPadding()) {
            Row(Modifier.padding(horizontal = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onKembali) { Icon(Ikon.Kiri, contentDescription = "Kembali", tint = Warna.ink) }
                Text(
                    "Acara bareng",
                    style = MaterialTheme.typography.titleLarge,
                    color = Warna.ink,
                    modifier = Modifier.weight(1f),
                )
                TombolNotifikasi()
            }
            if (grup != null) PitaHari(ui) { onEvent(GrupEvent.PilihHari(it)) }
        }
        if (grup == null) {
            Text(
                "Kamu belum punya grup untuk diajak.",
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.padding(16.dp),
            )
            return@Column
        }
        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .padding(bottom = 16.dp),
        ) {
            JudulBagian("Ajak siapa?")
            PilihanGrup(ui.daftar, grup, onEvent)
            KalenderTeman(ui)
            if (!grup.berbagi) {
                BarisSaklar("Bagikan jam sibukku", "Supaya kalendermu dan mereka bisa dicocokkan.", false) {
                    onEvent(GrupEvent.AturBerbagi(it))
                }
            }
            JudulBagian("Semua kosong")
            WaktuKosong(ui, onEvent)
            ui.formCocok?.let { IsianAjakan(it, ui.zona, onEvent) }
        }
        TombolUtama(
            "Kirim ajakan",
            { onEvent(GrupEvent.KirimAjakan) },
            Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            aktif = ui.formCocok != null,
        )
    }
}

@Composable
private fun JudulBagian(teks: String) {
    Text(
        teks,
        style = MaterialTheme.typography.headlineMedium,
        modifier = Modifier.padding(top = 20.dp, bottom = 10.dp),
    )
}

@Composable
private fun PilihanGrup(daftar: List<Grup>, terpilih: Grup, onEvent: (GrupEvent) -> Unit) {
    Row(
        Modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        daftar.forEach { ChipPilih(it.nama, it.id == terpilih.id, { onEvent(GrupEvent.PilihGrup(it.id)) }) }
    }
}

/** Whose calendars are matched, with the busy hours of the chosen day and nothing more. */
@Composable
private fun KalenderTeman(ui: GrupUiState) {
    Column(Modifier.padding(top = 12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        ui.orang.filterNot { it.aku }.forEach { orang ->
            val jam = orang.jamSibuk(ui.dipilih)
            Row(
                Modifier.fillMaxWidth().semantics(mergeDescendants = true) { },
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                LingkaranOrang(orang.inisial)
                Text(orang.nama, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                Text(
                    if (jam == null) "Kalender tidak terlihat" else "Sibuk ${angkaJam(jam)} jam",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Warna.onSurfaceMuted,
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun WaktuKosong(ui: GrupUiState, onEvent: (GrupEvent) -> Unit) {
    if (ui.kosongHariIni.isEmpty()) {
        Text("Tidak ada waktu yang cocok di hari ini. Coba hari lain.", style = MaterialTheme.typography.bodyLarge)
        return
    }
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        ui.kosongHariIni.forEach { waktu ->
            ChipPilih(
                rentangJam(waktu.mulai, waktu.selesai, ui.zona),
                waktu == ui.formCocok?.kosong,
                { onEvent(GrupEvent.BukaForm(waktu)) },
            )
        }
    }
}
