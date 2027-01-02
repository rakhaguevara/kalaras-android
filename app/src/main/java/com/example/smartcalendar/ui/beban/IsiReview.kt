package com.example.smartcalendar.ui.beban

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.Checkbox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.smartcalendar.R
import com.example.smartcalendar.engine.Acara
import com.example.smartcalendar.engine.angkaJam
import com.example.smartcalendar.engine.awalMinggu
import com.example.smartcalendar.ui.komponen.Laras
import com.example.smartcalendar.ui.komponen.LatarLanskap
import com.example.smartcalendar.ui.komponen.Pemandangan
import com.example.smartcalendar.ui.komponen.RUANG_PEMANDANGAN
import com.example.smartcalendar.ui.komponen.TombolTeks
import com.example.smartcalendar.ui.komponen.TombolUtama
import com.example.smartcalendar.ui.komponen.hariSingkat
import com.example.smartcalendar.ui.komponen.panjang
import com.example.smartcalendar.ui.komponen.rentangJam
import com.example.smartcalendar.ui.komponen.rentangMingguTanpaTahun
import com.example.smartcalendar.ui.komponen.tanggal
import com.example.smartcalendar.ui.theme.Bentuk
import com.example.smartcalendar.ui.theme.Warna
import java.time.ZoneId

/** Plan against reality for a week that is over: the user unticks what did not happen. */
@Composable
internal fun IsiReview(ui: BebanUiState, onEvent: (BebanEvent) -> Unit, kepala: @Composable () -> Unit) {
    val review = ui.review
    val bisaMaju = review.analisis.awal.plusWeeks(1).isBefore(awalMinggu(ui.hariIni))
    LatarLanskap(Pemandangan.BUNGA, Modifier.fillMaxWidth()) {
        Column(Modifier.padding(bottom = RUANG_PEMANDANGAN)) {
            kepala()
            PindahMinggu(
                rentangMingguTanpaTahun(review.analisis.awal),
                onSebelumnya = { onEvent(BebanEvent.GeserReview(-1)) },
                onBerikutnya = if (bisaMaju) ({ onEvent(BebanEvent.GeserReview(1)) }) else null,
            )
            HasilReview(review)
        }
    }
    if (review.acara.isEmpty()) return
    Column(Modifier.padding(horizontal = 16.dp)) {
        review.usulKapasitas?.let { KartuUsulan(it, ui.profil.kapasitasJam, onEvent) }
        JudulBeban("Mana yang jadi?")
        review.acara.forEach { acara ->
            BarisRealisasi(acara, ui.profil.zona, terlaksana = acara.id !in review.batal) {
                onEvent(BebanEvent.TandaiTerlaksana(acara.id, it))
            }
        }
        RingkasanReview(ui)
    }
}

@Composable
private fun HasilReview(review: ReviewMinggu) {
    Column(Modifier.padding(horizontal = 16.dp)) {
        if (review.acara.isEmpty()) {
            Text(
                "Tidak ada kegiatan di minggu itu.",
                style = MaterialTheme.typography.titleMedium,
                color = Warna.ink,
                modifier = Modifier.padding(vertical = 24.dp),
            )
            return@Column
        }
        Text("${review.realisasi.persen}%", style = MaterialTheme.typography.displayLarge, color = Warna.ink)
        Text(
            "${review.realisasi.terlaksana} dari ${review.realisasi.jumlah} kegiatan terlaksana, " +
                "${angkaJam(review.realisasi.jamTerlaksana)} dari ${angkaJam(review.realisasi.jamRencana)} jam.",
            style = MaterialTheme.typography.titleMedium,
            color = Warna.ink,
        )
    }
}

@Composable
private fun KartuUsulan(usul: Double, kapasitas: Double, onEvent: (BebanEvent) -> Unit) {
    Column(
        Modifier
            .padding(top = 16.dp)
            .fillMaxWidth()
            .clip(Bentuk.lg)
            .background(Warna.langit)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            "Coba batas ${angkaJam(usul)} jam per hari?",
            style = MaterialTheme.typography.titleLarge,
            color = Warna.ink,
        )
        Text(
            "Kurang dari 80% rencana minggu itu terlaksana. Batas yang lebih rendah memberi peringatan lebih awal.",
            style = MaterialTheme.typography.bodyLarge,
            color = Warna.ink,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            TombolUtama("Pakai ${angkaJam(usul)} jam", { onEvent(BebanEvent.JawabUsulan(terima = true)) })
            TombolTeks(
                "Tetap ${angkaJam(kapasitas)} jam",
                { onEvent(BebanEvent.JawabUsulan(terima = false)) },
                warna = Warna.onPrimaryContainer,
            )
        }
    }
}

@Composable
private fun BarisRealisasi(acara: Acara, zona: ZoneId, terlaksana: Boolean, onUbah: (Boolean) -> Unit) {
    HorizontalDivider(color = Warna.outline)
    Row(
        Modifier
            .fillMaxWidth()
            .heightIn(min = 60.dp)
            .toggleable(terlaksana, role = Role.Checkbox, onValueChange = onUbah)
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Checkbox(terlaksana, onCheckedChange = null)
        Column(Modifier.weight(1f)) {
            Text(
                acara.judul,
                style = MaterialTheme.typography.titleMedium,
                color = if (terlaksana) Warna.onSurface else Warna.onSurfaceMuted,
                textDecoration = if (terlaksana) null else TextDecoration.LineThrough,
            )
            Text(
                "${acara.mulai.tanggal(zona).panjang()}, ${rentangJam(acara.mulai, acara.selesai, zona)}",
                style = MaterialTheme.typography.bodyMedium,
                color = Warna.onSurfaceMuted,
            )
        }
        Text(
            if (terlaksana) "Jadi" else "Batal",
            style = MaterialTheme.typography.bodyMedium,
            color = Warna.onSurfaceMuted,
            // The checkbox already tells a screen reader.
            modifier = Modifier.clearAndSetSemantics { },
        )
    }
}

@Composable
private fun RingkasanReview(ui: BebanUiState) {
    val review = ui.review
    val harian = review.analisis.harian
    val seimbang = review.malamTerpotong == 0 && harian.none { it.totalJam > ui.profil.kapasitasJam }
    JudulBeban("Ringkasan")
    // A medal only for a week that stayed within the limit and kept its sleep.
    if (seimbang) Laras(R.drawable.laras_medali, Modifier.fillMaxWidth().height(150.dp))
    BarisLabelNilai(
        "Jam terpakai per hari",
        "rata-rata ${angkaJam(harian.sumOf { it.totalJam } / harian.size)} dari ${angkaJam(ui.profil.kapasitasJam)}",
    )
    BarisLabelNilai("Hari melewati kapasitas", "${harian.count { it.totalJam > ui.profil.kapasitasJam }}")
    BarisLabelNilai("Malam dengan tidur terpotong", "${review.malamTerpotong}")
    BarisLabelNilai(
        "Hari padat minggu ini",
        review.hariBeratBerikutnya.joinToString { it.tanggal.hariSingkat() }.ifEmpty { "tidak ada" },
    )
}
