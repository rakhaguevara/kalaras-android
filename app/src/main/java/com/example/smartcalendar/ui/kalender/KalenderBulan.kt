package com.example.smartcalendar.ui.kalender

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.smartcalendar.ui.komponen.KartuPermukaan
import com.example.smartcalendar.ui.komponen.bulanTahun
import com.example.smartcalendar.ui.komponen.timbulBulat
import com.example.smartcalendar.ui.theme.Bentuk
import com.example.smartcalendar.ui.theme.Warna
import java.time.LocalDate

private val namaHari = listOf("Sen", "Sel", "Rab", "Kam", "Jum", "Sab", "Min")

@Composable
internal fun KalenderBulan(
    tanggal: LocalDate,
    hariIni: LocalDate,
    hariBerAcara: Set<LocalDate>,
    onPilihTanggal: (LocalDate) -> Unit,
    onGeserBulan: (Int) -> Unit,
) {
    val bulan = tanggal.withDayOfMonth(1)

    val awalGrid = bulan.minusDays(
        (bulan.dayOfWeek.value - 1).toLong(),
    )

    val hariTerakhir = bulan.withDayOfMonth(
        bulan.lengthOfMonth(),
    )

    val akhirGrid = hariTerakhir.plusDays(
        (7 - hariTerakhir.dayOfWeek.value).toLong(),
    )

    val semuaTanggal = generateSequence(awalGrid) { hari ->
        if (hari < akhirGrid) hari.plusDays(1) else null
    }.toList()

    KartuPermukaan(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        padding = 16.dp,
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            KepalaBulan(bulan.bulanTahun())

            BarisNamaHari()

            semuaTanggal.chunked(7).forEachIndexed { indeksPekan, pekan ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(62.dp),
                ) {
                    pekan.forEach { hari ->
                        val bulanIni =
                            hari.month == bulan.month &&
                                hari.year == bulan.year

                        val dipilih = hari == tanggal
                        val hariIniAktif = hari == hariIni
                        val adaAcara = hari in hariBerAcara

                        SelTanggal(
                            hari = hari,
                            bulanIni = bulanIni,
                            dipilih = dipilih,
                            hariIniAktif = hariIniAktif,
                            adaAcara = adaAcara,
                            barisPertama = indeksPekan == 0,
                            onPilih = { onPilihTanggal(hari) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun KepalaBulan(namaBulan: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            namaBulan,
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = Warna.ink,
        )

        Text(
            "Minggu dimulai Senin",
            style = MaterialTheme.typography.bodySmall,
            color = Warna.onSurfaceMuted,
        )
    }
}

@Composable
private fun BarisNamaHari() {
    Row(
        modifier = Modifier.fillMaxWidth(),
    ) {
        namaHari.forEach { nama ->
            Text(
                text = nama,
                modifier = Modifier.weight(1f),
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.labelMedium,
                color = Warna.onSurfaceMuted,
            )
        }
    }
}

@Composable
private fun RowScope.SelTanggal(
    hari: LocalDate,
    bulanIni: Boolean,
    dipilih: Boolean,
    hariIniAktif: Boolean,
    adaAcara: Boolean,
    barisPertama: Boolean,
    onPilih: () -> Unit,
) {
    Column(
        modifier = Modifier
            .weight(1f)
            .height(62.dp)
            .clip(Bentuk.md)
            .clickable(role = Role.Button, onClick = onPilih),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Top,
    ) {
        AngkaTanggal(hari, bulanIni, dipilih, hariIniAktif, barisPertama)

        TitikAcara(adaAcara && bulanIni)
    }
}

@Composable
private fun AngkaTanggal(
    hari: LocalDate,
    bulanIni: Boolean,
    dipilih: Boolean,
    hariIniAktif: Boolean,
    barisPertama: Boolean,
) {
    Box(
        modifier = Modifier
            .padding(top = 2.dp)
            .size(
                width = 40.dp,
                height = 42.dp,
            )
            .then(if (dipilih) Modifier.timbulBulat(Warna.primary, 16.dp, tebal = 3.dp) else Modifier)
            .clip(Bentuk.md)
            .background(
                when {
                    dipilih -> Warna.primary
                    barisPertama -> Warna.surface
                    else -> Color.Transparent
                },
            )
            .then(
                if (hariIniAktif && !dipilih) {
                    Modifier.border(
                        1.dp,
                        Warna.primary,
                        Bentuk.md,
                    )
                } else {
                    Modifier
                },
            ),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            "${hari.dayOfMonth}",
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = if (dipilih) {
                FontWeight.SemiBold
            } else {
                FontWeight.Normal
            },
            color = when {
                dipilih -> Warna.onPrimary

                bulanIni -> Warna.onSurface

                else -> Warna.onSurfaceMuted.copy(
                    alpha = 0.5f,
                )
            },
        )
    }
}

@Composable
private fun TitikAcara(tampil: Boolean) {
    Box(
        modifier = Modifier
            .padding(top = 4.dp)
            .size(5.dp)
            .clip(CircleShape)
            .background(
                if (tampil) {
                    Warna.primary
                } else {
                    Color.Transparent
                },
            ),
    )
}
