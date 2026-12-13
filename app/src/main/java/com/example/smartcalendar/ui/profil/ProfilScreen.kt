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
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.example.smartcalendar.data.Keadaan
import com.example.smartcalendar.data.RepositoriKalaras
import com.example.smartcalendar.data.demo.Persona
import com.example.smartcalendar.engine.EngineConfig
import com.example.smartcalendar.engine.ProfilKapasitas
import com.example.smartcalendar.ui.komponen.ChipPilih
import com.example.smartcalendar.ui.komponen.Ikon
import com.example.smartcalendar.ui.komponen.KartuPermukaan
import com.example.smartcalendar.ui.komponen.TombolSekunder
import com.example.smartcalendar.ui.komponen.angkaJam
import com.example.smartcalendar.ui.theme.Warna
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import org.koin.compose.viewmodel.koinViewModel
import java.time.Duration

class ProfilViewModel(private val repo: RepositoriKalaras) : ViewModel() {
    val keadaan: StateFlow<Keadaan> = repo.keadaan.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), repo.keadaan.value)

    fun pilihPersona(p: Persona) = repo.pilihPersona(p)

    fun ubah(ubah: (ProfilKapasitas) -> ProfilKapasitas) = repo.ubahProfil(ubah(repo.keadaan.value.profil))

    fun ulang() = repo.ulangDemo()
}

/** F8 capacity profile and the demo persona picker. */
@Composable
fun ProfilScreen(vm: ProfilViewModel = koinViewModel()) {
    val k by vm.keadaan.collectAsStateWithLifecycle()
    val p = k.profil

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
            .padding(top = 8.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("Profil", style = MaterialTheme.typography.headlineLarge)

        KartuPermukaan(Modifier.fillMaxWidth()) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Persona demo", style = MaterialTheme.typography.titleLarge)
                Persona.entries.forEach { persona ->
                    ChipPilih(
                        "${persona.nama} · ${persona.label}",
                        k.persona == persona,
                        { vm.pilihPersona(persona) },
                        Modifier.fillMaxWidth(),
                    )
                }
                Text(k.persona.deskripsi, style = MaterialTheme.typography.bodySmall, color = Warna.onSurfaceMuted)
                Text(
                    "Waktu demo dikunci ke Senin pukul 07.00 minggu ini, agar seluruh minggu bisa disimulasikan. " +
                        "Mengganti persona memuat ulang kalender contohnya.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Warna.onSurfaceMuted,
                )
            }
        }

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
                    "${angkaJam(p.kapasitasJam)} jam",
                    "Baku ${angkaJam(EngineConfig.KAPASITAS_JAM_BAKU)} jam",
                    onKurang = { vm.ubah { it.copy(kapasitasJam = (it.kapasitasJam - 0.5).coerceAtLeast(2.0)) } },
                    onTambah = { vm.ubah { it.copy(kapasitasJam = (it.kapasitasJam + 0.5).coerceAtMost(16.0)) } },
                )
                HorizontalDivider(color = Warna.outline)
                Pengatur(
                    "Tidur minimum",
                    "${angkaJam(p.tidurMin.toMinutes() / 60.0)} jam",
                    "Baku ${angkaJam(EngineConfig.TIDUR_MIN_BAKU.toMinutes() / 60.0)} jam",
                    onKurang = { vm.ubah { it.copy(tidurMin = (it.tidurMin - Duration.ofMinutes(30)).coerceIn(Duration.ofHours(4), Duration.ofHours(10))) } },
                    onTambah = { vm.ubah { it.copy(tidurMin = (it.tidurMin + Duration.ofMinutes(30)).coerceIn(Duration.ofHours(4), Duration.ofHours(10))) } },
                )
                HorizontalDivider(color = Warna.outline)
                Pengatur(
                    "Jeda minimum",
                    "${p.jedaMin.toMinutes()} menit",
                    "Baku ${EngineConfig.JEDA_MIN_BAKU.toMinutes()} menit",
                    onKurang = { vm.ubah { it.copy(jedaMin = (it.jedaMin - Duration.ofMinutes(5)).coerceIn(Duration.ZERO, Duration.ofMinutes(120))) } },
                    onTambah = { vm.ubah { it.copy(jedaMin = (it.jedaMin + Duration.ofMinutes(5)).coerceIn(Duration.ZERO, Duration.ofMinutes(120))) } },
                )
                HorizontalDivider(color = Warna.outline)
                Pengatur(
                    "Waktu transit antarlokasi",
                    "${p.transit.toMinutes()} menit",
                    "Baku ${EngineConfig.TRANSIT_BAKU.toMinutes()} menit",
                    onKurang = { vm.ubah { it.copy(transit = (it.transit - Duration.ofMinutes(5)).coerceIn(Duration.ZERO, Duration.ofMinutes(120))) } },
                    onTambah = { vm.ubah { it.copy(transit = (it.transit + Duration.ofMinutes(5)).coerceIn(Duration.ZERO, Duration.ofMinutes(120))) } },
                )
                Text(
                    "Zona waktu: Asia/Jakarta (WIB)",
                    style = MaterialTheme.typography.bodySmall,
                    color = Warna.onSurfaceMuted,
                    modifier = Modifier.padding(top = 8.dp),
                )
            }
        }

        TombolSekunder("Kembalikan data demo dan profil baku", vm::ulang, Modifier.fillMaxWidth())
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
        Text(nilai, style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center, modifier = Modifier.padding(horizontal = 2.dp))
        IconButton(onClick = onTambah) { Icon(Ikon.Tambah, contentDescription = "Tambah $judul") }
    }
}
