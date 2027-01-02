package com.example.smartcalendar.ui.grup

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.smartcalendar.mvvm.KumpulkanEfek
import com.example.smartcalendar.ui.RuangBilah
import com.example.smartcalendar.ui.TampilkanPesan
import com.example.smartcalendar.ui.komponen.BarisSaklar
import com.example.smartcalendar.ui.komponen.TabTeks
import com.example.smartcalendar.ui.komponen.TombolNotifikasi
import com.example.smartcalendar.ui.komponen.hariSingkat
import com.example.smartcalendar.ui.komponen.panjang
import com.example.smartcalendar.ui.theme.Bentuk
import com.example.smartcalendar.ui.theme.Warna
import java.time.LocalDate
import org.koin.compose.viewmodel.koinViewModel

/** [permintaan] is the group another screen asked to open. */
@Composable
internal fun GrupRoute(permintaan: String?, onPermintaanSelesai: () -> Unit, tampilkanPesan: TampilkanPesan) {
    val vm: GrupViewModel = koinViewModel()
    val state by vm.state.collectAsStateWithLifecycle()
    KumpulkanEfek(vm.efek) { efek ->
        when (efek) {
            is GrupEfek.Pesan -> tampilkanPesan(
                efek.teks,
                if (efek.bisaUrung) ({ vm.onEvent(GrupEvent.Urungkan) }) else null,
            )
        }
    }
    LaunchedEffect(permintaan) {
        if (permintaan == null) return@LaunchedEffect
        vm.onEvent(GrupEvent.PilihGrup(permintaan))
        onPermintaanSelesai()
    }
    GrupScreen(state, vm::onEvent)
}

@Composable
internal fun GrupScreen(ui: GrupUiState, onEvent: (GrupEvent) -> Unit) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        KepalaGrup(ui, onEvent)
        Column(Modifier.padding(horizontal = 16.dp).padding(top = 20.dp)) {
            val grup = ui.grup
            if (grup == null) {
                Text("Belum ada grup.", style = MaterialTheme.typography.bodyLarge)
                return@Column
            }
            when (ui.tampilan) {
                TampilanGrup.HARI -> IsiHari(ui, onEvent)
                TampilanGrup.MINGGU -> IsiPekan(ui) { onEvent(GrupEvent.PilihHari(it)) }
            }
            HorizontalDivider(Modifier.padding(top = 24.dp), color = Warna.outline)
            BarisSaklar("Bagikan jam sibukku", "Tanpa judul, tempat, atau skor beban.", grup.berbagi) {
                onEvent(GrupEvent.AturBerbagi(it))
            }
            HorizontalDivider(color = Warna.outline)
            DaftarAjakan(ui, onEvent)
            RuangBilah()
        }
    }
    ui.form?.let { LembarAjakan(it, ui.zona, onEvent) }
    ui.pilihWaktu?.let { LembarPilihWaktu(it, ui.zona, onEvent) }
}

@Composable
private fun KepalaGrup(ui: GrupUiState, onEvent: (GrupEvent) -> Unit) {
    Column(Modifier.fillMaxWidth().background(Warna.langit).statusBarsPadding().padding(top = 8.dp)) {
        Row(Modifier.padding(end = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            PilihanGrup(ui, Modifier.weight(1f)) { onEvent(GrupEvent.PilihGrup(it)) }
            TombolNotifikasi()
        }
        TabTeks(
            listOf(TampilanGrup.HARI to "Hari", TampilanGrup.MINGGU to "Minggu"),
            ui.tampilan,
            { onEvent(GrupEvent.PilihTampilan(it)) },
            Modifier.padding(horizontal = 16.dp).padding(bottom = 8.dp),
        )
        if (ui.tampilan == TampilanGrup.HARI) PitaHari(ui) { onEvent(GrupEvent.PilihHari(it)) }
    }
}

@Composable
private fun PilihanGrup(ui: GrupUiState, modifier: Modifier, onPilih: (String) -> Unit) {
    Row(
        modifier.horizontalScroll(rememberScrollState()).selectableGroup().padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        ui.daftar.forEach { grup ->
            val aktif = grup.id == ui.grup?.id
            Box(
                Modifier.heightIn(min = 48.dp).selectable(aktif, role = Role.Tab) { onPilih(grup.id) },
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    grup.nama,
                    style = MaterialTheme.typography.headlineMedium,
                    color = if (aktif) Warna.ink else Warna.onLangitMuted,
                )
            }
        }
    }
}

@Composable
internal fun PitaHari(ui: GrupUiState, onPilih: (LocalDate) -> Unit) {
    Row(Modifier.padding(horizontal = 4.dp).padding(bottom = 8.dp)) {
        ui.pekan.forEach { tanggal ->
            val dipilih = tanggal == ui.dipilih
            val warna = if (dipilih) Warna.onPrimary else Warna.ink
            Column(
                Modifier
                    .weight(1f)
                    .clickable(role = Role.Button) { onPilih(tanggal) }
                    .padding(horizontal = 3.dp)
                    .clip(Bentuk.sm)
                    .then(if (dipilih) Modifier.background(Warna.primary) else Modifier)
                    .semantics(mergeDescendants = true) {
                        selected = dipilih
                        contentDescription = tanggal.panjang() + if (tanggal == ui.hariIni) ", hari ini" else ""
                    }
                    .heightIn(min = 58.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Text(tanggal.hariSingkat(), style = MaterialTheme.typography.labelSmall, color = warna)
                Text(
                    "${tanggal.dayOfMonth}",
                    style = MaterialTheme.typography.titleLarge,
                    color = warna,
                    textDecoration = if (tanggal == ui.hariIni) TextDecoration.Underline else null,
                )
            }
        }
    }
}
