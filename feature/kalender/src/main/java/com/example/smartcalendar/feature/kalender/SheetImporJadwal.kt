package com.example.smartcalendar.feature.kalender

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.smartcalendar.core.ui.komponen.Ikon
import com.example.smartcalendar.core.ui.komponen.KartuPermukaan
import com.example.smartcalendar.core.ui.komponen.Pegangan
import com.example.smartcalendar.core.ui.komponen.TombolSekunder
import com.example.smartcalendar.core.ui.komponen.label
import com.example.smartcalendar.core.ui.theme.Bentuk
import com.example.smartcalendar.core.ui.theme.Warna

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ModalImporJadwal(impor: FormImpor, onEvent: (KalenderEvent) -> Unit) {
    val onTutup = { onEvent(KalenderEvent.TutupImpor) }

    ModalBottomSheet(
        onDismissRequest = onTutup,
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
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Header modal

            KepalaImpor(onTutup)

            TabJenisBerkas(impor.tabGambar, onEvent)

            HorizontalDivider(color = Warna.outline)

            KartuPilihBerkas(impor, onEvent)

            KartuPersetujuan(impor, onEvent)

            HorizontalDivider(color = Warna.outline)

            TombolImpor(onTutup)

        }
    }
}

@Composable
private fun KepalaImpor(onTutup: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 20.dp, end = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            "Impor jadwal",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.SemiBold,
        )

        Text(
            "Pembacaan AI",
            modifier = Modifier
                .clip(CircleShape)
                .background(Warna.primaryContainer)
                .padding(horizontal = 12.dp, vertical = 7.dp),
            style = MaterialTheme.typography.labelLarge,
            color = Warna.onPrimaryContainer,
        )

        Spacer(Modifier.weight(1f))

        IconButton(onClick = onTutup) {
            Icon(
                Ikon.Tutup,
                contentDescription = "Tutup impor jadwal",
                tint = Warna.onSurfaceMuted,
            )
        }
    }
}

@Composable
private fun TabJenisBerkas(tabGambar: Boolean, onEvent: (KalenderEvent) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp)
            .clip(CircleShape)
            .background(Warna.surfaceAlt)
            .padding(4.dp),
    ) {
        listOf(
            "Screenshot KRS",
            "Berkas .ics",
        ).forEachIndexed { index, label ->
            val aktif = tabGambar == (index == 0)

            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(CircleShape)
                    .background(
                        if (aktif) {
                            Warna.surface
                        } else {
                            Color.Transparent
                        },
                    )
                    .clickable {
                        onEvent(KalenderEvent.PilihTabImpor(index == 0))
                    }
                    .padding(
                        horizontal = 8.dp,
                        vertical = 10.dp,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    label,
                    style = MaterialTheme.typography.labelLarge,
                    color = Warna.ink,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

@Composable
private fun KartuPilihBerkas(impor: FormImpor, onEvent: (KalenderEvent) -> Unit) {
    KartuPermukaan(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        padding = 20.dp,
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Icon(
                imageVector = Icons.Outlined.Image,
                contentDescription = "Ikon unggah gambar",
                tint = Warna.onSurfaceMuted,
                modifier = Modifier.size(32.dp),
            )

            Text(
                "Unggah tangkapan layar KRS kuliah",
                style = MaterialTheme.typography.titleMedium,
                textAlign = TextAlign.Center,
            )

            Text(
                "AI mengekstrak mata kuliah, hari, jam, dan ruang. " +
                        "Periksa seluruh baris sebelum disimpan.",
                style = MaterialTheme.typography.bodyMedium,
                color = Warna.onSurfaceMuted,
                textAlign = TextAlign.Center,
            )

            // Tombol pemilihan berkas

            Button(
                onClick = { onEvent(KalenderEvent.PilihGambarKrs) },
                enabled = !impor.tabGambar || impor.setujuKirim,
                shape = Bentuk.pil,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Warna.primary,
                    contentColor = Warna.onPrimary,
                    disabledContainerColor = Warna.primary.copy(alpha = 0.45f),
                    disabledContentColor = Warna.onPrimary,
                ),
            ) {
                Icon(
                    imageVector = Icons.Outlined.Image,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                )

                Spacer(Modifier.width(8.dp))

                Text("Pilih gambar KRS")
            }
        }
    }
}

@Composable
private fun KartuPersetujuan(impor: FormImpor, onEvent: (KalenderEvent) -> Unit) {
    if (impor.tabGambar) {
        KartuPermukaan(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            padding = 12.dp,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Checkbox(
                    checked = impor.setujuKirim,
                    onCheckedChange = { onEvent(KalenderEvent.SetujuKirim(it)) },
                )

                Text(
                    "Saya menyetujui gambar KRS dikirim ke layanan AI hanya untuk ekstraksi jadwal dan tidak disimpan di log server.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Warna.onSurfaceMuted,
                )
            }
        }
    }
}

@Composable
private fun TombolImpor(onTutup: () -> Unit) {
    Column(
        modifier = Modifier.padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Button(
            onClick = {},
            enabled = false,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 44.dp),
            shape = Bentuk.pil,
            colors = ButtonDefaults.buttonColors(
                disabledContainerColor = Warna.primary.copy(alpha = 0.45f),
                disabledContentColor = Warna.onPrimary,
            ),
        ) {
            Text("Simpan 0 acara dan hitung ulang")
        }

        TombolSekunder(
            teks = "Tutup",
            onClick = onTutup,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}
