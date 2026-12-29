package com.example.smartcalendar.feature.beban

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.smartcalendar.core.ui.theme.Warna
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun BebanRoute() {
    val vm: BebanViewModel = koinViewModel()
    val state by vm.state.collectAsStateWithLifecycle()
    BebanScreen(state, vm::onEvent)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun BebanScreen(ui: BebanUiState, onEvent: (BebanEvent) -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
            .padding(top = 8.dp, bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Text(
            text = "Analisis beban",
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.SemiBold,
        )

        Text(
            text = "Estimasi kapasitas harian (8 jam/hari), peta semester, dan review realisasi",
            style = MaterialTheme.typography.bodyMedium,
            color = Warna.onSurfaceMuted,
        )

        TabBebanSelector(
            tab = ui.tab,
            onPilih = { onEvent(BebanEvent.PilihTab(it)) },
        )

        when (ui.tab) {
            TabBeban.MINGGU -> {
                KartuSkorPekan(ui)

                KartuPetaMingguan(
                    ui = ui,
                    tanggalDipilih = ui.tanggalDipilih,
                    onPilihHari = { onEvent(BebanEvent.PilihHari(it)) },
                    onMingguSebelumnya = { onEvent(BebanEvent.GeserMinggu(-1)) },
                    onMingguBerikutnya = { onEvent(BebanEvent.GeserMinggu(1)) },
                )

                ui.hariDipilih?.let { hari ->
                    KartuRincianHari(
                        hari = hari,
                        ui = ui,
                        onBukaRincian = { onEvent(BebanEvent.BukaRincian(hari.tanggal)) },
                    )
                }

                if (ui.hariPerhatian.isNotEmpty()) {
                    KartuHariPerhatian(
                        hari = ui.hariPerhatian,
                        onPilih = { onEvent(BebanEvent.PilihHari(it)) },
                    )
                }

                KartuCheckinBaru(
                    ui = ui,
                    onCheckin = { onEvent(BebanEvent.Checkin(it)) },
                )

                KartuProfilKomitmen()
            }

            TabBeban.SEMESTER -> {
                KartuPetaSemester()
            }

            TabBeban.REVIEW -> {
                KartuReviewMingguan()
            }
        }
    }

    ui.hariRincian?.let { hari ->
        ModalBottomSheet(
            onDismissRequest = { onEvent(BebanEvent.TutupRincian) },
            sheetState = rememberModalBottomSheetState(
                skipPartiallyExpanded = true
            ),
            containerColor = Warna.surface,
        ) {
            SheetRincianBaru(
                hari = hari,
                ui = ui,
            )
        }
    }
}

@Composable
internal fun TabBebanSelector(
    tab: TabBeban,
    onPilih: (TabBeban) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(30.dp))
            .background(Warna.surfaceAlt)
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        listOf(
            TabBeban.MINGGU to "Minggu ini",
            TabBeban.SEMESTER to "Semester",
            TabBeban.REVIEW to "Review",
        ).forEach { (item, judul) ->
            val aktif = tab == item

            Text(
                text = judul,
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(24.dp))
                    .background(
                        if (aktif) Warna.surface else Color.Transparent
                    )
                    .clickable { onPilih(item) }
                    .padding(vertical = 11.dp),
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = if (aktif) {
                    FontWeight.SemiBold
                } else {
                    FontWeight.Normal
                },
                color = Warna.onSurface,
            )
        }
    }
}
