package com.example.smartcalendar.feature.kalender

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.smartcalendar.core.ui.komponen.ChipBeban
import com.example.smartcalendar.core.ui.komponen.KartuPermukaan
import com.example.smartcalendar.core.ui.komponen.angkaJam
import com.example.smartcalendar.core.ui.komponen.jamTeks
import com.example.smartcalendar.core.ui.komponen.label
import com.example.smartcalendar.core.ui.komponen.panjang
import com.example.smartcalendar.core.ui.theme.Bentuk
import com.example.smartcalendar.core.ui.theme.Warna
import com.example.smartcalendar.core.ui.theme.warna
import com.example.smartcalendar.engine.Acara
import com.example.smartcalendar.engine.Bentrok
import com.example.smartcalendar.engine.RincianSkor
import com.example.smartcalendar.engine.kategori
import java.time.Duration
import java.time.LocalDate
import java.time.ZoneId

@Composable
internal fun AgendaHari(
    tanggal: LocalDate,
    rincian: RincianSkor?,
    acara: List<Acara>,
    zona: ZoneId,
    sekarang: java.time.Instant,
    hariIni: Boolean,
    bentrokPer: Map<String, List<Bentrok>>,
    filter: Filter,
    kapasitasJam: Double,
    tidakAdaAcaraMingguIni: Boolean,
    onAcaraKlik: (Acara) -> Unit,
) {
    KartuPermukaan(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        padding = 16.dp,
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                tanggal.panjang(),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold,
            )

            if (rincian != null) {
                val kapasitasSisa =
                    (kapasitasJam - rincian.totalJam).coerceAtLeast(0.0)

                Text(
                    "Terisi ${angkaJam(rincian.totalJam)} jam · " +
                            "sisa ${angkaJam(kapasitasSisa)} jam dari " +
                            "${angkaJam(kapasitasJam)} jam",
                    style = MaterialTheme.typography.bodyLarge,
                    color = Warna.onSurfaceMuted,
                )

                ChipBeban(rincian.skor, rincian.kategori)
            }

            if (acara.isNotEmpty()) {
                HorizontalDivider(color = Warna.outline)

                DaftarTimeline(
                    acara = acara,
                    zona = zona,
                    sekarang = sekarang,
                    hariIni = hariIni,
                    bentrokPer = bentrokPer,
                    tampilkanJeda = filter == Filter.SEMUA,
                    onAcaraKlik = onAcaraKlik,
                )
            } else {
                TeksKosong(
                    filter = filter,
                    tidakAdaAcaraMingguIni = tidakAdaAcaraMingguIni,
                )
            }
        }
    }
}

@Composable
internal fun DaftarTimeline(
    acara: List<Acara>,
    zona: ZoneId,
    sekarang: java.time.Instant,
    hariIni: Boolean,
    bentrokPer: Map<String, List<Bentrok>>,
    tampilkanJeda: Boolean,
    onAcaraKlik: (Acara) -> Unit,
) {
    val berikutSekarang = acara.indexOfFirst {
        it.mulai.isAfter(sekarang)
    }

    acara.forEachIndexed { indeks, kegiatan ->
        if (hariIni && indeks == berikutSekarang) {
            GarisSekarang(jam = sekarang.jamTeks(zona))
        }

        BarisTimeline(
            acara = kegiatan,
            zona = zona,
            bentrok = bentrokPer.containsKey(kegiatan.id),
            onClick = { onAcaraKlik(kegiatan) },
        )

        val berikutnya = acara.getOrNull(indeks + 1)

        if (tampilkanJeda && berikutnya != null) {
            val jedaMenit = Duration.between(
                kegiatan.selesai,
                berikutnya.mulai,
            ).toMinutes()

            if (jedaMenit > 0) {
                val kurang = bentrokPer[kegiatan.id].orEmpty().any {
                    it is Bentrok.JedaKurang &&
                            it.sebelum.id == kegiatan.id &&
                            it.sesudah.id == berikutnya.id
                }

                TeksJeda(jedaMenit, kurang)
            }
        }
    }
}

@Composable
internal fun BarisTimeline(
    acara: Acara,
    zona: ZoneId,
    bentrok: Boolean,
    onClick: () -> Unit,
) {
    val warnaKategori = acara.kategori.warna()

    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Column(
            Modifier.width(58.dp),
            horizontalAlignment = Alignment.End,
        ) {
            Text(
                acara.mulai.jamTeks(zona),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Medium,
            )

            Spacer(Modifier.height(32.dp))

            Text(
                acara.selesai.jamTeks(zona),
                style = MaterialTheme.typography.bodySmall,
                color = Warna.onSurfaceMuted,
            )
        }

        KartuPermukaan(
            modifier = Modifier
                .weight(1f)
                .then(
                    if (bentrok) {
                        Modifier.border(
                            1.5.dp,
                            Warna.alert,
                            Bentuk.lg,
                        )
                    } else {
                        Modifier
                    },
                )
                .clickable(onClick = onClick),
            padding = 14.dp,
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.Top,
                ) {
                    Text(
                        acara.judul,
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                    )

                    Text(
                        acara.kategori.label,
                        modifier = Modifier
                            .clip(Bentuk.pil)
                            .background(warnaKategori.isi)
                            .padding(horizontal = 10.dp, vertical = 5.dp),
                        style = MaterialTheme.typography.labelMedium,
                        color = warnaKategori.garis,
                    )
                }

                acara.lokasi?.let { lokasi ->
                    Text(
                        "⌖  ${labelLokasi(lokasi)}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Warna.onSurfaceMuted,
                    )
                }

                if (bentrok) {
                    Text(
                        "⚠  Ada bentrok atau jeda yang perlu diperiksa",
                        modifier = Modifier
                            .clip(Bentuk.md)
                            .background(Warna.cautionContainer)
                            .padding(horizontal = 10.dp, vertical = 7.dp),
                        style = MaterialTheme.typography.bodySmall,
                        color = Warna.onCautionContainer,
                    )
                }
            }
        }
    }
}

