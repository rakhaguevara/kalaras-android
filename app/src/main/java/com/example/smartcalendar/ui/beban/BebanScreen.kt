package com.example.smartcalendar.ui.beban

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.smartcalendar.mvvm.KumpulkanEfek
import com.example.smartcalendar.ui.RuangBilah
import com.example.smartcalendar.ui.TampilkanPesan
import com.example.smartcalendar.ui.komponen.Pegangan
import com.example.smartcalendar.ui.komponen.TabTeks
import com.example.smartcalendar.ui.komponen.TombolNotifikasi
import com.example.smartcalendar.ui.theme.Bentuk
import com.example.smartcalendar.ui.theme.Warna
import org.koin.compose.viewmodel.koinViewModel

@Composable
internal fun BebanRoute(onKapasitas: () -> Unit, tampilkanPesan: TampilkanPesan) {
    val vm: BebanViewModel = koinViewModel()
    val state by vm.state.collectAsStateWithLifecycle()
    KumpulkanEfek(vm.efek) { efek ->
        when (efek) {
            is BebanEfek.Pesan -> tampilkanPesan(efek.teks) { vm.onEvent(BebanEvent.Urungkan) }
        }
    }
    BebanScreen(state, vm::onEvent, onKapasitas)
}

@Composable
internal fun BebanScreen(ui: BebanUiState, onEvent: (BebanEvent) -> Unit, onKapasitas: () -> Unit) {
    // Each view draws its own sky, with the tabs at the top of it.
    val tab: @Composable () -> Unit = {
        Row(
            Modifier.statusBarsPadding().padding(start = 16.dp, end = 4.dp, top = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TabTeks(
                listOf(
                    TabBeban.MINGGU to "Minggu ini",
                    TabBeban.SEMESTER to "Semester",
                    TabBeban.REVIEW to "Review",
                ),
                ui.tab,
                { onEvent(BebanEvent.PilihTab(it)) },
                Modifier.weight(1f),
            )
            TombolNotifikasi()
        }
    }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        when (ui.tab) {
            TabBeban.MINGGU -> IsiMinggu(ui, onEvent, onKapasitas, tab)
            TabBeban.SEMESTER -> IsiSemester(ui, onEvent, tab)
            TabBeban.REVIEW -> IsiReview(ui, onEvent, tab)
        }
        RuangBilah()
    }
    LembarRincian(ui, onEvent)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun LembarRincian(ui: BebanUiState, onEvent: (BebanEvent) -> Unit) {
    ui.hariRincian?.let { hari ->
        ModalBottomSheet(
            onDismissRequest = { onEvent(BebanEvent.TutupRincian) },
            sheetState = rememberModalBottomSheetState(
                skipPartiallyExpanded = true,
            ),
            containerColor = Warna.surface,
            shape = Bentuk.lembar,
            dragHandle = { Pegangan() },
        ) {
            SheetRincian(
                hari = hari,
                ui = ui,
            )
        }
    }
}
