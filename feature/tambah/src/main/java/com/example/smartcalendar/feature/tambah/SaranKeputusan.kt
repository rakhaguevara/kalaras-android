package com.example.smartcalendar.feature.tambah

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.smartcalendar.core.ui.komponen.ChipPilih
import com.example.smartcalendar.core.ui.komponen.Ikon
import com.example.smartcalendar.core.ui.komponen.KartuPermukaan
import com.example.smartcalendar.core.ui.komponen.hariSingkat
import com.example.smartcalendar.core.ui.komponen.label
import com.example.smartcalendar.core.ui.komponen.rentangJam
import com.example.smartcalendar.core.ui.komponen.tanggal
import com.example.smartcalendar.core.ui.theme.Bentuk
import com.example.smartcalendar.core.ui.theme.Warna
import com.example.smartcalendar.engine.HasilSimulasi
import com.example.smartcalendar.engine.Penjelasan
import com.example.smartcalendar.engine.SlotAlternatif
import com.example.smartcalendar.engine.kategori
import java.time.ZoneId

@Composable
internal fun KartuPenjelasan(penjelasan: Penjelasan) {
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

@Composable
internal fun DaftarSlot(hasil: HasilSimulasi, zona: ZoneId, onPakaiSlot: (SlotAlternatif) -> Unit) {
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
}

@Composable
internal fun KartuUmpanBalik(koreksi: Koreksi?, onKoreksi: (Koreksi) -> Unit) {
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
                terpilih = koreksi == Koreksi.TERLALU_KETAT,
                onClick = {
                    onKoreksi(Koreksi.TERLALU_KETAT)
                },
                modifier = Modifier.weight(1f),
            )

            ChipPilih(
                teks = "👍 Terlalu longgar",
                terpilih = koreksi == Koreksi.TERLALU_LONGGAR,
                onClick = {
                    onKoreksi(Koreksi.TERLALU_LONGGAR)
                },
                modifier = Modifier.weight(1f),
            )
        }

        if (koreksi != null) {
            Text(
                "Terima kasih. Masukanmu dicatat untuk kalibrasi.",
                modifier = Modifier.padding(top = 8.dp),
                style = MaterialTheme.typography.bodySmall,
                color = Warna.onSurfaceMuted,
            )
        }
    }
}
