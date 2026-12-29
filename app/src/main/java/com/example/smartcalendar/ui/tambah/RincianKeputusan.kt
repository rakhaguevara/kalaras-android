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
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.smartcalendar.core.ui.komponen.ChipBeban
import com.example.smartcalendar.core.ui.komponen.Ikon
import com.example.smartcalendar.core.ui.komponen.KartuPermukaan
import com.example.smartcalendar.core.ui.komponen.arsir
import com.example.smartcalendar.core.ui.komponen.hariSingkat
import com.example.smartcalendar.core.ui.komponen.ikon
import com.example.smartcalendar.core.ui.komponen.label
import com.example.smartcalendar.core.ui.komponen.tanggal
import com.example.smartcalendar.core.ui.theme.Bentuk
import com.example.smartcalendar.core.ui.theme.Warna
import com.example.smartcalendar.engine.Alasan
import com.example.smartcalendar.engine.HasilSimulasi
import com.example.smartcalendar.engine.KategoriBeban
import com.example.smartcalendar.engine.kalimat
import com.example.smartcalendar.engine.kategori
import java.time.ZoneId

/** Weekly score before and after the draft, and every day that changes. */
@Composable
internal fun KartuPerbandingan(hasil: HasilSimulasi) {
    val sebelumPerHari = hasil.sebelum.harian.associateBy { it.tanggal }
    val perubahanHari = hasil.sesudah.harian.filter { sebelumPerHari[it.tanggal]?.skor != it.skor }

    KartuPermukaan(
        modifier = Modifier.fillMaxWidth(),
        padding = 20.dp,
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                "Perbandingan sebelum dan sesudah (mesin aturan)",
                style = MaterialTheme.typography.titleMedium,
            )

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                RingkasanSkor(
                    judul = "Sebelum",
                    skor = hasil.sebelum.skor,
                    modifier = Modifier.weight(1f),
                )

                RingkasanSkor(
                    judul = "Sesudah draf",
                    skor = hasil.sesudah.skor,
                    skorSebelum = hasil.sebelum.skor,
                    modifier = Modifier.weight(1f),
                )
            }

            HorizontalDivider(color = Warna.outline)

            perubahanHari.forEach { sesudah ->
                val sebelumnya =
                    sebelumPerHari[sesudah.tanggal] ?: return@forEach

                val overload =
                    sesudah.kategori == KategoriBeban.OVERLOAD

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(Bentuk.md)
                        .background(
                            if (overload) Warna.alertContainer
                            else Warna.surfaceAlt,
                        )
                        .then(
                            if (overload) {
                                Modifier.arsir(
                                    Warna.alert.copy(alpha = 0.22f),
                                )
                            } else {
                                Modifier
                            },
                        )
                        .padding(
                            horizontal = 12.dp,
                            vertical = 10.dp,
                        ),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        sesudah.tanggal.hariSingkat(),
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.bodyMedium,
                        color = Warna.ink,
                    )

                    Text(
                        "${sebelumnya.skor} (${kategori(sebelumnya.skor).label})",
                        style = MaterialTheme.typography.bodySmall,
                        color = Warna.onSurfaceMuted,
                    )

                    Text(
                        "→",
                        color = Warna.onSurfaceMuted,
                    )

                    Text(
                        "${sesudah.skor} (${kategori(sesudah.skor).label})",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = Warna.ink,
                    )
                }
            }
        }
    }
}

/** The engine's reasons, in words. */
@Composable
internal fun KartuAlasan(hasil: HasilSimulasi, zona: ZoneId) {
    KartuPermukaan(
        modifier = Modifier.fillMaxWidth(),
        padding = 16.dp,
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                "Alasan berbasis angka",
                style = MaterialTheme.typography.titleMedium,
                color = Warna.onSurfaceMuted,
            )

            if (hasil.alasan.isEmpty()) {
                BarisAlasan(
                    Ikon.Aman,
                    Warna.safe,
                    "Tidak ada bentrok atau kenaikan beban yang perlu diperhatikan.",
                )
            } else {
                hasil.alasan.forEach { alasan ->
                    val (ikon, warna) = ikonAlasan(alasan)

                    BarisAlasan(
                        ikon,
                        warna,
                        kalimat(alasan, zona),
                    )
                }
            }
        }
    }
}

@Composable
private fun RingkasanSkor(
    judul: String,
    skor: Int,
    skorSebelum: Int? = null,
    modifier: Modifier = Modifier,
) {
    KartuPermukaan(
        modifier = modifier,
        padding = 18.dp,
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                judul,
                style = MaterialTheme.typography.bodyLarge,
                color = Warna.onSurfaceMuted,
            )

            Text(
                "$skor",
                style = MaterialTheme.typography.displayMedium,
                color = Warna.ink,
            )

            if (skorSebelum != null) {
                val perubahan = skor - skorSebelum

                Text(
                    "${if (perubahan >= 0) "+" else ""}$perubahan poin vs sebelumnya",
                    style = MaterialTheme.typography.bodySmall,
                    color = Warna.onSurfaceMuted,
                )
            }

            ChipBeban(skor, kategori(skor))
        }
    }
}

@Composable
private fun BarisAlasan(
    ikon: ImageVector,
    warna: androidx.compose.ui.graphics.Color,
    teks: String,
) {
    Row {
        Icon(
            ikon,
            contentDescription = null,
            tint = warna,
            modifier = Modifier.size(20.dp),
        )

        Spacer(Modifier.width(10.dp))

        Text(
            teks,
            style = MaterialTheme.typography.bodyMedium,
        )
    }
}

private fun ikonAlasan(
    a: Alasan,
): Pair<ImageVector, androidx.compose.ui.graphics.Color> = when (a) {
    is Alasan.BentrokKeras,
    is Alasan.HariBaruOverload,
    is Alasan.MingguMenjadiRawan -> Ikon.Seru to Warna.alert

    else -> Ikon.Segitiga to Warna.caution
}
