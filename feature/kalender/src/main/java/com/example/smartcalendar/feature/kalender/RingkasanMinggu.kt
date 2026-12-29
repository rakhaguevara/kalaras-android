package com.example.smartcalendar.feature.kalender

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.smartcalendar.core.ui.komponen.ChipBeban
import com.example.smartcalendar.core.ui.komponen.KartuPermukaan
import com.example.smartcalendar.core.ui.komponen.angkaJam
import com.example.smartcalendar.core.ui.theme.Warna
import com.example.smartcalendar.engine.Bentrok
import com.example.smartcalendar.engine.kategori

@Composable
internal fun HeaderKalender(
    minggu: String,
    ringkasan: String,
) {
    Column(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .padding(top = 8.dp),
        verticalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        Text(
            minggu,
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.SemiBold,
            color = Warna.ink,
        )

        Text(
            ringkasan,
            style = MaterialTheme.typography.bodyLarge,
            color = Warna.onSurfaceMuted,
        )
    }
}

@Composable
internal fun RingkasanMinggu(
    ui: KalenderUiState,
    onAnalisis: () -> Unit,
) {
    KartuPermukaan(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        padding = 20.dp,
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            JudulRingkasan(onAnalisis)

            AngkaSkorPekan(ui.analisis.skor)

            BilahSkorPekan(ui.analisis.skor)

            AmbangSkor(ui.hariPadat)

            DeretMetrik(ui)
        }
    }
}

@Composable
internal fun MetrikKalender(
    judul: String,
    nilai: String,
    unit: String,
    modifier: Modifier = Modifier,
) {
    KartuPermukaan(
        modifier = modifier,
        padding = 12.dp,
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(7.dp),
        ) {
            Text(
                judul,
                style = MaterialTheme.typography.bodyMedium,
                color = Warna.onSurfaceMuted,
            )

            Row(
                verticalAlignment = Alignment.Bottom,
            ) {
                Text(
                    nilai,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Medium,
                    color = Warna.ink,
                )

                Text(
                    " $unit",
                    style = MaterialTheme.typography.bodySmall,
                    color = Warna.onSurfaceMuted,
                )
            }
        }
    }
}

@Composable
private fun JudulRingkasan(onAnalisis: () -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            "Ringkasan beban pekan ini",
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.titleMedium,
            color = Warna.onSurfaceMuted,
        )

        Text(
            "Lihat analisis  ›",
            modifier = Modifier
                .clip(CircleShape)
                .background(Warna.surface)
                .border(1.dp, Warna.outline, CircleShape)
                .clickable(role = Role.Button, onClick = onAnalisis)
                .padding(horizontal = 14.dp, vertical = 8.dp),
            style = MaterialTheme.typography.labelLarge,
            color = Warna.onPrimaryContainer,
        )
    }
}

@Composable
private fun AngkaSkorPekan(skor: Int) {
    Row(
        verticalAlignment = Alignment.Bottom,
    ) {
        Text(
            "$skor",
            style = MaterialTheme.typography.displayMedium,
            fontWeight = FontWeight.SemiBold,
            color = Warna.ink,
        )

        Text(
            " /100",
            modifier = Modifier.padding(start = 4.dp, bottom = 8.dp),
            style = MaterialTheme.typography.titleLarge,
            color = Warna.onSurfaceMuted,
        )

        Spacer(Modifier.width(12.dp))
        ChipBeban(skor, kategori(skor))
    }
}

@Composable
private fun BilahSkorPekan(skor: Int) {
    Box(
        Modifier
            .fillMaxWidth()
            .height(12.dp)
            .clip(CircleShape)
            .background(Warna.surfaceAlt),
    ) {
        Box(
            Modifier
                .fillMaxWidth(
                    skor.coerceIn(0, 100) / 100f,
                )
                .height(12.dp)
                .clip(CircleShape)
                .background(Warna.primary),
        )
    }
}

@Composable
private fun AmbangSkor(hariPadat: Int) {
    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            "Hari padat: $hariPadat",
            style = MaterialTheme.typography.bodyMedium,
            color = Warna.onSurfaceMuted,
        )

        Text(
            "Padat 50 · Overload 75",
            style = MaterialTheme.typography.bodyMedium,
            color = Warna.onSurfaceMuted,
        )
    }
}

@Composable
private fun DeretMetrik(ui: KalenderUiState) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        MetrikKalender(
            judul = "Hari padat",
            nilai = "${ui.hariPadat}",
            unit = "hari",
            modifier = Modifier.weight(1f),
        )

        MetrikKalender(
            judul = "Bentrok",
            nilai = "${ui.jumlahBentrok}",
            unit = "kasus",
            modifier = Modifier.weight(1f),
        )

        MetrikKalender(
            judul = "Ruang kosong",
            nilai = angkaJam(ui.jamKosong),
            unit = "jam",
            modifier = Modifier.weight(1f),
        )
    }
}
