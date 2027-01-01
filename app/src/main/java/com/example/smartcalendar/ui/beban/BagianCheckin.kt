package com.example.smartcalendar.ui.beban

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.unit.dp
import com.example.smartcalendar.engine.TingkatCheckin
import com.example.smartcalendar.engine.TingkatPeringatan
import com.example.smartcalendar.engine.kategori
import com.example.smartcalendar.ui.komponen.Ikon
import com.example.smartcalendar.ui.komponen.KakiStatus
import com.example.smartcalendar.ui.komponen.PilihanCheckin
import com.example.smartcalendar.ui.komponen.hariSingkat
import com.example.smartcalendar.ui.komponen.label
import com.example.smartcalendar.ui.komponen.panjang
import com.example.smartcalendar.ui.theme.StatusBentrok
import com.example.smartcalendar.ui.theme.StatusPadat
import com.example.smartcalendar.ui.theme.Warna

private val TINGGI_BATANG = 12.dp

/** Today's answer, the last seven answers, and what they say together with today's load. */
@Composable
internal fun BagianCheckin(ui: BebanUiState, onCheckin: (TingkatCheckin) -> Unit) {
    JudulBeban("Seberapa berat harimu?")
    PilihanCheckin(ui.checkinHariIni, onCheckin)
    JudulBeban("Tujuh hari terakhir")
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        RiwayatCheckin(ui)
        PeringatanCheckin(ui)
        ui.poinHariIni?.takeIf { ui.checkinHariIni != null }?.let { poin ->
            BarisLabelNilai("Skor hari ini ditambah check-in", "${poin.nilai} ${poin.kategori.label}")
            ui.nasihat?.let { Text(it, style = MaterialTheme.typography.bodyLarge) }
        }
    }
}

@Composable
private fun RiwayatCheckin(ui: BebanUiState) {
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.Bottom) {
        (6L downTo 0L).forEach { mundur ->
            val tanggal = ui.hariIni.minusDays(mundur)
            val jawaban = ui.checkin[tanggal]
            Column(
                Modifier.weight(1f).clearAndSetSemantics {
                    contentDescription = "${tanggal.panjang()}: ${jawaban?.label ?: "belum diisi"}"
                },
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text("${jawaban?.nilai ?: "-"}", style = MaterialTheme.typography.labelLarge)
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(if (jawaban == null) 2.dp else TINGGI_BATANG * jawaban.nilai)
                        .background(
                            when {
                                jawaban == null -> Warna.outline
                                jawaban.berat -> Warna.lewat
                                else -> Warna.primary
                            },
                        ),
                )
                Text(tanggal.hariSingkat(), style = MaterialTheme.typography.bodySmall, color = Warna.onSurfaceMuted)
            }
        }
    }
}

@Composable
private fun PeringatanCheckin(ui: BebanUiState) {
    when (ui.peringatan) {
        TingkatPeringatan.TIDAK_ADA -> if (ui.lebihBerat == null) {
            Text(
                "Isi beberapa hari lagi untuk tahu berat biasanya buatmu.",
                style = MaterialTheme.typography.bodyMedium,
                color = Warna.onSurfaceMuted,
            )
        }

        TingkatPeringatan.CATATAN -> Text(
            "Tiga jawaban terakhirmu lebih berat dari biasanya, walau jadwal hari ini masih di bawah batas.",
            style = MaterialTheme.typography.bodyMedium,
        )

        TingkatPeringatan.PERINGATAN ->
            KakiStatus(StatusPadat, Ikon.Segitiga, "Jadwal hari ini melewati batasmu.")

        TingkatPeringatan.PERINGATAN_KUAT -> KakiStatus(
            StatusBentrok,
            Ikon.Seru,
            "Jadwal hari ini melewati batasmu, dan tiga jawaban terakhirmu lebih berat dari biasanya.",
        )
    }
}
