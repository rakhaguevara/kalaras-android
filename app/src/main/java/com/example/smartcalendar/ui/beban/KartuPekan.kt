package com.example.smartcalendar.ui.beban

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.smartcalendar.engine.KategoriBeban
import com.example.smartcalendar.engine.RincianSkor
import com.example.smartcalendar.engine.kategori
import com.example.smartcalendar.ui.komponen.Ikon
import com.example.smartcalendar.ui.komponen.KartuMap
import com.example.smartcalendar.ui.komponen.RingkasanSkor
import com.example.smartcalendar.ui.komponen.hariSingkat
import com.example.smartcalendar.ui.komponen.rentangMingguTanpaTahun
import com.example.smartcalendar.ui.theme.Bentuk
import com.example.smartcalendar.ui.theme.Warna
import com.example.smartcalendar.ui.theme.warna
import java.time.LocalDate

@Composable
internal fun KartuSkorPekan(ui: BebanUiState) {
    KartuMap(
        judul = "Beban pekan ini",
        modifier = Modifier.fillMaxWidth(),
        sudut = {
            Text(
                rentangMingguTanpaTahun(ui.minggu),
                modifier = Modifier
                    .clip(Bentuk.pil)
                    .background(Warna.surface)
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                style = MaterialTheme.typography.labelLarge,
                color = Warna.ink,
            )
        },
    ) {
        RingkasanSkor(
            skor = ui.analisis.skor,
            keterangan = if (ui.analisis.rawan) {
                "Beberapa hari bebannya tinggi. Coba geser yang bisa digeser."
            } else {
                "Pekan ini masih terkendali."
            },
        )
    }
}

@Composable
internal fun KartuPetaMingguan(
    ui: BebanUiState,
    tanggalDipilih: LocalDate,
    onPilihHari: (LocalDate) -> Unit,
    onMingguSebelumnya: () -> Unit,
    onMingguBerikutnya: () -> Unit,
) {
    KartuBeban {
        Text(
            "Peta beban 7 hari",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
        )

        NavigasiPeta(ui.minggu, onMingguSebelumnya, onMingguBerikutnya)

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            ui.analisis.harian.forEach { hari ->

                SelHari(hari, aktif = tanggalDipilih == hari.tanggal, onClick = {
                    onPilihHari(hari.tanggal)
                }, modifier = Modifier.weight(1f))
            }
        }

        Text(
            "Ambang: di bawah 50 ringan, 50–74 padat, dan 75 ke atas overload.",
            style = MaterialTheme.typography.bodySmall,
            color = Warna.onSurfaceMuted,
        )
    }
}

@Composable
private fun NavigasiPeta(minggu: LocalDate, onMingguSebelumnya: () -> Unit, onMingguBerikutnya: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        IconButton(onClick = onMingguSebelumnya) {
            Icon(Ikon.Kiri, contentDescription = "Minggu sebelumnya")
        }

        Text(
            text = rentangMingguTanpaTahun(minggu),
            style = MaterialTheme.typography.labelMedium,
            textAlign = TextAlign.Center,
        )

        IconButton(onClick = onMingguBerikutnya) {
            Icon(Ikon.Kanan, contentDescription = "Minggu berikutnya")
        }
    }
}

@Composable
private fun SelHari(hari: RincianSkor, aktif: Boolean, onClick: () -> Unit, modifier: Modifier) {
    val warna = hari.kategori.warna()
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(
                if (aktif) warna.wadah else warna.wadah.copy(alpha = 0.65f),
            )
            .clickable(onClick = onClick)
            .padding(vertical = 9.dp, horizontal = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        Text(
            hari.tanggal.hariSingkat(),
            style = MaterialTheme.typography.labelSmall,
            color = warna.teks,
        )

        Text(
            "${hari.skor}",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = warna.teks,
        )

        Text(
            when (hari.kategori) {
                KategoriBeban.RINGAN -> "Ringan"
                KategoriBeban.PADAT -> "Padat"
                KategoriBeban.OVERLOAD -> "Over"
            },
            style = MaterialTheme.typography.labelSmall,
            color = warna.teks,
        )
    }
}
