package com.example.smartcalendar.ui.kalender

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.smartcalendar.engine.Acara
import com.example.smartcalendar.engine.Bentrok
import com.example.smartcalendar.engine.StatusAcara
import com.example.smartcalendar.engine.angkaJam
import com.example.smartcalendar.engine.kategori
import com.example.smartcalendar.ui.komponen.Ikon
import com.example.smartcalendar.ui.komponen.KakiStatus
import com.example.smartcalendar.ui.komponen.NadaLembut
import com.example.smartcalendar.ui.komponen.Pegangan
import com.example.smartcalendar.ui.komponen.TombolLembut
import com.example.smartcalendar.ui.komponen.TombolTeks
import com.example.smartcalendar.ui.komponen.ikon
import com.example.smartcalendar.ui.komponen.label
import com.example.smartcalendar.ui.komponen.panjang
import com.example.smartcalendar.ui.komponen.rentangJam
import com.example.smartcalendar.ui.theme.Bentuk
import com.example.smartcalendar.ui.theme.StatusBentrok
import com.example.smartcalendar.ui.theme.StatusPadat
import com.example.smartcalendar.ui.theme.Warna
import com.example.smartcalendar.ui.theme.warna
import java.time.ZoneId

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun SheetDetail(detail: DetailAcara, bentrok: List<Bentrok>, zona: ZoneId, onEvent: (KalenderEvent) -> Unit) {
    val kejadian = detail.kejadian
    val draf = kejadian.status == StatusAcara.DRAF
    val berulang = detail.induk?.aturanUlang != null

    ModalBottomSheet(
        onDismissRequest = { onEvent(KalenderEvent.TutupDetail) },
        sheetState = rememberModalBottomSheetState(
            skipPartiallyExpanded = true,
        ),
        containerColor = Warna.surface,
        shape = Bentuk.lembar,
        dragHandle = {
            Pegangan()
        },
    ) {
        Column(
            Modifier
                .padding(horizontal = 16.dp)
                .padding(bottom = 16.dp)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            KepalaDetail(kejadian) { onEvent(KalenderEvent.TutupDetail) }

            HorizontalDivider(color = Warna.outline)

            // Informasi tanggal dan waktu
            BarisIkonTeks(
                Ikon.Kalender,
                "${kejadian.mulai.atZone(zona).toLocalDate().panjang()} · " +
                    rentangJam(
                        kejadian.mulai,
                        kejadian.selesai,
                        zona,
                    ),
            )

            kejadian.lokasi?.let { lokasi ->
                BarisIkonTeks(
                    Ikon.Lokasi,
                    labelLokasi(lokasi),
                )
            }

            DaftarBentrok(bentrok, kejadian.id, zona)

            Spacer(Modifier.height(4.dp))

            if (draf) {
                // Tombol khusus kegiatan draf
                TombolLembut(
                    "Simpan ke kalender",
                    { onEvent(KalenderEvent.AktifkanDraf) },
                    Modifier.fillMaxWidth(),
                    nada = NadaLembut.KUNING,
                )

                TombolTeks(
                    "Hapus draf",
                    { onEvent(KalenderEvent.MintaHapus) },
                    Modifier.fillMaxWidth(),
                    warna = Warna.alert,
                )
            } else {
                TombolTeks(
                    "Hapus",
                    { onEvent(KalenderEvent.MintaHapus) },
                    Modifier.fillMaxWidth(),
                    warna = Warna.alert,
                )
            }
        }
    }

    // Dialog konfirmasi penghapusan
    if (detail.konfirmasiHapus) {
        DialogHapus(kejadian.judul, draf, berulang, onEvent)
    }
}

@Composable
internal fun BarisIkonTeks(ikon: ImageVector, teks: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            ikon,
            contentDescription = null,
            tint = Warna.onSurfaceMuted,
            modifier = Modifier.size(20.dp),
        )

        Spacer(Modifier.width(10.dp))

        Text(
            teks,
            style = MaterialTheme.typography.bodyMedium,
        )
    }
}

