package com.example.smartcalendar.ui.profil

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.smartcalendar.data.Persona
import com.example.smartcalendar.engine.EngineConfig
import com.example.smartcalendar.engine.ProfilKapasitas
import com.example.smartcalendar.ui.komponen.ChipPilih
import com.example.smartcalendar.ui.komponen.Ikon
import com.example.smartcalendar.ui.komponen.KartuPermukaan
import com.example.smartcalendar.ui.komponen.TombolSekunder
import com.example.smartcalendar.ui.komponen.angkaJam
import com.example.smartcalendar.ui.theme.Warna
import org.koin.compose.viewmodel.koinViewModel

/** F8 capacity profile and the demo persona picker. */
@Composable
fun ProfilRoute() {
    val vm: ProfilViewModel = koinViewModel()
    val state by vm.state.collectAsStateWithLifecycle()
    ProfilScreen(state, vm::onEvent)
}

@Composable
internal fun ProfilScreen(state: ProfilUiState, onEvent: (ProfilEvent) -> Unit) {
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
            .padding(top = 8.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("Profil", style = MaterialTheme.typography.headlineLarge)

        KartuPersona(state.persona, onEvent)

        KartuKapasitas(state.profil, onEvent)

        KartuPengingat(state.pengingatAktif, onEvent)

        TombolSekunder("Kembalikan data demo dan profil baku", { onEvent(ProfilEvent.Ulang) }, Modifier.fillMaxWidth())

        TombolSekunder("keluar", { onEvent(ProfilEvent.Keluar) }, Modifier.fillMaxWidth())
    }
}

@Composable
private fun Pengatur(judul: String, nilai: String, baku: String, onKurang: () -> Unit, onTambah: () -> Unit) {
    Row(Modifier.padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(judul, style = MaterialTheme.typography.labelLarge)
            Text(baku, style = MaterialTheme.typography.bodySmall, color = Warna.onSurfaceMuted)
        }
        IconButton(onClick = onKurang) { Icon(Ikon.Kurang, contentDescription = "Kurangi $judul") }
        Text(
            nilai,
            style = MaterialTheme.typography.titleMedium,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 2.dp),
        )
        IconButton(onClick = onTambah) { Icon(Ikon.Tambah, contentDescription = "Tambah $judul") }
    }
}

@Composable
private fun KartuPersona(terpilih: Persona, onEvent: (ProfilEvent) -> Unit) {
    KartuPermukaan(Modifier.fillMaxWidth()) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Persona demo", style = MaterialTheme.typography.titleLarge)
            Persona.entries.forEach { persona ->
                ChipPilih(
                    "${persona.nama} · ${persona.label}",
                    terpilih == persona,
                    { onEvent(ProfilEvent.PilihPersona(persona)) },
                    Modifier.fillMaxWidth(),
                )
            }
            Text(terpilih.deskripsi, style = MaterialTheme.typography.bodySmall, color = Warna.onSurfaceMuted)
            Text(
                "Waktu demo dikunci ke Senin pukul 07.00 minggu ini, agar seluruh minggu bisa disimulasikan. " +
                    "Mengganti persona memuat ulang kalender contohnya.",
                style = MaterialTheme.typography.bodySmall,
                color = Warna.onSurfaceMuted,
            )
        }
    }
}

@Composable
private fun KartuKapasitas(profil: ProfilKapasitas, onEvent: (ProfilEvent) -> Unit) {
    KartuPermukaan(Modifier.fillMaxWidth()) {
        Column {
            Text("Profil kapasitas", style = MaterialTheme.typography.titleLarge)
            Text(
                "Angka ini dipakai di semua hitungan bentrok dan skor beban.",
                style = MaterialTheme.typography.bodySmall,
                color = Warna.onSurfaceMuted,
                modifier = Modifier.padding(bottom = 8.dp),
            )
            Pengatur(
                "Jam aktif per hari",
                "${angkaJam(profil.kapasitasJam)} jam",
                "Baku ${angkaJam(EngineConfig.KAPASITAS_JAM_BAKU)} jam",
                onKurang = { onEvent(ProfilEvent.Geser(Pengaturan.KAPASITAS, -1)) },
                onTambah = { onEvent(ProfilEvent.Geser(Pengaturan.KAPASITAS, 1)) },
            )
            HorizontalDivider(color = Warna.outline)
            Pengatur(
                "Tidur minimum",
                "${angkaJam(profil.tidurMin.toMinutes() / 60.0)} jam",
                "Baku ${angkaJam(EngineConfig.TIDUR_MIN_BAKU.toMinutes() / 60.0)} jam",
                onKurang = { onEvent(ProfilEvent.Geser(Pengaturan.TIDUR, -1)) },
                onTambah = { onEvent(ProfilEvent.Geser(Pengaturan.TIDUR, 1)) },
            )
            HorizontalDivider(color = Warna.outline)
            Pengatur(
                "Jeda minimum",
                "${profil.jedaMin.toMinutes()} menit",
                "Baku ${EngineConfig.JEDA_MIN_BAKU.toMinutes()} menit",
                onKurang = { onEvent(ProfilEvent.Geser(Pengaturan.JEDA, -1)) },
                onTambah = { onEvent(ProfilEvent.Geser(Pengaturan.JEDA, 1)) },
            )
            HorizontalDivider(color = Warna.outline)
            Pengatur(
                "Waktu transit antarlokasi",
                "${profil.transit.toMinutes()} menit",
                "Baku ${EngineConfig.TRANSIT_BAKU.toMinutes()} menit",
                onKurang = { onEvent(ProfilEvent.Geser(Pengaturan.TRANSIT, -1)) },
                onTambah = { onEvent(ProfilEvent.Geser(Pengaturan.TRANSIT, 1)) },
            )
            Text(
                "Zona waktu: Asia/Jakarta (WIB)",
                style = MaterialTheme.typography.bodySmall,
                color = Warna.onSurfaceMuted,
                modifier = Modifier.padding(top = 8.dp),
            )
        }
    }
}
