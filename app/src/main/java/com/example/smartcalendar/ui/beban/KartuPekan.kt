package com.example.smartcalendar.feature.beban

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.smartcalendar.core.ui.komponen.hariSingkat
import com.example.smartcalendar.core.ui.komponen.pendek
import com.example.smartcalendar.core.ui.theme.Warna
import com.example.smartcalendar.core.ui.theme.warna
import com.example.smartcalendar.engine.KategoriBeban
import com.example.smartcalendar.engine.kategori
import java.time.LocalDate

@Composable
internal fun KartuSkorPekan(ui: BebanUiState) {
    KartuBeban {
        Text(
            "Beban pekan ini",
            style = MaterialTheme.typography.labelLarge,
            color = Warna.onSurfaceMuted,
        )

        Spacer(Modifier.height(8.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "${ui.analisis.skor}",
                style = MaterialTheme.typography.displayMedium,
                fontWeight = FontWeight.Bold,
            )

            Text(
                text = " /100",
                style = MaterialTheme.typography.bodyMedium,
                color = Warna.onSurfaceMuted,
            )

            Spacer(Modifier.weight(1f))

            ChipStatus(ui.analisis.skor, kategori(ui.analisis.skor))
        }

        LinearProgressIndicator(
            progress = { (ui.analisis.skor / 100f).coerceIn(0f, 1f) },
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(20.dp)),
            color = kategori(ui.analisis.skor).warna().aksen,
            trackColor = Warna.surfaceAlt,
        )

        Spacer(Modifier.height(4.dp))

        Text(
            text = if (ui.analisis.rawan) {
                "Pekan ini perlu perhatian karena terdapat beberapa hari dengan beban tinggi."
            } else {
                "Pekan ini masih relatif terkendali berdasarkan analisis beban harian."
            },
            style = MaterialTheme.typography.bodySmall,
            color = Warna.onSurfaceMuted,
        )
    }
}

@Composable
internal fun KartuPetaMingguan(
    ui: BebanUiState,
    tanggalDipilih: LocalDate,
    onPilihHari: (LocalDate) -> Unit,
    onMingguSebelumnya: () -> Unit,
    onMingguBerikutnya: () -> Unit,
) {
    KartuBeban {
        Text(
            "Peta beban 7 hari",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            TextButton(onClick = onMingguSebelumnya) {
                Text("‹ Sebelumnya")
            }

            Text(
                text = rentangMingguLokal(ui.minggu),
                style = MaterialTheme.typography.labelMedium,
                textAlign = TextAlign.Center,
            )

            TextButton(onClick = onMingguBerikutnya) {
                Text("Berikutnya ›")
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            ui.analisis.harian.forEach { hari ->
                val aktif = tanggalDipilih == hari.tanggal
                val warna = hari.kategori.warna()

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            if (aktif) warna.wadah else warna.wadah.copy(alpha = 0.65f)
                        )
                        .clickable {
                            onPilihHari(hari.tanggal)
                        }
                        .padding(vertical = 9.dp, horizontal = 2.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                    Text(
                        hari.tanggal.hariSingkat(),
                        style = MaterialTheme.typography.labelSmall,
                        color = warna.teks,
                    )

                    Text(
                        "${hari.skor}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = warna.teks,
                    )

                    Text(
                        when (hari.kategori) {
                            KategoriBeban.RINGAN -> "Ringan"
                            KategoriBeban.PADAT -> "Padat"
                            KategoriBeban.OVERLOAD -> "Over"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = warna.teks,
                    )
                }
            }
        }

        Text(
            "Ambang: di bawah 50 ringan, 50–74 padat, dan 75 ke atas overload.",
            style = MaterialTheme.typography.bodySmall,
            color = Warna.onSurfaceMuted,
        )
    }
}

internal fun rentangMingguLokal(awal: LocalDate): String = "${awal.pendek()} – ${awal.plusDays(6).pendek()}"
