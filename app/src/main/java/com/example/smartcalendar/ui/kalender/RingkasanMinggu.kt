package com.example.smartcalendar.ui.kalender

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.smartcalendar.ui.komponen.KartuMap
import com.example.smartcalendar.ui.komponen.RingkasanSkor
import com.example.smartcalendar.ui.komponen.TombolSekunder
import com.example.smartcalendar.ui.komponen.angkaJam
import com.example.smartcalendar.ui.theme.Warna

@Composable
internal fun HeaderKalender(minggu: String, ringkasan: String) {
    Column(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .padding(top = 8.dp),
        verticalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        Text(
            minggu,
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.SemiBold,
            color = Warna.ink,
        )

        Text(
            ringkasan,
            style = MaterialTheme.typography.bodyLarge,
            color = Warna.onSurfaceMuted,
        )
    }
}

@Composable
internal fun RingkasanMinggu(ui: KalenderUiState, onAnalisis: () -> Unit) {
    KartuMap(
        judul = "Beban pekan ini",
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
        sudut = { TombolSekunder("Lihat analisis", onAnalisis) },
    ) {
        RingkasanSkor(
            skor = ui.analisis.skor,
            keterangan = "${ui.hariPadat} hari padat, ${ui.jumlahBentrok} bentrok, " +
                "${angkaJam(ui.jamKosong)} jam kosong",
        )
    }
}
