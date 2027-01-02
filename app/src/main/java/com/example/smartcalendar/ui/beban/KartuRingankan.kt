package com.example.smartcalendar.ui.beban

import androidx.compose.foundation.background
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
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.unit.dp
import com.example.smartcalendar.engine.angkaJam
import com.example.smartcalendar.engine.namaHari
import com.example.smartcalendar.ui.komponen.Ikon
import com.example.smartcalendar.ui.komponen.TombolUtama
import com.example.smartcalendar.ui.komponen.hariJamTeks
import com.example.smartcalendar.ui.komponen.tanggal
import com.example.smartcalendar.ui.theme.Bentuk
import com.example.smartcalendar.ui.theme.Warna

/** One move for a heavy day with the scores before and after; nothing moves until the button is pressed. */
@Composable
internal fun KartuRingankan(ui: BebanUiState, onTerima: () -> Unit) {
    val saran = ui.saran
    if (saran == null) {
        Text(
            "Tidak ada yang aman dipindah. Yang tersisa kelas dan kegiatan dengan waktu tetap.",
            style = MaterialTheme.typography.bodyLarge,
            color = Warna.onSurfaceMuted,
            modifier = Modifier.padding(top = 16.dp),
        )
        return
    }
    val zona = ui.profil.zona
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
            "Ringankan ${namaHari(ui.tanggalDipilih)}",
            style = MaterialTheme.typography.titleLarge,
            color = Warna.ink,
        )
        Text(
            "Pindahkan ${saran.acara.judul} ke ${saran.mulai.hariJamTeks(zona)}. " +
                "Jam terpakai ${angkaJam(saran.jamSebelum)} jadi ${angkaJam(saran.jamSesudah)} jam.",
            style = MaterialTheme.typography.bodyLarge,
            color = Warna.ink,
        )
        PerubahanSkor(namaHari(ui.tanggalDipilih), saran.skorSebelum, saran.skorSesudah)
        PerubahanSkor(namaHari(saran.mulai.tanggal(zona)), saran.skorTujuanSebelum, saran.skorTujuanSesudah)
        TombolUtama("Pindahkan", onTerima, Modifier.fillMaxWidth().padding(top = 4.dp))
    }
}

@Composable
private fun PerubahanSkor(hari: String, sebelum: Int, sesudah: Int) {
    Row(
        Modifier.fillMaxWidth().clearAndSetSemantics { contentDescription = "$hari, skor $sebelum jadi $sesudah" },
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(hari, style = MaterialTheme.typography.bodyLarge, color = Warna.ink, modifier = Modifier.weight(1f))
        Text("$sebelum", style = MaterialTheme.typography.headlineMedium, color = Warna.ink)
        Icon(Ikon.PanahKanan, contentDescription = null, tint = Warna.ink, modifier = Modifier.size(20.dp))
        Text("$sesudah", style = MaterialTheme.typography.headlineMedium, color = Warna.ink)
    }
}
