package com.example.smartcalendar.feature.kalender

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.smartcalendar.core.ui.komponen.Ikon
import com.example.smartcalendar.core.ui.komponen.TombolTeks
import com.example.smartcalendar.core.ui.komponen.hariSingkat
import com.example.smartcalendar.core.ui.komponen.ikon
import com.example.smartcalendar.core.ui.komponen.label
import com.example.smartcalendar.core.ui.komponen.panjang
import com.example.smartcalendar.core.ui.komponen.rentangMinggu
import com.example.smartcalendar.core.ui.theme.Bentuk
import com.example.smartcalendar.core.ui.theme.Warna
import com.example.smartcalendar.core.ui.theme.warna
import com.example.smartcalendar.engine.Bentrok
import com.example.smartcalendar.engine.RincianSkor
import com.example.smartcalendar.engine.kategori
import java.time.LocalDate

@Composable
internal fun TabFilter(
    ui: KalenderUiState,
    onPilih: (Filter) -> Unit,
) {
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
                    .clip(CircleShape)
                    .background(
                        if (aktif) Warna.primaryContainer else Warna.surface,
                    )
                    .border(
                        width = 1.dp,
                        color = if (aktif) Warna.primary else Warna.outline,
                        shape = CircleShape,
                    )
                    .clickable(role = Role.Tab) {
                        onPilih(nilai)
                    }
                    .padding(horizontal = 14.dp, vertical = 9.dp),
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
internal fun NavigasiMinggu(
    ui: KalenderUiState,
    onGeser: (Int) -> Unit,
    onHariIni: () -> Unit,
) {
    Row(
        Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            ui.pilihan.dipilih.panjang(),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.weight(1f),
        )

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

    Text(
        rentangMinggu(ui.awal),
        style = MaterialTheme.typography.bodySmall,
        color = Warna.onSurfaceMuted,
    )

    TombolTeks(
        teks = "Hari ini",
        onClick = onHariIni,
        modifier = Modifier.heightIn(min = 36.dp),
    )
}

@Composable
internal fun JalurHari(
    ui: KalenderUiState,
    onPilih: (LocalDate) -> Unit,
) {
    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        (0L..6L).forEach { offset ->
            val tanggal = ui.awal.plusDays(offset)
            val dipilih = tanggal == ui.pilihan.dipilih
            val hariIni = tanggal == ui.hariIni
            val rincian = ui.analisis.hari(tanggal)

            Column(
                modifier = Modifier
                    .weight(1f)
                    .clip(Bentuk.md)
                    .clickable(role = Role.Tab) {
                        onPilih(tanggal)
                    }
                    .padding(vertical = 6.dp)
                    .semantics {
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
                    color = Warna.onSurfaceMuted,
                )

                Box(
                    Modifier
                        .padding(vertical = 5.dp)
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(
                            if (dipilih) Warna.primary else Color.Transparent,
                        )
                        .then(
                            if (hariIni && !dipilih) {
                                Modifier.border(
                                    1.5.dp,
                                    Warna.primary,
                                    CircleShape,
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
                        color = if (dipilih) {
                            Warna.onPrimary
                        } else {
                            Warna.onSurface
                        },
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
internal fun PenandaBeban(
    rincian: RincianSkor,
) {
    val status = rincian.kategori.warna()

    Row(
        Modifier
            .clip(Bentuk.pil)
            .background(status.wadah)
            .padding(horizontal = 5.dp, vertical = 2.dp),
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
