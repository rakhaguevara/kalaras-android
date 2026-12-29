package com.example.smartcalendar.feature.tambah

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.smartcalendar.core.mvvm.KumpulkanEfek
import com.example.smartcalendar.core.ui.komponen.Ikon
import com.example.smartcalendar.core.ui.komponen.KerangkaAi
import com.example.smartcalendar.core.ui.komponen.Memuat
import com.example.smartcalendar.core.ui.komponen.label
import com.example.smartcalendar.core.ui.theme.Warna
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun TambahRoute(
    onSelesai: (String?) -> Unit,
) {
    val vm: TambahViewModel = koinViewModel()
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
                    .clip(
                        RoundedCornerShape(
                            topStart = 28.dp,
                            topEnd = 28.dp,
                        )
                    )
                    .background(Warna.surface)
                    .imePadding(),
            ) {

                PeganganDialog(Modifier.align(Alignment.CenterHorizontally))

                KepalaTambah(kembali)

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
                                "Menghitung bentrok dan skor beban…"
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

                TombolTahap(ui, onEvent)
            }
        }
    }
}

@Composable
private fun PeganganDialog(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .padding(top = 10.dp)
            .size(
                width = 40.dp,
                height = 5.dp,
            )
            .clip(CircleShape)
            .background(
                Warna.outlineStrong.copy(alpha = 0.35f)
            ),
    )
}

@Composable
private fun KepalaTambah(onTutup: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                start = 20.dp,
                end = 12.dp,
                top = 12.dp,
                bottom = 8.dp,
            ),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = "Tambah kegiatan",
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.SemiBold,
            color = Warna.ink,
        )

        IconButton(onClick = onTutup) {
            Icon(
                imageVector = Ikon.Tutup,
                contentDescription = "Tutup",
                tint = Warna.onSurfaceMuted,
            )
        }
    }
}

@Composable
private fun TabPilihanInput(ui: TambahUiState, onEvent: (TambahEvent) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 22.dp)
            .clip(CircleShape)
            .background(Warna.surfaceAlt)
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        TabInput.entries.forEach { tab ->

            val aktif = ui.tab == tab

            Text(
                text = tab.label,
                modifier = Modifier
                    .weight(1f)
                    .clip(CircleShape)
                    .background(
                        if (aktif) {
                            Warna.surface
                        } else {
                            Color.Transparent
                        }
                    )
                    .clickable { onEvent(TambahEvent.PilihTab(tab)) }
                    .padding(
                        horizontal = 6.dp,
                        vertical = 10.dp,
                    ),
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.labelLarge,
                color = if (aktif) {
                    Warna.ink
                } else {
                    Warna.onSurfaceMuted
                },
            )
        }
    }
}
