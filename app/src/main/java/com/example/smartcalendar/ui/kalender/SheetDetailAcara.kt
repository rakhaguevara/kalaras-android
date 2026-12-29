package com.example.smartcalendar.feature.kalender

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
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
import com.example.smartcalendar.core.ui.komponen.Ikon
import com.example.smartcalendar.core.ui.komponen.KakiStatus
import com.example.smartcalendar.core.ui.komponen.KartuPermukaan
import com.example.smartcalendar.core.ui.komponen.NadaLembut
import com.example.smartcalendar.core.ui.komponen.Pegangan
import com.example.smartcalendar.core.ui.komponen.TombolLembut
import com.example.smartcalendar.core.ui.komponen.TombolTeks
import com.example.smartcalendar.core.ui.komponen.angkaJam
import com.example.smartcalendar.core.ui.komponen.ikon
import com.example.smartcalendar.core.ui.komponen.label
import com.example.smartcalendar.core.ui.komponen.panjang
import com.example.smartcalendar.core.ui.komponen.rentangJam
import com.example.smartcalendar.core.ui.theme.Bentuk
import com.example.smartcalendar.core.ui.theme.StatusBentrok
import com.example.smartcalendar.core.ui.theme.StatusPadat
import com.example.smartcalendar.core.ui.theme.Warna
import com.example.smartcalendar.core.ui.theme.warna
import com.example.smartcalendar.engine.Acara
import com.example.smartcalendar.engine.Bentrok
import com.example.smartcalendar.engine.StatusAcara
import com.example.smartcalendar.engine.kategori
import java.time.ZoneId

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun SheetDetail(
    detail: DetailAcara,
    bentrok: List<Bentrok>,
    zona: ZoneId,
    onEvent: (KalenderEvent) -> Unit,
) {
    val kejadian = detail.kejadian
    val draf = kejadian.status == StatusAcara.DRAF
    val berulang = detail.induk?.aturanUlang != null

    ModalBottomSheet(
        onDismissRequest = { onEvent(KalenderEvent.TutupDetail) },
        sheetState = rememberModalBottomSheetState(
            skipPartiallyExpanded = true,
        ),
        containerColor = Warna.surface,
        shape = Bentuk.xl.copy(
            bottomStart = androidx.compose.foundation.shape.CornerSize(0),
            bottomEnd = androidx.compose.foundation.shape.CornerSize(0),
        ),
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
            BarisInfo(
                Ikon.Kalender,
                "${kejadian.mulai.atZone(zona).toLocalDate().panjang()} · " +
                        rentangJam(
                            kejadian.mulai,
                            kejadian.selesai,
                            zona,
                        ),
            )

            kejadian.lokasi?.let { lokasi ->
                BarisInfo(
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
                    nada = NadaLembut.MINT,
                )

                TombolTeks(
                    "Hapus draf",
                    { onEvent(KalenderEvent.MintaHapus) },
                    Modifier.fillMaxWidth(),
                    warna = Warna.alert,
                )
            } else {
                TombolAcaraAktif(onEvent)
            }
        }
    }

    // Dialog konfirmasi penghapusan
    if (detail.konfirmasiHapus) {
        DialogHapus(kejadian.judul, draf, berulang, onEvent)
    }
}

@Composable
internal fun BarisInfo(
    ikon: ImageVector,
    teks: String,
) {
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

internal fun teksBentrok(
    bentrok: Bentrok,
    id: String,
    zona: ZoneId,
): String = when (bentrok) {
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
                    .clip(Bentuk.pil)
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
                    .clip(CircleShape)
                    .background(Warna.surface)
                    .border(
                        1.dp,
                        Warna.outline,
                        CircleShape,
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
private fun TombolAcaraAktif(onEvent: (KalenderEvent) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        KartuPermukaan(
            modifier = Modifier
                .weight(1f)
                .clickable { onEvent(KalenderEvent.TutupDetail) },
            padding = 14.dp,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    "✎",
                    color = Warna.onSurfaceMuted,
                )

                Spacer(Modifier.width(8.dp))

                Text(
                    "Ubah acara",
                    color = Warna.ink,
                )
            }
        }

        Row(
            modifier = Modifier
                .weight(1f)
                .clip(Bentuk.pil)
                .background(Warna.alertContainer)
                .clickable { onEvent(KalenderEvent.MintaHapus) }
                .padding(
                    horizontal = 14.dp,
                    vertical = 14.dp,
                ),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                Ikon.Hapus,
                contentDescription = null,
                tint = Warna.alert,
                modifier = Modifier.size(18.dp),
            )

            Spacer(Modifier.width(8.dp))

            Text(
                "Hapus",
                color = Warna.alert,
            )
        }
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
                }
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
                }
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
