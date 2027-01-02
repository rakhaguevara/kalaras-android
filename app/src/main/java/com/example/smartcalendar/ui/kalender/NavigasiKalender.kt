package com.example.smartcalendar.ui.kalender

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.smartcalendar.engine.Bentrok
import com.example.smartcalendar.engine.RincianSkor
import com.example.smartcalendar.engine.kategori
import com.example.smartcalendar.ui.komponen.Ikon
import com.example.smartcalendar.ui.komponen.TombolTeks
import com.example.smartcalendar.ui.komponen.hariSingkat
import com.example.smartcalendar.ui.komponen.ikon
import com.example.smartcalendar.ui.komponen.label
import com.example.smartcalendar.ui.komponen.panjang
import com.example.smartcalendar.ui.komponen.rentangMinggu
import com.example.smartcalendar.ui.komponen.timbulBulat
import com.example.smartcalendar.ui.theme.Bentuk
import com.example.smartcalendar.ui.theme.Warna
import com.example.smartcalendar.ui.theme.warna
import java.time.LocalDate

@Composable
internal fun TabFilter(ui: KalenderUiState, onPilih: (Filter) -> Unit) {
    val filter = listOf(
        Filter.SEMUA to "Semua",
        Filter.BENTROK to "Bentrok",
        Filter.PADAT to "Padat",
        Filter.DRAF to "Draf",
    )

    Row(
        Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        filter.forEach { (nilai, labelFilter) ->
            val aktif = ui.pilihan.filter == nilai

            val jumlah = when (nilai) {
                Filter.SEMUA -> ui.kejadian.size

                Filter.BENTROK -> ui.kejadian.count {
                    it.id in ui.bentrokPer
                }

                Filter.PADAT -> ui.hariPadat

                Filter.DRAF -> ui.jumlahDraf
            }

            Row(
                modifier = Modifier
                    .clip(Bentuk.md)
                    .background(
                        if (aktif) Warna.primaryContainer else Warna.surface,
                    )
                    .border(
                        width = 1.dp,
                        color = if (aktif) Warna.primary else Warna.outline,
                        shape = Bentuk.md,
                    )
                    .clickable(role = Role.Tab) {
                        onPilih(nilai)
                    }
                    .heightIn(min = 48.dp)
                    .padding(horizontal = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    labelFilter,
                    style = MaterialTheme.typography.labelLarge,
                    color = if (aktif) {
                        Warna.onPrimaryContainer
                    } else {
                        Warna.onSurfaceMuted
                    },
                )

                Text(
                    "$jumlah",
                    style = MaterialTheme.typography.labelMedium,
                    color = if (aktif) {
                        Warna.primary
                    } else {
                        Warna.onSurfaceMuted
                    },
                )
            }
        }
    }
}

@Composable
internal fun NavigasiMinggu(ui: KalenderUiState, onGeser: (Int) -> Unit, onHariIni: () -> Unit) {
    Row(
        Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(ui.pilihan.dipilih.panjang(), style = MaterialTheme.typography.titleLarge)

            Text(
                rentangMinggu(ui.awal),
                style = MaterialTheme.typography.bodySmall,
                color = Warna.onJadwalMuted,
            )
        }

        TombolTeks("Hari ini", onHariIni, warna = Warna.onJadwalMuted)

        IconButton(onClick = { onGeser(-1) }) {
            Icon(
                Ikon.Kiri,
                contentDescription = "Minggu sebelumnya",
            )
        }

        IconButton(onClick = { onGeser(1) }) {
            Icon(
                Ikon.Kanan,
                contentDescription = "Minggu berikutnya",
            )
        }
    }
}

@Composable
internal fun JalurHari(ui: KalenderUiState, onPilih: (LocalDate) -> Unit) {
    Row(
        Modifier.fillMaxWidth().padding(bottom = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        (0L..6L).forEach { offset ->
            val tanggal = ui.awal.plusDays(offset)
            val dipilih = tanggal == ui.pilihan.dipilih
            val hariIni = tanggal == ui.hariIni
            val rincian = ui.analisis.hari(tanggal)

            Column(
                modifier = Modifier
                    .weight(1f)
                    .timbulBulat(if (dipilih) Warna.primaryContainer else Warna.surface, 8.dp)
                    .clip(Bentuk.sm)
                    .background(if (dipilih) Warna.primaryContainer else Warna.surface)
                    .clickable(role = Role.Tab) {
                        onPilih(tanggal)
                    }
                    .padding(top = 8.dp)
                    .semantics {
                        selected = dipilih
                        contentDescription = buildString {
                            append(tanggal.panjang())
                            rincian?.let {
                                append(", skor ${it.skor} ${it.kategori.label}")
                            }
                        }
                    },
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    tanggal.hariSingkat(),
                    style = MaterialTheme.typography.labelSmall,
                    color = if (dipilih) Warna.onPrimaryContainer else Warna.onSurfaceMuted,
                )

                Box(
                    Modifier
                        .padding(vertical = 5.dp)
                        .size(34.dp)
                        .then(
                            if (hariIni) {
                                Modifier.border(
                                    1.5.dp,
                                    Warna.primary,
                                    Bentuk.xs,
                                )
                            } else {
                                Modifier
                            },
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        "${tanggal.dayOfMonth}",
                        style = MaterialTheme.typography.labelLarge,
                        color = Warna.onSurface,
                    )
                }

                rincian?.let {
                    PenandaBeban(it)
                }
            }
        }
    }
}

@Composable
internal fun PenandaBeban(rincian: RincianSkor) {
    val status = rincian.kategori.warna()

    // Full width: the tile's own corners round it.
    Row(
        Modifier
            .fillMaxWidth()
            .background(status.wadah)
            .padding(vertical = 5.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = rincian.kategori.ikon(),
            contentDescription = null,
            tint = status.aksen,
            modifier = Modifier.size(11.dp),
        )

        Spacer(Modifier.width(3.dp))

        Text(
            "${rincian.skor}",
            style = MaterialTheme.typography.labelSmall,
            color = status.teks,
        )
    }
}
