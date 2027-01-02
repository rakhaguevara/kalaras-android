package com.example.smartcalendar.ui.tugas

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.smartcalendar.engine.Tugas
import com.example.smartcalendar.engine.awalMinggu
import com.example.smartcalendar.mvvm.KumpulkanEfek
import com.example.smartcalendar.ui.RuangBilah
import com.example.smartcalendar.ui.TampilkanPesan
import com.example.smartcalendar.ui.komponen.Ikon
import com.example.smartcalendar.ui.komponen.LatarLanskap
import com.example.smartcalendar.ui.komponen.Pemandangan
import com.example.smartcalendar.ui.komponen.TombolNotifikasi
import com.example.smartcalendar.ui.komponen.TombolTeks
import com.example.smartcalendar.ui.komponen.bulanTahun
import com.example.smartcalendar.ui.komponen.hariSingkat
import com.example.smartcalendar.ui.komponen.panjang
import com.example.smartcalendar.ui.theme.Bentuk
import com.example.smartcalendar.ui.theme.Warna
import java.time.LocalDate
import org.koin.compose.viewmodel.koinViewModel

/** What another screen asked this tab to do when it opened. */
internal sealed interface PermintaanTugas {
    data object Baru : PermintaanTugas
    data class Buka(val id: String) : PermintaanTugas
}

/** Days lie on an arc around Thursday: each step away hangs lower and leans further. */
private const val TENGAH_PEKAN = 3
private val TURUN = 3.4.dp
private const val MIRING = 3f

@Composable
internal fun TugasRoute(
    permintaan: PermintaanTugas?,
    onPermintaanSelesai: () -> Unit,
    onPecah: (String) -> Unit,
    tampilkanPesan: TampilkanPesan,
) {
    val vm: TugasViewModel = koinViewModel()
    val state by vm.state.collectAsStateWithLifecycle()
    KumpulkanEfek(vm.efek) { efek ->
        when (efek) {
            is TugasEfek.Pesan -> tampilkanPesan(efek.teks) { vm.onEvent(TugasEvent.Urungkan) }
        }
    }
    LaunchedEffect(permintaan) {
        when (permintaan) {
            PermintaanTugas.Baru -> vm.onEvent(TugasEvent.BukaForm())
            is PermintaanTugas.Buka -> vm.onEvent(TugasEvent.TujuTugas(permintaan.id))
            null -> return@LaunchedEffect
        }
        onPermintaanSelesai()
    }
    TugasScreen(state, vm::onEvent, onPecah)
}

@Composable
internal fun TugasScreen(state: TugasUiState, onEvent: (TugasEvent) -> Unit, onPecah: (String) -> Unit) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        KepalaTugas(state, onEvent)
        Column(Modifier.padding(horizontal = 16.dp)) {
            GarisWaktu(state, onEvent, onPecah)
            BelumDijadwalkan(state, onEvent, onPecah)
            TugasSelesai(state.selesai, onEvent)
            RuangBilah()
        }
    }
    state.form?.let { LembarFormTugas(it, onEvent) }
    state.cari?.let { LembarCariWaktu(it, state.zona, onEvent) }
}

/** Title, week arrows, and the seven days on an arc that ends in a curved edge. */
@Composable
private fun KepalaTugas(state: TugasUiState, onEvent: (TugasEvent) -> Unit) {
    val warnaHalaman = Warna.background
    LatarLanskap(Pemandangan.RINJANI, Modifier.fillMaxWidth()) {
        // Drawn by the column, so the curve lies over the picture.
        Column(
            Modifier
                .fillMaxWidth()
                .drawBehind {
                    val tinggi = 90.dp.toPx()
                    drawOval(
                        warnaHalaman,
                        Offset(-size.width * 0.15f, size.height - tinggi * 0.32f),
                        Size(size.width * 1.3f, tinggi),
                    )
                }
                .statusBarsPadding()
                .padding(top = 12.dp, bottom = 52.dp),
        ) {
            Row(Modifier.padding(start = 16.dp, end = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "Tugas",
                    style = MaterialTheme.typography.headlineLarge,
                    color = Warna.ink,
                    modifier = Modifier.weight(1f),
                )
                TombolNotifikasi()
            }
            Row(Modifier.padding(start = 16.dp, end = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    state.dipilih.bulanTahun(),
                    style = MaterialTheme.typography.titleMedium,
                    color = Warna.onLangitMuted,
                    modifier = Modifier.weight(1f),
                )
                IconButton({ onEvent(TugasEvent.GeserMinggu(-1)) }) { Icon(Ikon.Kiri, "Minggu sebelumnya") }
                IconButton({ onEvent(TugasEvent.GeserMinggu(1)) }) { Icon(Ikon.Kanan, "Minggu berikutnya") }
            }
            // The gap lowers the picture, so its birds pass between the month and the days.
            Spacer(Modifier.height(24.dp))
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                val awal = awalMinggu(state.dipilih)
                repeat(7) { urutan ->
                    val tanggal = awal.plusDays(urutan.toLong())
                    val jarak = urutan - TENGAH_PEKAN
                    UbinHari(
                        tanggal,
                        dipilih = tanggal == state.dipilih,
                        hariIni = tanggal == state.hariIni,
                        onClick = { onEvent(TugasEvent.PilihHari(tanggal)) },
                        modifier = Modifier.weight(1f).offset(y = TURUN * (jarak * jarak)).rotate(jarak * MIRING),
                    )
                }
            }
        }
    }
}

@Composable
private fun UbinHari(
    tanggal: LocalDate,
    dipilih: Boolean,
    hariIni: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val warnaTeks = if (dipilih) Warna.onPrimary else Warna.onSurface
    Column(
        modifier
            .clip(Bentuk.md)
            .background(if (dipilih) Warna.primary else Warna.surface)
            .clickable(role = Role.Button, onClick = onClick)
            .semantics(mergeDescendants = true) {
                selected = dipilih
                contentDescription = tanggal.panjang() + if (hariIni) ", hari ini" else ""
            }
            .heightIn(min = 72.dp)
            .padding(vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            "${tanggal.dayOfMonth}",
            style = MaterialTheme.typography.headlineMedium,
            color = warnaTeks,
            textDecoration = if (hariIni) TextDecoration.Underline else null,
        )
        Text(
            tanggal.hariSingkat(),
            style = MaterialTheme.typography.labelSmall,
            color = warnaTeks,
            maxLines = 1,
            softWrap = false,
        )
    }
}

@Composable
private fun TugasSelesai(selesai: List<Tugas>, onEvent: (TugasEvent) -> Unit) {
    if (selesai.isEmpty()) return
    Text("Selesai", style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding(top = 28.dp))
    selesai.forEach { tugas ->
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                tugas.judul,
                style = MaterialTheme.typography.bodyLarge,
                color = Warna.onSurfaceMuted,
                textDecoration = TextDecoration.LineThrough,
                modifier = Modifier.weight(1f),
            )
            TombolTeks("Hapus", { onEvent(TugasEvent.Hapus(tugas.id)) }, warna = Warna.onSurfaceMuted)
        }
    }
}
