package com.example.smartcalendar.ui.grup

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.smartcalendar.R
import com.example.smartcalendar.mvvm.KumpulkanEfek
import com.example.smartcalendar.ui.TampilkanPesan
import com.example.smartcalendar.ui.komponen.Ikon
import com.example.smartcalendar.ui.komponen.PanggungLaras
import com.example.smartcalendar.ui.theme.Bentuk
import com.example.smartcalendar.ui.theme.Warna
import org.koin.compose.viewmodel.koinViewModel

@Composable
internal fun NotifikasiRoute(onKembali: () -> Unit, tampilkanPesan: TampilkanPesan) {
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
    NotifikasiScreen(state, vm::onEvent, onKembali)
}

/** Invitations from every group; the ones that wait for the user come first. */
@Composable
internal fun NotifikasiScreen(ui: GrupUiState, onEvent: (GrupEvent) -> Unit, onKembali: () -> Unit) {
    Column(Modifier.fillMaxSize().statusBarsPadding()) {
        Row(Modifier.padding(horizontal = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onKembali) { Icon(Ikon.Kiri, contentDescription = "Kembali") }
            Text("Notifikasi", style = MaterialTheme.typography.titleLarge)
        }
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 16.dp)
                .padding(bottom = 24.dp),
        ) {
            if (ui.notifikasi.isEmpty()) {
                val panggung = Modifier.fillMaxWidth().height(200.dp).clip(Bentuk.lg)
                PanggungLaras(R.drawable.laras_kosong, panggung, 150.dp)
                Text(
                    "Belum ada ajakan.",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(top = 16.dp),
                )
            }
            val (menunggu, lainnya) = ui.notifikasi.partition { it.kartu.ajakan.perluAku }
            BagianNotifikasi("Menunggu kamu", menunggu, ui, onEvent)
            BagianNotifikasi("Ajakan lain", lainnya, ui, onEvent)
        }
    }
    ui.pilihWaktu?.let { LembarPilihWaktu(it, ui.zona, onEvent) }
}

@Composable
private fun BagianNotifikasi(
    judul: String,
    isi: List<NotifikasiAjakan>,
    ui: GrupUiState,
    onEvent: (GrupEvent) -> Unit,
) {
    if (isi.isEmpty()) return
    Text(
        judul,
        style = MaterialTheme.typography.headlineMedium,
        color = Warna.ink,
        modifier = Modifier.padding(top = 16.dp, bottom = 12.dp),
    )
    isi.forEach { IsiAjakan(it.kartu, it.jumlahOrang, ui.zona, onEvent, namaGrup = it.namaGrup) }
}
