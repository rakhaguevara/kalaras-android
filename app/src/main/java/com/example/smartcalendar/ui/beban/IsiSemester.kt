package com.example.smartcalendar.ui.beban

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.example.smartcalendar.engine.AnalisisMinggu
import com.example.smartcalendar.engine.KategoriBeban
import com.example.smartcalendar.engine.kategori
import com.example.smartcalendar.ui.komponen.Ikon
import com.example.smartcalendar.ui.komponen.Lanskap
import com.example.smartcalendar.ui.komponen.LatarLanskap
import com.example.smartcalendar.ui.komponen.Pemandangan
import com.example.smartcalendar.ui.komponen.PenghuniLanskap
import com.example.smartcalendar.ui.komponen.RUANG_PEMANDANGAN
import com.example.smartcalendar.ui.komponen.Teras
import com.example.smartcalendar.ui.komponen.TombolSekunder
import com.example.smartcalendar.ui.komponen.label
import com.example.smartcalendar.ui.komponen.rentangMingguTanpaTahun
import com.example.smartcalendar.ui.komponen.suasana
import com.example.smartcalendar.ui.theme.Warna

private const val PEKAN_DIJAGA = 3

/** Sixteen weeks as land; weeks that have not happened yet are marked as estimates. */
@Composable
internal fun IsiSemester(ui: BebanUiState, onEvent: (BebanEvent) -> Unit, kepala: @Composable () -> Unit) {
    val dipilih = ui.semester.indexOfFirst { it.awal == ui.mingguSemester }
    if (dipilih < 0) {
        LatarLanskap(Pemandangan.RINJANI, Modifier.fillMaxWidth()) {
            Column {
                kepala()
                Text(
                    "Peta muncul setelah ada kegiatan di kalender.",
                    style = MaterialTheme.typography.titleMedium,
                    color = Warna.ink,
                    modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = RUANG_PEMANDANGAN),
                )
            }
        }
        return
    }
    val minggu = ui.semester[dipilih]
    Lanskap(
        Pemandangan.RINJANI,
        teras = ui.semester.mapIndexed { urutan, isi ->
            Teras(
                nilai = isi.skor.toDouble(),
                tepi = kategori(isi.skor),
                hari = null,
                angka = "${urutan + 1}",
                keterangan = "Minggu ${urutan + 1}, ${keteranganMinggu(isi, ui)}",
                tampilNilai = false,
            )
        },
        dipilih = dipilih,
        batas = BATAS_OVERLOAD,
        maksimum = SKOR_PENUH,
        tinggi = 230.dp,
        penghuni = ui.pet?.let {
            PenghuniLanskap(kategori(minggu.skor).suasana(), "Laras di minggu ${dipilih + 1}. Buka minggu ini") {
                onEvent(BebanEvent.BukaMinggu(minggu.awal))
            }
        },
        onPilih = { onEvent(BebanEvent.PilihMinggu(ui.semester[it].awal)) },
    ) {
        kepala()
        Column(Modifier.padding(horizontal = 16.dp).padding(top = 12.dp)) {
            Text("Minggu ${dipilih + 1}", style = MaterialTheme.typography.displayMedium, color = Warna.ink)
            Text(
                keteranganMinggu(minggu, ui).replaceFirstChar { it.uppercase() } + ".",
                style = MaterialTheme.typography.titleMedium,
                color = Warna.ink,
                modifier = Modifier.padding(top = 4.dp),
            )
        }
    }
    Column(Modifier.padding(horizontal = 16.dp).padding(top = 16.dp)) {
        TombolSekunder(
            "Lihat harian minggu ${dipilih + 1}",
            { onEvent(BebanEvent.BukaMinggu(minggu.awal)) },
            Modifier.fillMaxWidth(),
        )
        val dijaga = ui.semester.withIndex()
            .filter { kategori(it.value.skor) != KategoriBeban.RINGAN }
            .sortedByDescending { it.value.skor }
            .take(PEKAN_DIJAGA)
        if (dijaga.isEmpty()) return@Column
        Text(
            "Minggu yang perlu dijaga",
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.padding(top = 28.dp, bottom = 12.dp),
        )
        dijaga.forEach { (urutan, isi) ->
            BarisMinggu(urutan + 1, isi, ui) { onEvent(BebanEvent.PilihMinggu(isi.awal)) }
        }
    }
}

private fun keteranganMinggu(minggu: AnalisisMinggu, ui: BebanUiState): String {
    val waktu = when {
        minggu.hari(ui.hariIni) != null -> "minggu ini"
        minggu.awal.isAfter(ui.hariIni) -> "perkiraan"
        else -> "sudah lewat"
    }
    return "${rentangMingguTanpaTahun(minggu.awal)}, $waktu. " +
        "${kategori(minggu.skor).label}, skor ${minggu.skor} dari 100"
}

@Composable
private fun BarisMinggu(nomor: Int, minggu: AnalisisMinggu, ui: BebanUiState, onPilih: () -> Unit) {
    HorizontalDivider(color = Warna.outline)
    Row(
        Modifier
            .fillMaxWidth()
            .clickable(role = Role.Button, onClick = onPilih)
            .heightIn(min = 64.dp)
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            "${minggu.skor}",
            style = MaterialTheme.typography.displaySmall,
            modifier = Modifier.widthIn(min = 44.dp),
        )
        Column(Modifier.weight(1f)) {
            Text("Minggu $nomor", style = MaterialTheme.typography.titleMedium)
            Text(
                "${kategori(minggu.skor).label}, ${rentangMingguTanpaTahun(minggu.awal)}" +
                    if (minggu.awal.isAfter(ui.hariIni)) ", perkiraan" else "",
                style = MaterialTheme.typography.bodyMedium,
                color = Warna.onSurfaceMuted,
            )
        }
        Icon(Ikon.Kanan, contentDescription = null, tint = Warna.outlineStrong, modifier = Modifier.size(20.dp))
    }
}
