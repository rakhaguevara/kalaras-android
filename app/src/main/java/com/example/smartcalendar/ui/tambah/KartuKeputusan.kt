
package com.example.smartcalendar.ui.tambah

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import com.example.smartcalendar.engine.Alasan
import com.example.smartcalendar.engine.HasilSimulasi
import com.example.smartcalendar.engine.KategoriBeban
import com.example.smartcalendar.engine.SlotAlternatif
import com.example.smartcalendar.engine.kalimat
import com.example.smartcalendar.engine.kategori
import com.example.smartcalendar.ui.komponen.ChipBeban
import com.example.smartcalendar.ui.komponen.ChipPilih
import com.example.smartcalendar.ui.komponen.Ikon
import com.example.smartcalendar.ui.komponen.KartuPermukaan
import com.example.smartcalendar.ui.komponen.arsir
import com.example.smartcalendar.ui.komponen.hariSingkat
import com.example.smartcalendar.ui.komponen.ikon
import com.example.smartcalendar.ui.komponen.label
import com.example.smartcalendar.ui.komponen.rentangJam
import com.example.smartcalendar.ui.komponen.status
import com.example.smartcalendar.ui.komponen.tanggal
import com.example.smartcalendar.ui.theme.Bentuk
import com.example.smartcalendar.ui.theme.Warna

@Composable
fun KartuKeputusan(
    ui: TambahUi,
    hasil: HasilSimulasi,
    onPakaiSlot: (SlotAlternatif) -> Unit,
    onKoreksi: (Koreksi) -> Unit,
) {
    val zona = ui.zona
    val status = hasil.keputusan.status()
    val sebelumPerHari = hasil.sebelum.harian.associateBy { it.tanggal }

    val perubahanHari = hasil.sesudah.harian.filter { sesudah ->
        sebelumPerHari[sesudah.tanggal]?.skor != sesudah.skor
    }

    Column(verticalArrangement = Arrangement.spacedBy(18.dp)) {

        // Label simulasi
        Text(
            "Simulasi draf · kalender asli belum berubah",
            modifier = Modifier.padding(start = 20.dp),
            style = MaterialTheme.typography.titleMedium,
            color = Warna.onSurfaceMuted,
        )

        // Kartu keputusan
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

            ui.penjelasan?.ringkasan?.let {
                Text(
                    it,
                    style = MaterialTheme.typography.bodyLarge,
                    color = status.teks,
                )
            }
        }

        // Perbandingan skor minggu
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

        // Alasan berbasis hasil mesin aturan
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

        // Penjelasan AI
        ui.penjelasan?.let { penjelasan ->
            Column(
                Modifier
                    .fillMaxWidth()
                    .clip(Bentuk.lg)
                    .background(Warna.aiContainer)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    "Penjelasan AI",
                    modifier = Modifier
                        .clip(Bentuk.pil)
                        .background(Warna.surface.copy(alpha = 0.75f))
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    style = MaterialTheme.typography.labelLarge,
                    color = Warna.onAiContainer,
                )

                Text(
                    penjelasan.ringkasan,
                    style = MaterialTheme.typography.bodyLarge,
                    color = Warna.onAiContainer,
                )

                penjelasan.langkahSaran.forEach { saran ->
                    Text(
                        "Saran: $saran",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Warna.onAiContainer,
                    )
                }
            }
        }

        // Slot alternatif
        if (hasil.slotAlternatif.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    "Slot alternatif lebih lega",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                )

                hasil.slotAlternatif.forEach { slot ->
                    val acaraAsal = hasil.sesudah.acara.firstOrNull {
                        it.id == slot.idKejadian
                    }

                    val tanggalBaru = slot.mulai.tanggal(zona)
                    val nomorMinggu = tanggalBaru.get(
                        java.time.temporal.WeekFields.ISO.weekOfWeekBasedYear(),
                    )

                    val judul = buildString {
                        append("Geser ")
                        append(
                            acaraAsal?.mulai?.tanggal(zona)?.hariSingkat()
                                ?: "kegiatan",
                        )
                        append(" ke ")
                        append(tanggalBaru.hariSingkat())
                        append(" ")
                        append(rentangJam(slot.mulai, slot.selesai, zona))
                    }

                    val keterangan =
                        "${tanggalBaru.hariSingkat()} menjadi ${slot.skorHari} " +
                                "(${kategori(slot.skorHari).label}) · minggu $nomorMinggu"

                    KartuPermukaan(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onPakaiSlot(slot) },
                        padding = 12.dp,
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.Top,
                        ) {
                            Icon(
                                Ikon.Jam,
                                contentDescription = null,
                                tint = Warna.onSurfaceMuted,
                                modifier = Modifier
                                    .padding(top = 2.dp)
                                    .size(20.dp),
                            )

                            Column(
                                verticalArrangement = Arrangement.spacedBy(3.dp),
                            ) {
                                Text(
                                    judul,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = Warna.ink,
                                )

                                Text(
                                    keterangan,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Warna.onSurfaceMuted,
                                )
                            }
                        }
                    }
                }
            }
        }

        // Umpan balik
        KartuPermukaan(
            modifier = Modifier.fillMaxWidth(),
            padding = 12.dp,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    "Apakah estimasi ini terasa pas?",
                    modifier = Modifier.weight(0.8f),
                    style = MaterialTheme.typography.bodyMedium,
                    color = Warna.onSurfaceMuted,
                )

                ChipPilih(
                    teks = "👎 Terlalu ketat",
                    terpilih = ui.koreksi == Koreksi.TERLALU_KETAT,
                    onClick = {
                        onKoreksi(Koreksi.TERLALU_KETAT)
                    },
                    modifier = Modifier.weight(1f),
                )

                ChipPilih(
                    teks = "👍 Terlalu longgar",
                    terpilih = ui.koreksi == Koreksi.TERLALU_LONGGAR,
                    onClick = {
                        onKoreksi(Koreksi.TERLALU_LONGGAR)
                    },
                    modifier = Modifier.weight(1f),
                )
            }

            if (ui.koreksi != null) {
                Text(
                    "Terima kasih. Masukanmu dicatat untuk kalibrasi.",
                    modifier = Modifier.padding(top = 8.dp),
                    style = MaterialTheme.typography.bodySmall,
                    color = Warna.onSurfaceMuted,
                )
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
