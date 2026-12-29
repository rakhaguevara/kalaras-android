package com.example.smartcalendar.feature.tambah

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.smartcalendar.core.ui.komponen.KartuPermukaan
import com.example.smartcalendar.core.ui.komponen.label
import com.example.smartcalendar.core.ui.komponen.panjang
import com.example.smartcalendar.core.ui.komponen.teks
import com.example.smartcalendar.core.ui.komponen.warnaInput
import com.example.smartcalendar.core.ui.theme.Bentuk
import com.example.smartcalendar.core.ui.theme.Warna
import java.time.LocalDate

@Composable
internal fun ColumnScope.TahapPeriksa(ui: TambahUiState, onEvent: (TambahEvent) -> Unit) {

    Text(
        text = "Tulis rencana dalam satu kalimat",
        style = MaterialTheme.typography.titleMedium,
        color = Warna.ink,
    )

    OutlinedTextField(
        value = ui.teks,
        onValueChange = { onEvent(TambahEvent.UbahTeks(it)) },
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 96.dp),
        minLines = 2,
        textStyle = MaterialTheme.typography.bodyLarge,
        shape = Bentuk.md,
        colors = warnaInput(),
    )

    CatatanPrivasi()

    val sesiPratinjau = ui.sesiPratinjau

    // Kartu pratinjau draf AI
    KartuPermukaan(
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = 1.dp,
                color = Warna.ai.copy(alpha = 0.45f),
                shape = Bentuk.lg,
            ),
        padding = 14.dp,
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {

            Row(
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Draf AI · periksa sebelum simpan",
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.labelLarge,
                    color = Warna.ai,
                )

                Text(
                    text = "${sesiPratinjau.size} sesi",
                    style = MaterialTheme.typography.bodySmall,
                    color = Warna.onSurfaceMuted,
                )
            }

            // Daftar pratinjau kegiatan
            sesiPratinjau.forEach { (form, tanggal) ->

                KartuSesi(form, tanggal)
            }

            JudulLokasi()

            // Input lokasi setiap kegiatan
            ui.form.forEach { form ->

                OutlinedTextField(
                    value = form.lokasi,
                    onValueChange = { onEvent(TambahEvent.UbahLokasi(form.id, it)) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    placeholder = {
                        Text("Student Center Lt. 2")
                    },
                    shape = Bentuk.md,
                    colors = warnaInput(),
                )
            }
        }
    }
}

@Composable
private fun CatatanPrivasi() {
    KartuPermukaan(
        modifier = Modifier.fillMaxWidth(),
        padding = 14.dp,
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.Top,
        ) {
            Icon(
                imageVector = Icons.Outlined.Lock,
                contentDescription = "Privasi",
                tint = Warna.onSurfaceMuted,
                modifier = Modifier.size(18.dp),
            )

            Text(
                text = "Hanya teks kalimat yang dikirim untuk " +
                        "diekstrak menjadi draf. Hasil tidak masuk " +
                        "kalender sebelum kamu menyetujuinya.",
                style = MaterialTheme.typography.bodyMedium,
                color = Warna.onSurfaceMuted,
            )
        }
    }
}

@Composable
private fun KartuSesi(form: FormDraf, tanggal: LocalDate) {
    KartuPermukaan(
        modifier = Modifier.fillMaxWidth(),
        padding = 12.dp,
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = form.judul.ifBlank {
                        "Kegiatan tanpa judul"
                    },
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Medium,
                )

                form.kategori?.let { kategori ->
                    Text(
                        text = kategori.label,
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(
                                Warna.tintPeach.first
                            )
                            .padding(
                                horizontal = 10.dp,
                                vertical = 5.dp,
                            ),
                        style = MaterialTheme.typography.labelMedium,
                        color = Warna.caution,
                    )
                }
            }

            val tanggalTeks = tanggal.panjang()

            val jamTeks = if (
                form.jamMulai != null &&
                form.jamSelesai != null
            ) {
                "${form.jamMulai.teks()}–" +
                        form.jamSelesai.teks()
            } else {
                "Jam belum lengkap"
            }

            Text(
                text = "$tanggalTeks · $jamTeks",
                style = MaterialTheme.typography.bodyMedium,
                color = Warna.onSurfaceMuted,
            )
        }
    }
}

@Composable
private fun JudulLokasi() {
    Row(
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = "⌖  Lokasi kegiatan",
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.labelLarge,
            color = Warna.onPrimaryContainer,
        )

        Text(
            text = "Opsional",
            modifier = Modifier
                .clip(CircleShape)
                .background(Warna.cautionContainer)
                .padding(
                    horizontal = 10.dp,
                    vertical = 4.dp,
                ),
            style = MaterialTheme.typography.labelSmall,
            color = Warna.onCautionContainer,
        )
    }
}