internal fun teksBentrok(bentrok: Bentrok, id: String, zona: ZoneId): String = when (bentrok) {
    is Bentrok.Keras -> {
        val lain = if (bentrok.a.id == id) {
            bentrok.b
        } else {
            bentrok.a
        }

        "Bertabrakan dengan ${lain.judul} " +
            "(${rentangJam(lain.mulai, lain.selesai, zona)})."
    }

    is Bentrok.JedaKurang -> {
        val lain = if (bentrok.sebelum.id == id) {
            bentrok.sesudah
        } else {
            bentrok.sebelum
        }

        "Jeda dengan ${lain.judul} hanya ${bentrok.jeda.toMinutes()} menit, " +
            "kurang dari ${bentrok.minimum.toMinutes()} menit."
    }

    is Bentrok.IstirahatTerpotong -> {
        "Waktu istirahat hanya " +
            "${angkaJam(bentrok.jarak.toMinutes() / 60.0)} jam, " +
            "kurang dari ${angkaJam(bentrok.minimum.toMinutes() / 60.0)} jam."
    }
}

@Composable
private fun KepalaDetail(kejadian: Acara, onTutup: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            val warnaKategori = kejadian.kategori.warna()

            Text(
                kejadian.kategori.label,
                modifier = Modifier
                    .clip(Bentuk.xs)
                    .background(warnaKategori.isi)
                    .padding(
                        horizontal = 12.dp,
                        vertical = 7.dp,
                    ),
                style = MaterialTheme.typography.labelLarge,
                color = warnaKategori.garis,
            )

            Spacer(Modifier.weight(1f))

            IconButton(
                onClick = onTutup,
                modifier = Modifier
                    .clip(Bentuk.md)
                    .background(Warna.surface)
                    .border(
                        1.dp,
                        Warna.outline,
                        Bentuk.md,
                    ),
            ) {
                Icon(
                    Ikon.Tutup,
                    contentDescription = "Tutup detail acara",
                    tint = Warna.onSurfaceMuted,
                )
            }
        }

        Text(
            kejadian.judul,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.SemiBold,
            color = Warna.ink,
        )
    }
}

@Composable
private fun DaftarBentrok(bentrok: List<Bentrok>, idKejadian: String, zona: ZoneId) {
    bentrok.forEach { masalah ->
        val keras = masalah is Bentrok.Keras

        KakiStatus(
            status = if (keras) {
                StatusBentrok
            } else {
                StatusPadat
            },
            ikon = if (keras) {
                Ikon.Seru
            } else {
                Ikon.Segitiga
            },
            teks = teksBentrok(
                masalah,
                idKejadian,
                zona,
            ),
        )
    }
}

@Composable
private fun DialogHapus(judul: String, draf: Boolean, berulang: Boolean, onEvent: (KalenderEvent) -> Unit) {
    AlertDialog(
        onDismissRequest = { onEvent(KalenderEvent.BatalHapus) },
        title = {
            Text(
                if (draf) {
                    "Hapus draf $judul?"
                } else {
                    "Hapus $judul?"
                },
            )
        },
        text = {
            Text(
                when {
                    draf -> {
                        "Draf kegiatan ini akan dihapus dan tidak dapat dikembalikan."
                    }

                    berulang -> {
                        "Semua pertemuan mingguan kegiatan ini akan dihapus dari kalender."
                    }

                    else -> {
                        "Kegiatan ini akan dihapus dari kalender."
                    }
                },
            )
        },
        confirmButton = {
            TombolTeks(
                "Hapus",
                { onEvent(KalenderEvent.Hapus) },
                warna = Warna.alert,
            )
        },
        dismissButton = {
            TombolTeks(
                "Batal",
                { onEvent(KalenderEvent.BatalHapus) },
            )
        },
        containerColor = Warna.surface,
    )
}
