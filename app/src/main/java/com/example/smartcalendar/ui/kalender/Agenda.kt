package com.example.smartcalendar.ui.kalender

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.smartcalendar.R
import com.example.smartcalendar.engine.Acara
import com.example.smartcalendar.engine.Bentrok
import com.example.smartcalendar.engine.RincianSkor
import com.example.smartcalendar.engine.angkaJam
import com.example.smartcalendar.engine.kategori
import com.example.smartcalendar.ui.komponen.ChipBeban
import com.example.smartcalendar.ui.komponen.Ikon
import com.example.smartcalendar.ui.komponen.KakiStatus
import com.example.smartcalendar.ui.komponen.KartuJadwal
import com.example.smartcalendar.ui.komponen.KartuPermukaan
import com.example.smartcalendar.ui.komponen.Laras
import com.example.smartcalendar.ui.komponen.jamTeks
import com.example.smartcalendar.ui.komponen.label
import com.example.smartcalendar.ui.komponen.panjang
import com.example.smartcalendar.ui.komponen.rentangJam
import com.example.smartcalendar.ui.komponen.timbulBulat
import com.example.smartcalendar.ui.theme.Bentuk
import com.example.smartcalendar.ui.theme.StatusPadat
import com.example.smartcalendar.ui.theme.Warna
import com.example.smartcalendar.ui.theme.warna
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

@Composable
internal fun AgendaHari(
    tanggal: LocalDate,
    rincian: RincianSkor?,
    acara: List<Acara>,
    zona: ZoneId,
    sekarang: Instant,
    hariIni: Boolean,
    bentrokPer: Map<String, List<Bentrok>>,
    filter: Filter,
    kapasitasJam: Double,
    tidakAdaAcaraMingguIni: Boolean,
    onAcaraKlik: (Acara) -> Unit,
) {
    Column(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                tanggal.panjang(),
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.weight(1f),
            )
            rincian?.let { ChipBeban(it.skor, it.kategori) }
        }

        if (rincian != null) {
            val kapasitasSisa = (kapasitasJam - rincian.totalJam).coerceAtLeast(0.0)

            Text(
                "Terisi ${angkaJam(rincian.totalJam)} jam · " +
                    "sisa ${angkaJam(kapasitasSisa)} jam dari " +
                    "${angkaJam(kapasitasJam)} jam",
                style = MaterialTheme.typography.bodyMedium,
                color = Warna.onSurfaceMuted,
            )
        }

        if (acara.isNotEmpty()) {
            // No spacing here: the rail on the left must run unbroken from event to event.
            Column {
                DaftarTimeline(
                    acara = acara,
                    zona = zona,
                    sekarang = sekarang,
                    hariIni = hariIni,
                    bentrokPer = bentrokPer,
                    tampilkanJeda = filter == Filter.SEMUA,
                    onAcaraKlik = onAcaraKlik,
                )
            }
        } else {
            TeksKosong(
                filter = filter,
                tidakAdaAcaraMingguIni = tidakAdaAcaraMingguIni,
            )
        }
    }
}

@Composable
internal fun DaftarTimeline(
    acara: List<Acara>,
    zona: ZoneId,
    sekarang: Instant,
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

/** Blue rail on the left, with a dot where an event starts. */
@Composable
private fun BarisRel(titik: Boolean, isi: @Composable () -> Unit) {
    val warna = Warna.langit
    Box(
        Modifier
            .fillMaxWidth()
            .drawBehind {
                val x = 6.dp.toPx()
                drawLine(warna, Offset(x, 0f), Offset(x, size.height), strokeWidth = 2.dp.toPx())
                if (titik) drawCircle(warna, radius = 6.dp.toPx(), center = Offset(x, 24.dp.toPx()))
            }
            .padding(start = 24.dp, bottom = 8.dp),
    ) { isi() }
}

@Composable
internal fun BarisTimeline(acara: Acara, zona: ZoneId, bentrok: Boolean, onClick: () -> Unit) {
    BarisRel(titik = true) {
        KartuAcaraTimeline(acara, zona, bentrok, onClick)
    }
}

@Composable
internal fun TeksJeda(menit: Long, kurang: Boolean) {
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

    BarisRel(titik = false) {
        Text(
            teks,
            style = MaterialTheme.typography.bodyMedium,
            color = if (kurang) Warna.caution else Warna.onSurfaceMuted,
        )
    }
}

@Composable
internal fun GarisSekarang(jam: String) {
    Row(
        Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            jam,
            style = MaterialTheme.typography.labelSmall,
            color = Warna.onNowLine,
            modifier = Modifier
                .clip(Bentuk.sm)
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
internal fun TeksKosong(filter: Filter, tidakAdaAcaraMingguIni: Boolean) {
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

    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        if (filter == Filter.SEMUA) {
            val gambar = if (tidakAdaAcaraMingguIni) R.drawable.laras_kosong else R.drawable.laras_lega
            Laras(gambar, Modifier.size(150.dp))
        }
        Text(
            teks,
            style = MaterialTheme.typography.bodyMedium,
            color = Warna.onSurfaceMuted,
        )
    }
}

@Composable
internal fun KartuAcaraMinggu(acara: Acara, zona: ZoneId, bentrok: Boolean, onClick: () -> Unit) {
    val warnaKategori = acara.kategori.warna()

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .timbulBulat(Warna.background, 20.dp)
            .clip(Bentuk.lg)
            .background(Warna.background)
            .then(if (bentrok) Modifier.border(1.5.dp, Warna.caution, Bentuk.lg) else Modifier)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            acara.mulai.jamTeks(zona),
            modifier = Modifier
                .clip(Bentuk.sm)
                .background(Warna.primary)
                .padding(horizontal = 10.dp, vertical = 7.dp),
            style = MaterialTheme.typography.labelLarge,
            color = Warna.onPrimary,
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
                .clip(Bentuk.xs)
                .background(warnaKategori.isi)
                .padding(horizontal = 10.dp, vertical = 6.dp),
            style = MaterialTheme.typography.labelMedium,
            color = warnaKategori.garis,
        )
    }
}

@Composable
internal fun KartuAgendaMinggu(
    ui: KalenderUiState,
    tanggal: LocalDate,
    acaraHari: List<Acara>,
    onEvent: (KalenderEvent) -> Unit,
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

@Composable
private fun KartuAcaraTimeline(acara: Acara, zona: ZoneId, bentrok: Boolean, onClick: () -> Unit) {
    val warnaKategori = acara.kategori.warna()
    KartuJadwal(Modifier.fillMaxWidth(), onClick) {
        Column(
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    rentangJam(acara.mulai, acara.selesai, zona),
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.labelLarge,
                    color = Warna.onJadwalMuted,
                )

                Text(
                    acara.kategori.label,
                    modifier = Modifier
                        .clip(Bentuk.xs)
                        .background(warnaKategori.isi)
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                    style = MaterialTheme.typography.labelMedium,
                    color = warnaKategori.garis,
                )
            }

            Text(acara.judul, style = MaterialTheme.typography.titleMedium)

            acara.lokasi?.let { lokasi ->
                Text(
                    labelLokasi(lokasi),
                    style = MaterialTheme.typography.bodyMedium,
                    color = Warna.onJadwalMuted,
                )
            }

            if (bentrok) {
                KakiStatus(StatusPadat, Ikon.Segitiga, "Ada bentrok atau jeda yang perlu diperiksa")
            }
        }
    }
}
