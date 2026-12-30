package com.example.smartcalendar.ui.tugas

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.smartcalendar.R
import com.example.smartcalendar.ui.komponen.Ikon
import com.example.smartcalendar.ui.komponen.KakiStatus
import com.example.smartcalendar.ui.komponen.KartuPermukaan
import com.example.smartcalendar.ui.komponen.LencanaAi
import com.example.smartcalendar.ui.komponen.TombolLembut
import com.example.smartcalendar.ui.komponen.TombolSekunder
import com.example.smartcalendar.ui.komponen.TombolTeks
import com.example.smartcalendar.ui.komponen.angkaJam
import com.example.smartcalendar.ui.komponen.jamTeks
import com.example.smartcalendar.ui.komponen.panjang
import com.example.smartcalendar.ui.komponen.tanggal
import com.example.smartcalendar.ui.theme.StatusPadat
import com.example.smartcalendar.ui.theme.Warna
import java.time.ZoneId
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun TugasRoute(onPecah: (String) -> Unit, onBacaPoster: () -> Unit) {
    val vm: TugasViewModel = koinViewModel()
    val state by vm.state.collectAsStateWithLifecycle()
    TugasScreen(state, vm::onEvent, onPecah, onBacaPoster)
}

@Composable
internal fun TugasScreen(
    state: TugasUiState,
    onEvent: (TugasEvent) -> Unit,
    onPecah: (String) -> Unit,
    onBacaPoster: () -> Unit,
) {
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
            .padding(top = 8.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("Tugas", style = MaterialTheme.typography.headlineLarge)
        KartuBacaPoster(onBacaPoster)
        TugasBelumSelesai(state, onEvent, onPecah)
        TugasSelesai(state.selesai.map { it.judul })
    }

    state.form?.let { DialogTambahTugas(it, onEvent) }
}

@Composable
private fun KartuBacaPoster(onClick: () -> Unit) {
    KartuPermukaan(Modifier.fillMaxWidth(), onClick = onClick) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Ikon.Dokumen, contentDescription = null, tint = Warna.ai, modifier = Modifier.size(28.dp))
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text("Baca poster atau guidebook", style = MaterialTheme.typography.titleMedium)
                Text(
                    "Ambil tanggal penting lomba atau acara, lalu pilih mana yang masuk kalender.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Warna.onSurfaceMuted,
                )
            }
            Spacer(Modifier.width(8.dp))
            LencanaAi("Baru")
        }
    }
}

/** Items are emitted straight into the screen column, which spaces them. */
@Composable
private fun TugasBelumSelesai(state: TugasUiState, onEvent: (TugasEvent) -> Unit, onPecah: (String) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text("Belum selesai", style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))
        TombolTeks("Tambah tugas", { onEvent(TugasEvent.BukaForm) })
    }
    if (state.belum.isEmpty()) {
        Column(
            Modifier.fillMaxWidth().padding(vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Image(painterResource(R.drawable.maskot_kopi), contentDescription = null, Modifier.height(160.dp))
            Text(
                "Tidak ada tugas yang menunggu.",
                style = MaterialTheme.typography.bodyMedium,
                color = Warna.onSurfaceMuted,
            )
        }
    }
    state.belum.forEach { baris ->
        KartuTugas(
            baris = baris,
            zona = state.zona,
            onPecah = { onPecah(baris.tugas.id) },
            onSelesai = { onEvent(TugasEvent.Selesaikan(baris.tugas.id)) },
        )
    }
}

@Composable
private fun TugasSelesai(judul: List<String>) {
    if (judul.isEmpty()) return
    Text("Selesai", style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding(top = 8.dp))
    judul.forEach {
        Text(
            it,
            style = MaterialTheme.typography.bodyMedium,
            color = Warna.onSurfaceMuted,
            textDecoration = TextDecoration.LineThrough,
        )
    }
}

@Composable
private fun KartuTugas(baris: BarisTugas, zona: ZoneId, onPecah: () -> Unit, onSelesai: () -> Unit) {
    KartuPermukaan(Modifier.fillMaxWidth()) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(baris.tugas.judul, style = MaterialTheme.typography.titleMedium)
            Text(
                keteranganTenggat(baris, zona),
                style = MaterialTheme.typography.bodyMedium,
                color = Warna.onSurfaceMuted,
            )
            StatusWaktuKerja(baris)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                val labelPecah = if (baris.jamTerjadwal > 0) "Susun ulang" else "Pecah dan jadwalkan"
                TombolLembut(labelPecah, onPecah, Modifier.weight(1f))
                TombolSekunder("Selesai", onSelesai, ikon = Ikon.Centang)
            }
        }
    }
}

private fun keteranganTenggat(baris: BarisTugas, zona: ZoneId): String {
    val tugas = baris.tugas
    val tenggat = "Tenggat ${tugas.deadline.tanggal(zona).panjang()}, ${tugas.deadline.jamTeks(zona)}"
    val min = tugas.estimasiJamMin ?: return tenggat
    val maks = tugas.estimasiJamMaks ?: return tenggat
    return "$tenggat · perkiraan ${angkaJam(min)}–${angkaJam(maks)} jam"
}

@Composable
private fun StatusWaktuKerja(baris: BarisTugas) {
    when {
        baris.jamTerjadwal > 0 -> Text(
            "${angkaJam(baris.jamTerjadwal)} jam kerja sudah terjadwal.",
            style = MaterialTheme.typography.bodySmall,
            color = Warna.safe,
        )

        baris.tanpaSlotDekat -> KakiStatus(
            StatusPadat,
            Ikon.Segitiga,
            "Tenggat kurang dari 48 jam dan belum ada waktu kerja.",
        )
    }
}
