
package com.example.smartcalendar.feature.tambah

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.example.smartcalendar.core.ui.komponen.ikon
import com.example.smartcalendar.core.ui.komponen.label
import com.example.smartcalendar.core.ui.komponen.status
import com.example.smartcalendar.core.ui.theme.Bentuk
import com.example.smartcalendar.core.ui.theme.Warna
import com.example.smartcalendar.engine.HasilSimulasi
import com.example.smartcalendar.engine.SlotAlternatif

@Composable
internal fun KartuKeputusan(
    ui: TambahUiState,
    hasil: HasilSimulasi,
    onPakaiSlot: (SlotAlternatif) -> Unit,
    onKoreksi: (Koreksi) -> Unit,
) {
    val zona = ui.zona
    Column(verticalArrangement = Arrangement.spacedBy(18.dp)) {

        // Label simulasi
        Text(
            "Simulasi draf · kalender asli belum berubah",
            modifier = Modifier.padding(start = 20.dp),
            style = MaterialTheme.typography.titleMedium,
            color = Warna.onSurfaceMuted,
        )

        KartuRingkasanKeputusan(hasil, ui.penjelasan?.ringkasan)

        KartuPerbandingan(hasil)

        KartuAlasan(hasil, zona)

        ui.penjelasan?.let { KartuPenjelasan(it) }

        DaftarSlot(hasil, zona, onPakaiSlot)

        KartuUmpanBalik(ui.koreksi, onKoreksi)
    }
}

@Composable
private fun KartuRingkasanKeputusan(hasil: HasilSimulasi, ringkasan: String?) {
    val status = hasil.keputusan.status()

    Column(
        Modifier
            .fillMaxWidth()
            .clip(Bentuk.lg)
            .background(status.wadah)
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                hasil.keputusan.ikon(),
                contentDescription = null,
                tint = status.aksen,
                modifier = Modifier.size(30.dp),
            )

            Spacer(Modifier.width(12.dp))

            Text(
                hasil.keputusan.label,
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.headlineMedium,
                color = status.teks,
            )

            Text(
                "Perkiraan",
                modifier = Modifier
                    .clip(Bentuk.pil)
                    .background(Warna.surface)
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                style = MaterialTheme.typography.labelMedium,
                color = Warna.ink,
            )
        }

        ringkasan?.let {
            Text(
                it,
                style = MaterialTheme.typography.bodyLarge,
                color = status.teks,
            )
        }
    }
}
