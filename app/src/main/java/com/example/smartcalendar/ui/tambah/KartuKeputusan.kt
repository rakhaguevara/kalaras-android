package com.example.smartcalendar.ui.tambah

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.example.smartcalendar.engine.Alasan
import com.example.smartcalendar.engine.HasilSimulasi
import com.example.smartcalendar.engine.SlotAlternatif
import com.example.smartcalendar.engine.kalimat
import com.example.smartcalendar.engine.kategori
import com.example.smartcalendar.ui.komponen.AngkaUnit
import com.example.smartcalendar.ui.komponen.ChipBeban
import com.example.smartcalendar.ui.komponen.ChipPilih
import com.example.smartcalendar.ui.komponen.HARI_SINGKAT
import com.example.smartcalendar.ui.komponen.Ikon
import com.example.smartcalendar.ui.komponen.JalurHeatmap
import com.example.smartcalendar.ui.komponen.KartuPermukaan
import com.example.smartcalendar.ui.komponen.KeteranganHeatmap
import com.example.smartcalendar.ui.komponen.SelHeatmap
import com.example.smartcalendar.ui.komponen.hariSingkat
import com.example.smartcalendar.ui.komponen.ikon
import com.example.smartcalendar.ui.komponen.label
import com.example.smartcalendar.ui.komponen.rentangJam
import com.example.smartcalendar.ui.komponen.status
import com.example.smartcalendar.ui.komponen.tanggal
import com.example.smartcalendar.ui.theme.Bentuk
import com.example.smartcalendar.ui.theme.Warna
import java.time.ZoneId

