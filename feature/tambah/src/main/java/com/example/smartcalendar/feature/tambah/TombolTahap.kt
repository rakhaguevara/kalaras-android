package com.example.smartcalendar.feature.tambah

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.smartcalendar.core.ui.komponen.TombolSekunder
import com.example.smartcalendar.core.ui.komponen.TombolUtama
import com.example.smartcalendar.core.ui.komponen.teks
import com.example.smartcalendar.core.ui.theme.Warna

@Composable
internal fun TombolTahap(ui: TambahUiState, onEvent: (TambahEvent) -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Warna.surface)
            .navigationBarsPadding()
            .padding(
                horizontal = 16.dp,
                vertical = 12.dp,
            ),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        when (ui.tahap) {

            // Tombol tahap menulis
            Tahap.TULIS -> TombolTulis(ui, onEvent)

            // Tombol tahap pemeriksaan
            Tahap.PERIKSA -> TombolPeriksa(ui.semuaLengkap, onEvent)

            // Tombol tahap keputusan
            Tahap.KEPUTUSAN -> {
                TombolUtama(
                    "Jadwalkan ke kalender",
                    { onEvent(TambahEvent.Simpan) },
                    Modifier.fillMaxWidth(),
                )

                TombolSekunder(
                    "Batal",
                    { onEvent(TambahEvent.Batal) },
                    Modifier.fillMaxWidth(),
                )
            }

            Tahap.MEMBACA,
            Tahap.MENGHITUNG -> Unit
        }
    }
}

/** Buttons of the writing stage. */
@Composable
private fun TombolTulis(ui: TambahUiState, onEvent: (TambahEvent) -> Unit) {
    if (ui.tab == TabInput.TEMPEL_WA) {

        TombolUtama(
            teks = "Ekstrak pesan jadi draf",
            onClick = { onEvent(TambahEvent.Ekstrak) },
            modifier = Modifier.fillMaxWidth(),
            aktif = ui.teks.isNotBlank()
        )

    } else {

        TombolUtama(
            "Cek dampak di jadwal",
            { onEvent(TambahEvent.Ekstrak) },
            Modifier.fillMaxWidth(),
            aktif = ui.teks.isNotBlank(),
        )

        TombolSekunder(
            "Ubah teks masukan",
            { onEvent(TambahEvent.IsiManual) },
            Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun TombolPeriksa(lengkap: Boolean, onEvent: (TambahEvent) -> Unit) {
    if (!lengkap) {
        Text(
            text = "Lengkapi judul, kategori, hari, dan jam dulu.",
            style = MaterialTheme.typography.bodySmall,
            color = Warna.onSurfaceMuted,
        )
    }

    TombolUtama(
        "Cek dampak di jadwal",
        { onEvent(TambahEvent.HitungDampak) },
        Modifier.fillMaxWidth(),
        aktif = lengkap,
    )

    TombolSekunder(
        "Ubah teks masukan",
        { onEvent(TambahEvent.KembaliKeTulis) },
        Modifier.fillMaxWidth(),
    )
}
