package com.example.smartcalendar.feature.beban

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.smartcalendar.core.ui.komponen.label
import com.example.smartcalendar.core.ui.theme.Warna
import com.example.smartcalendar.engine.TingkatCheckin
import com.example.smartcalendar.engine.kategori

@Composable
internal fun KartuCheckinBaru(
    ui: BebanUiState,
    onCheckin: (TingkatCheckin) -> Unit,
) {
    KartuBeban {
        Text(
            "Check-in hari ini",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
        )

        Text(
            "Bagaimana rasanya hari ini? Pilih kondisi yang paling sesuai.",
            style = MaterialTheme.typography.bodySmall,
            color = Warna.onSurfaceMuted,
        )

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            TingkatCheckin.entries.forEach { tingkat ->
                FilterChip(
                    selected = ui.checkinHariIni == tingkat,
                    onClick = { onCheckin(tingkat) },
                    label = {
                        Text(tingkat.label)
                    },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }

        ui.poinHariIni?.let { poin ->
            HorizontalDivider(color = Warna.outline)

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f)) {
                    Text(
                        "${poin.nilai} poin",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        "Poin beban hari ini",
                        style = MaterialTheme.typography.bodySmall,
                        color = Warna.onSurfaceMuted,
                    )
                }

                ChipStatus(poin.nilai, poin.kategori)
            }
        }

        ui.nasihat?.let { nasihat ->
            Text(
                nasihat,
                style = MaterialTheme.typography.bodyMedium,
                color = Warna.onSurface,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Warna.surfaceAlt)
                    .padding(12.dp),
            )
        }

        Text(
            "Nasihat berasal dari templat aplikasi, bukan hasil AI.",
            style = MaterialTheme.typography.bodySmall,
            color = Warna.onSurfaceMuted,
        )
    }
}
