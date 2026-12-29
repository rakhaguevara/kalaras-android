package com.example.smartcalendar.feature.beban

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.smartcalendar.core.ui.komponen.label
import com.example.smartcalendar.core.ui.komponen.panjang
import com.example.smartcalendar.core.ui.komponen.panjangLengkap
import com.example.smartcalendar.core.ui.theme.Warna
import com.example.smartcalendar.core.ui.theme.warna
import com.example.smartcalendar.engine.EngineConfig
import com.example.smartcalendar.engine.RincianSkor
import com.example.smartcalendar.engine.hitungPoin
import com.example.smartcalendar.engine.kategori
import java.time.LocalDate
import kotlin.math.roundToInt

@Composable
internal fun KartuRincianHari(
    hari: RincianSkor,
    ui: BebanUiState,
    onBukaRincian: () -> Unit,
) {
    val warna = hari.kategori.warna()

    KartuBeban {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    hari.tanggal.panjang(),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                )

                Text(
                    "Rincian beban harian",
                    style = MaterialTheme.typography.bodySmall,
                    color = Warna.onSurfaceMuted,
                )
            }

            ChipStatus(hari.skor, hari.kategori)
        }

        Spacer(Modifier.height(8.dp))

        Text(
            "Jam terpakai hari ini",
            style = MaterialTheme.typography.labelMedium,
        )

        Row(
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                "${formatJam(hari.totalJam)} / ${formatJam(ui.profil.kapasitasJam)} jam",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
        }

        LinearProgressIndicator(
            progress = {
                (hari.totalJam / ui.profil.kapasitasJam.coerceAtLeast(1.0))
                    .toFloat()
                    .coerceIn(0f, 1f)
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(7.dp)
                .clip(RoundedCornerShape(20.dp)),
            color = warna.aksen,
            trackColor = Warna.surfaceAlt,
        )

        HorizontalDivider(color = Warna.outline)

        BarisInfo("Jam kegiatan", formatJam(hari.jamTerikat))
        BarisInfo("Jam kerja tugas", formatJam(hari.jamTugas))
        BarisInfo("Jam transit", formatJam(hari.jamTransit))

        HorizontalDivider(color = Warna.outline)

        BarisInfo(
            "Jeda antar-acara",
            if (hari.j > 0) "Perlu perhatian" else "Cukup",
        )

        BarisInfo(
            "Waktu istirahat",
            if (hari.m > 0) "Terpotong" else "Terjaga",
        )

        BarisInfo(
            "Tugas jatuh tempo",
            if (hari.q > 0) "Ada tugas tanpa slot" else "Tidak ada masalah",
        )

        TextButton(
            onClick = onBukaRincian,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text("Lihat rincian rumus dan faktor")
        }
    }
}

@Composable
internal fun KartuHariPerhatian(
    hari: List<RincianSkor>,
    onPilih: (LocalDate) -> Unit,
) {
    KartuBeban {
        Text(
            "Hari perlu perhatian",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
        )

        hari.forEach { item ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { onPilih(item.tanggal) }
                    .padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f)) {
                    Text(
                        item.tanggal.panjang(),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium,
                    )

                    Text(
                        "Ketuk untuk melihat rincian hari",
                        style = MaterialTheme.typography.bodySmall,
                        color = Warna.onSurfaceMuted,
                    )
                }

                ChipStatus(item.skor, item.kategori)
            }
        }
    }
}

@Composable
internal fun SheetRincianBaru(
    hari: RincianSkor,
    ui: BebanUiState,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .padding(bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            hari.tanggal.panjangLengkap(),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
        )

        ChipStatus(hari.skor, hari.kategori)

        Text(
            "Skor = min(100, 70R + 10J + 10M + 10Q)",
            style = MaterialTheme.typography.bodySmall,
            color = Warna.onSurfaceMuted,
        )

        HorizontalDivider(color = Warna.outline)

        BarisFaktorBaru(
            "R · Jam terisi",
            "${formatJam(hari.totalJam)} dari ${formatJam(ui.profil.kapasitasJam)} jam kapasitas.",
            EngineConfig.BOBOT_R * hari.r,
        )

        BarisFaktorBaru(
            "J · Jeda kurang",
            "Mengukur jeda antarkegiatan yang lebih pendek dari batas minimum.",
            EngineConfig.BOBOT_J * hari.j,
        )

        BarisFaktorBaru(
            "M · Istirahat terpotong",
            "Mengukur waktu istirahat yang terganggu oleh kegiatan berikutnya.",
            EngineConfig.BOBOT_M * hari.m,
        )

        BarisFaktorBaru(
            "Q · Deadline tanpa slot",
            "Mengukur tugas dengan deadline dekat yang belum memiliki waktu kerja.",
            EngineConfig.BOBOT_Q * hari.q,
        )

        ui.checkin[hari.tanggal]?.let { checkin ->
            val poin = hitungPoin(hari.skor, checkin)

            HorizontalDivider(color = Warna.outline)

            Text(
                "Check-in: ${checkin.label}. Poin hari ini ${poin.nilai}. Skor beban tetap ${hari.skor}.",
                style = MaterialTheme.typography.bodyMedium,
            )
        }
    }
}

@Composable
internal fun BarisFaktorBaru(
    judul: String,
    isi: String,
    kontribusi: Double,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top,
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                judul,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
            )

            Text(
                isi,
                style = MaterialTheme.typography.bodySmall,
                color = Warna.onSurfaceMuted,
            )
        }

        Text(
            "+${kontribusi.roundToInt()}",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
        )
    }
}
