package com.example.smartcalendar.ui.tambah

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.smartcalendar.mvvm.KumpulkanEfek
import com.example.smartcalendar.ui.komponen.KepalaLembar
import com.example.smartcalendar.ui.komponen.KerangkaAi
import com.example.smartcalendar.ui.komponen.Memuat
import com.example.smartcalendar.ui.komponen.Pegangan
import com.example.smartcalendar.ui.komponen.TabTeks
import com.example.smartcalendar.ui.komponen.label
import com.example.smartcalendar.ui.theme.Bentuk
import com.example.smartcalendar.ui.theme.Warna
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

@Composable
fun TambahRoute(tempel: Boolean, onSelesai: (String?) -> Unit) {
    val vm: TambahViewModel = koinViewModel {
        parametersOf(if (tempel) TabInput.TEMPEL_WA else TabInput.KALIMAT)
    }
    val state by vm.state.collectAsStateWithLifecycle()
    KumpulkanEfek(vm.efek) { efek ->
        when (efek) {
            is TambahEfek.Tutup -> onSelesai(efek.pesan)
        }
    }
    TambahScreen(state, vm::onEvent)
}

@Composable
internal fun TambahScreen(ui: TambahUiState, onEvent: (TambahEvent) -> Unit) {
    val kembali: () -> Unit = { onEvent(TambahEvent.Kembali) }

    BackHandler(onBack = kembali)

    Dialog(
        onDismissRequest = kembali,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false,
        ),
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(0.92f)
                    .align(Alignment.BottomCenter)
                    .clip(Bentuk.lembar)
                    .background(Warna.surface)
                    .imePadding(),
            ) {
                Pegangan()

                KepalaLembar("Tambah kegiatan", kembali)

                TabPilihanInput(ui, onEvent)

                HorizontalDivider(
                    modifier = Modifier.padding(top = 12.dp),
                    color = Warna.outline,
                )

                // Konten utama
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(
                            horizontal = 20.dp,
                            vertical = 16.dp,
                        ),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    IsiTahap(ui, onEvent)
                }

                TombolTahap(ui, onEvent)
            }
        }
    }
}

@Composable
private fun TabPilihanInput(ui: TambahUiState, onEvent: (TambahEvent) -> Unit) {
    TabTeks(
        pilihan = TabInput.entries.map { it to it.label },
        terpilih = ui.tab,
        onPilih = { onEvent(TambahEvent.PilihTab(it)) },
        modifier = Modifier.padding(horizontal = 20.dp),
    )
}

@Composable
private fun ColumnScope.IsiTahap(ui: TambahUiState, onEvent: (TambahEvent) -> Unit) {
    when (ui.tahap) {
        // Tahap menulis
        Tahap.TULIS -> TahapTulis(ui, onEvent)

        // Tahap membaca kalimat oleh AI
        Tahap.MEMBACA -> {
            Text(
                text = "Sedang membaca kalimat…",
                style = MaterialTheme.typography.titleMedium,
            )

            KerangkaAi()
        }

        // Tahap pemeriksaan draf
        Tahap.PERIKSA -> TahapPeriksa(ui, onEvent)

        // Tahap menghitung dampak
        Tahap.MENGHITUNG -> {
            Memuat(
                "Menghitung bentrok dan skor beban…",
            )
        }

        // Tahap menampilkan keputusan
        Tahap.KEPUTUSAN -> {
            ui.hasil?.let { hasil ->
                KartuKeputusan(
                    ui,
                    hasil,
                    { onEvent(TambahEvent.PakaiSlot(it)) },
                    { onEvent(TambahEvent.BeriKoreksi(it)) },
                )
            }
        }
    }
}