/** F7 decision card: decision first, then the numbers and reasons behind it, then options. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun KartuKeputusan(
    ui: TambahUi,
    hasil: HasilSimulasi,
    onPakaiSlot: (SlotAlternatif) -> Unit,
    onKoreksi: (Koreksi) -> Unit,
) {
    val zona = ui.zona
    val st = hasil.keputusan.status()

    // Decision
    Column(
        Modifier.fillMaxWidth().clip(Bentuk.lg).background(st.wadah).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(hasil.keputusan.ikon(), contentDescription = null, tint = st.aksen, modifier = Modifier.size(28.dp))
            Spacer(Modifier.width(10.dp))
            Text(hasil.keputusan.label, style = MaterialTheme.typography.headlineMedium, color = st.teks)
        }
        ui.penjelasan?.let { Text(it.ringkasan, style = MaterialTheme.typography.bodyLarge, color = st.teks) }
        Text(
            "Perkiraan dari mesin aturan, berdasarkan profil kapasitasmu.",
            style = MaterialTheme.typography.bodySmall,
            color = st.teks,
        )
    }
    if (ui.slotDipakai) {
        Text("Slot alternatif dipakai. Ini hasil hitungan barunya.", style = MaterialTheme.typography.bodySmall, color = Warna.onSurfaceMuted)
    }
    if (!ui.penjelasanDariAi) {
        Text(
            "Penjelasan otomatis belum tersedia. Ini hasil hitungannya.",
            style = MaterialTheme.typography.bodySmall,
            color = Warna.onSurfaceMuted,
        )
    }

    // Drafts being tested
    KartuPermukaan(Modifier.fillMaxWidth()) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("Yang dicek", style = MaterialTheme.typography.labelLarge, color = Warna.onSurfaceMuted)
            ui.draf.forEach { d ->
                val hari = d.aturanUlang?.hari?.sorted()?.joinToString(", ") { HARI_SINGKAT.getValue(it) }
                    ?.let { "Setiap $it" }
                    ?: d.mulai.tanggal(zona).hariSingkat()
                Text("${d.judul} · $hari · ${rentangJam(d.mulai, d.selesai, zona)}", style = MaterialTheme.typography.bodyMedium)
            }
        }
    }

    // Weekly score before and after
    KartuPermukaan(Modifier.fillMaxWidth()) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Skor minggu ini", style = MaterialTheme.typography.titleLarge)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Sebelum", style = MaterialTheme.typography.labelSmall, color = Warna.onSurfaceMuted)
                    AngkaUnit("${hasil.sebelum.skor}", "dari 100")
                    ChipBeban(hasil.sebelum.skor, kategori(hasil.sebelum.skor))
                }
                Icon(Ikon.Kanan, contentDescription = "menjadi", tint = Warna.onSurfaceMuted)
                Column(Modifier.weight(1f).padding(start = 12.dp)) {
                    Text("Sesudah", style = MaterialTheme.typography.labelSmall, color = Warna.onSurfaceMuted)
                    AngkaUnit("${hasil.sesudah.skor}", "dari 100")
                    ChipBeban(hasil.sesudah.skor, kategori(hasil.sesudah.skor))
                }
            }
            val hariDraf = hasil.sesudah.acara
                .filter { a -> ui.draf.any { it.id == a.idInduk } }
                .map { it.mulai.tanggal(zona) }
                .toSet()
            Text("Sebelum", style = MaterialTheme.typography.labelLarge)
            JalurHeatmap(hasil.sebelum.harian.map { SelHeatmap(it.tanggal, it.skor) }, tinggi = 64.dp, ringkas = true)
            Text("Sesudah", style = MaterialTheme.typography.labelLarge)
            JalurHeatmap(hasil.sesudah.harian.map { SelHeatmap(it.tanggal, it.skor) }, sorot = hariDraf, tinggi = 64.dp, ringkas = true)
            KeteranganHeatmap()
            if (hariDraf.isNotEmpty()) {
                Text("Bertepi gelap: hari yang terkena kegiatan baru.", style = MaterialTheme.typography.bodySmall, color = Warna.onSurfaceMuted)
            }
        }
    }

    // Reasons, engine numbers only
    val pemicu = hasil.alasan.filter { it !is Alasan.SkorHari && it !is Alasan.SkorMingguan }
    val info = hasil.alasan - pemicu.toSet()
    KartuPermukaan(Modifier.fillMaxWidth()) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Alasan", style = MaterialTheme.typography.titleLarge)
            if (pemicu.isEmpty()) {
                BarisAlasan(Ikon.Aman, Warna.safe, "Tidak ada bentrok dan tidak ada hari yang naik ke overload.")
            }
            pemicu.forEach { a ->
                val (ik, warna) = ikonAlasan(a)
                BarisAlasan(ik, warna, kalimat(a, zona))
            }
            if (info.isNotEmpty()) {
                Text("Perubahan skor", style = MaterialTheme.typography.labelLarge, color = Warna.onSurfaceMuted, modifier = Modifier.padding(top = 4.dp))
                info.forEach { a -> Text(kalimat(a, zona), style = MaterialTheme.typography.bodyMedium, color = Warna.onSurfaceMuted) }
            }
        }
    }

    // Alternative slots
    if (hasil.slotAlternatif.isNotEmpty()) {
        KartuPermukaan(Modifier.fillMaxWidth()) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Opsi lain", style = MaterialTheme.typography.titleLarge)
                val target = hasil.slotAlternatif.first().idKejadian
                val kejadian = hasil.sesudah.acara.firstOrNull { it.id == target }
                Text(
                    kejadian?.let { "Geser ${it.judul} hari ${it.mulai.tanggal(zona).hariSingkat()} ke salah satu slot ini:" }
                        ?: "Geser ke salah satu slot ini:",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Warna.onSurfaceMuted,
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    hasil.slotAlternatif.forEach { s -> ChipPilih(teksSlot(s, zona), false, { onPakaiSlot(s) }, ikon = Ikon.Jam) }
                }
            }
        }
    } else if (hasil.bentrokDraf.isNotEmpty()) {
        Text(
            "Tidak ada slot lain yang muat minggu ini tanpa bentrok.",
            style = MaterialTheme.typography.bodyMedium,
            color = Warna.onSurfaceMuted,
        )
    }

    // Correction (F7): recorded for calibration, does not change this result
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Hasil ini terasa…", style = MaterialTheme.typography.labelLarge, color = Warna.onSurfaceMuted)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ChipPilih("Terlalu ketat", ui.koreksi == Koreksi.TERLALU_KETAT, { onKoreksi(Koreksi.TERLALU_KETAT) })
            ChipPilih("Terlalu longgar", ui.koreksi == Koreksi.TERLALU_LONGGAR, { onKoreksi(Koreksi.TERLALU_LONGGAR) })
        }
        if (ui.koreksi != null) {
            Text("Terima kasih. Masukanmu dicatat untuk kalibrasi.", style = MaterialTheme.typography.bodySmall, color = Warna.onSurfaceMuted)
        }
    }
    Spacer(Modifier.height(8.dp))
}

@Composable
private fun BarisAlasan(ikon: ImageVector, warna: androidx.compose.ui.graphics.Color, teks: String) {
    Row {
        Icon(ikon, contentDescription = null, tint = warna, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(10.dp))
        Text(teks, style = MaterialTheme.typography.bodyMedium)
    }
}

private fun ikonAlasan(a: Alasan): Pair<ImageVector, androidx.compose.ui.graphics.Color> = when (a) {
    is Alasan.BentrokKeras, is Alasan.HariBaruOverload, is Alasan.MingguMenjadiRawan -> Ikon.Seru to Warna.alert
    else -> Ikon.Segitiga to Warna.caution
}

private fun teksSlot(s: SlotAlternatif, zona: ZoneId): String {
    val k = kategori(s.skorHari)
    return "${s.mulai.tanggal(zona).hariSingkat()} ${rentangJam(s.mulai, s.selesai, zona)} · ${s.skorHari} ${k.label}"
}
