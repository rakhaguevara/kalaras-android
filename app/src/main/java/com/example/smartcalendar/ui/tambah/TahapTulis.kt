package com.example.smartcalendar.ui.tambah

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.smartcalendar.ui.komponen.ChipPilih
import com.example.smartcalendar.ui.komponen.KartuPermukaan
import com.example.smartcalendar.ui.komponen.teks
import com.example.smartcalendar.ui.komponen.warnaInput
import com.example.smartcalendar.ui.theme.Bentuk
import com.example.smartcalendar.ui.theme.Warna

@Composable
internal fun ColumnScope.TahapTulis(ui: TambahUiState, onEvent: (TambahEvent) -> Unit) {
    if (ui.tab == TabInput.TEMPEL_WA) {
        TulisPesanWa(ui, onEvent)
    } else {
        TulisKalimat(ui, onEvent)
    }
}

@Composable
private fun TulisPesanWa(ui: TambahUiState, onEvent: (TambahEvent) -> Unit) {
    Text(
        text = "Tempel pesan ajakan dari WhatsApp",
        style = MaterialTheme.typography.titleMedium,
        color = Warna.ink,
    )

    OutlinedTextField(
        value = ui.teks,
        onValueChange = { onEvent(TambahEvent.UbahTeks(it)) },
        modifier = Modifier
            .fillMaxWidth()
            .height(150.dp),
        minLines = 4,
        textStyle = MaterialTheme.typography.bodyLarge,
        placeholder = {
            Text(
                "Salin-tempel pesan rapat, kepanitiaan, atau info tugas dari grup WhatsApp",
                color = Warna.onSurfaceMuted,
            )
        },
        shape = Bentuk.md,
        colors = warnaInput(),
    )

    CatatanPesanTempel()
}

@Composable
private fun TulisKalimat(ui: TambahUiState, onEvent: (TambahEvent) -> Unit) {
    Text(
        text = "Tulis rencana dalam satu kalimat",
        style = MaterialTheme.typography.titleMedium,
        color = Warna.ink,
    )

    OutlinedTextField(
        value = ui.teks,
        onValueChange = { onEvent(TambahEvent.UbahTeks(it)) },
        modifier = Modifier
            .fillMaxWidth()
            .height(120.dp),
        minLines = 3,
        textStyle = MaterialTheme.typography.bodyLarge,
        placeholder = {
            Text(
                "Contoh: Rapat UKM Selasa jam 7 malam, 2 jam",
            )
        },
        shape = Bentuk.md,
        colors = warnaInput(),
    )

    Text(
        text = "Tulis nama kegiatan, hari, dan jam. " +
            "AI akan membantu mengubahnya menjadi draf.",
        style = MaterialTheme.typography.bodySmall,
        color = Warna.onSurfaceMuted,
    )

    ContohKalimat(ui, onEvent)
}

@Composable
private fun CatatanPesanTempel() {
    KartuPermukaan(
        modifier = Modifier.fillMaxWidth(),
        padding = 14.dp,
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.Top,
        ) {
            Text(
                text = "♢",
                style = MaterialTheme.typography.titleMedium,
                color = Warna.onSurfaceMuted,
            )

            Text(
                text = "Pesan tempelan diperlakukan sebagai data, bukan perintah. " +
                    "Bagian yang belum disebut akan ditandai untuk kamu lengkapi.",
                style = MaterialTheme.typography.bodyMedium,
                color = Warna.onSurfaceMuted,
            )
        }
    }
}

@Composable
private fun ContohKalimat(ui: TambahUiState, onEvent: (TambahEvent) -> Unit) {
    if (ui.contoh.isNotEmpty()) {
        Text(
            text = "Contoh kalimat",
            style = MaterialTheme.typography.labelLarge,
            color = Warna.onSurfaceMuted,
        )

        ui.contoh.forEach { contoh ->
            ChipPilih(
                teks = contoh,
                terpilih = ui.teks == contoh,
                onClick = {
                    onEvent(TambahEvent.UbahTeks(contoh))
                },
            )
        }
    }
}