@Composable
internal fun TeksJeda(
    menit: Long,
    kurang: Boolean,
) {
    val nilai = if (kurang) "kurang" else "cukup"

    val teks = if (menit >= 60) {
        val jam = menit / 60
        val sisaMenit = menit % 60

        if (sisaMenit == 0L) {
            "Jeda $jam jam · $nilai"
        } else {
            "Jeda $jam jam $sisaMenit mnt · $nilai"
        }
    } else {
        "Jeda $menit mnt · $nilai"
    }

    Row(
        Modifier
            .fillMaxWidth()
            .padding(start = 70.dp, top = 2.dp, bottom = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            "⋮",
            color = Warna.outlineStrong,
        )

        Spacer(Modifier.width(10.dp))

        Text(
            teks,
            style = MaterialTheme.typography.bodyMedium,
            color = Warna.onSurfaceMuted,
        )
    }
}

@Composable
internal fun GarisSekarang(
    jam: String,
) {
    Row(
        Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            jam,
            style = MaterialTheme.typography.labelSmall,
            color = Warna.onNowLine,
            modifier = Modifier
                .clip(Bentuk.pil)
                .background(Warna.nowLine)
                .padding(horizontal = 8.dp, vertical = 3.dp),
        )

        Box(
            Modifier
                .weight(1f)
                .height(1.dp)
                .background(Warna.nowLine),
        )
    }
}

@Composable
internal fun TeksKosong(
    filter: Filter,
    tidakAdaAcaraMingguIni: Boolean,
) {
    val teks = when (filter) {
        Filter.SEMUA -> {
            if (tidakAdaAcaraMingguIni) {
                "Belum ada kegiatan minggu ini. Tambahkan kegiatan untuk melihat jadwal harian."
            } else {
                "Tidak ada kegiatan di hari ini."
            }
        }

        Filter.BENTROK -> "Tidak ada bentrok di hari ini."
        Filter.PADAT -> "Tidak ada acara pada hari yang padat."
        Filter.DRAF -> "Tidak ada draf di hari ini."
    }

    Text(
        teks,
        style = MaterialTheme.typography.bodyMedium,
        color = Warna.onSurfaceMuted,
    )
}

@Composable
internal fun KartuAcaraMinggu(
    acara: Acara,
    zona: ZoneId,
    bentrok: Boolean,
    onClick: () -> Unit,
) {
    val warnaKategori = acara.kategori.warna()

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(Bentuk.lg)
            .background(Warna.surface)
            .border(
                width = if (bentrok) 1.5.dp else 1.dp,
                color = if (bentrok) Warna.caution else Warna.outline,
                shape = Bentuk.lg,
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            acara.mulai.jamTeks(zona),
            modifier = Modifier
                .clip(Bentuk.md)
                .background(Warna.surfaceAlt)
                .padding(horizontal = 9.dp, vertical = 7.dp),
            style = MaterialTheme.typography.labelLarge,
            color = Warna.ink,
        )

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            Text(
                acara.judul,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Medium,
                color = Warna.ink,
            )

            acara.lokasi?.let { lokasi ->
                Text(
                    labelLokasi(lokasi),
                    style = MaterialTheme.typography.bodyMedium,
                    color = Warna.onSurfaceMuted,
                )
            }
        }

        Text(
            acara.kategori.label,
            modifier = Modifier
                .clip(CircleShape)
                .background(warnaKategori.isi)
                .padding(horizontal = 10.dp, vertical = 6.dp),
            style = MaterialTheme.typography.labelMedium,
            color = warnaKategori.garis,
        )

        Icon(
            imageVector = Icons.Outlined.Image,
            contentDescription = null,
            tint = Warna.onSurfaceMuted,
            modifier = Modifier.size(28.dp),
        )

    }
}

@Composable
internal fun KartuAgendaMinggu(ui: KalenderUiState, tanggal: LocalDate, acaraHari: List<Acara>, onEvent: (KalenderEvent) -> Unit) {
    KartuPermukaan(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        padding = 16.dp,
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    tanggal.panjang() +
                            if (tanggal == ui.hariIni) " · Hari ini" else "",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f),
                )

                ui.analisis.hari(tanggal)?.let {
                    ChipBeban(it.skor, it.kategori)
                }
            }

            if (acaraHari.isEmpty()) {
                Text(
                    "Tidak ada kegiatan terjadwal",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Warna.onSurfaceMuted,
                )
            } else {
                acaraHari.forEach { acara ->
                    KartuAcaraMinggu(
                        acara = acara,
                        zona = ui.zona,
                        bentrok = ui.bentrokPer.containsKey(acara.id),
                        onClick = { onEvent(KalenderEvent.BukaDetail(acara)) },
                    )
                }
            }
        }
    }
}
