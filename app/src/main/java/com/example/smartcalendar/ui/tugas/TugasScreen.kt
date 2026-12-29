package com.example.smartcalendar.feature.tugas

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.smartcalendar.core.ui.komponen.ChipPilih
import com.example.smartcalendar.core.ui.komponen.Ikon
import com.example.smartcalendar.core.ui.komponen.KakiStatus
import com.example.smartcalendar.core.ui.komponen.KartuPermukaan
import com.example.smartcalendar.core.ui.komponen.LencanaAi
import com.example.smartcalendar.core.ui.komponen.TombolLembut
import com.example.smartcalendar.core.ui.komponen.TombolSekunder
import com.example.smartcalendar.core.ui.komponen.TombolTeks
import com.example.smartcalendar.core.ui.komponen.angkaJam
import com.example.smartcalendar.core.ui.komponen.jamTeks
import com.example.smartcalendar.core.ui.komponen.panjang
import com.example.smartcalendar.core.ui.komponen.tanggal
import com.example.smartcalendar.core.ui.komponen.teks
import com.example.smartcalendar.core.ui.komponen.warnaInput
import com.example.smartcalendar.core.ui.theme.Bentuk
import com.example.smartcalendar.core.ui.theme.StatusPadat
import com.example.smartcalendar.core.ui.theme.Warna
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZoneOffset
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun TugasRoute(
    onPecah: (String) -> Unit,
    onBacaPoster: () -> Unit,
) {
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
            .padding(top = 8.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("Tugas", style = MaterialTheme.typography.headlineLarge)

        KartuPermukaan(Modifier.fillMaxWidth(), onClick = onBacaPoster) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Ikon.Dokumen, contentDescription = null, tint = Warna.ai, modifier = Modifier.size(28.dp))
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text("Baca poster atau guidebook", style = MaterialTheme.typography.titleMedium)
                    Text("Ambil tanggal penting lomba atau acara, lalu pilih mana yang masuk kalender.", style = MaterialTheme.typography.bodySmall, color = Warna.onSurfaceMuted)
                }
                Spacer(Modifier.width(8.dp))
                LencanaAi("Baru")
            }
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Belum selesai", style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))
            TombolTeks("Tambah tugas", { onEvent(TugasEvent.BukaForm) })
        }
        if (state.belum.isEmpty()) {
            Text("Tidak ada tugas yang menunggu.", style = MaterialTheme.typography.bodyMedium, color = Warna.onSurfaceMuted)
        }
        state.belum.forEach { b -> KartuTugas(b, state.zona, onPecah = { onPecah(b.tugas.id) }, onSelesai = { onEvent(TugasEvent.Selesaikan(b.tugas.id)) }) }

        if (state.selesai.isNotEmpty()) {
            Text("Selesai", style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding(top = 8.dp))
            state.selesai.forEach { t ->
                Text(
                    t.judul,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Warna.onSurfaceMuted,
                    textDecoration = TextDecoration.LineThrough,
                )
            }
        }
    }

    state.form?.let { DialogTambahTugas(it, onEvent) }
}

@Composable
private fun KartuTugas(b: BarisTugas, zona: ZoneId, onPecah: () -> Unit, onSelesai: () -> Unit) {
    val t = b.tugas
    val min = t.estimasiJamMin
    val maks = t.estimasiJamMaks
    KartuPermukaan(Modifier.fillMaxWidth()) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(t.judul, style = MaterialTheme.typography.titleMedium)
            Text(
                "Tenggat ${t.deadline.tanggal(zona).panjang()}, ${t.deadline.jamTeks(zona)}" +
                    (if (min != null && maks != null) " · perkiraan ${angkaJam(min)}–${angkaJam(maks)} jam" else ""),
                style = MaterialTheme.typography.bodyMedium,
                color = Warna.onSurfaceMuted,
            )
            when {
                b.jamTerjadwal > 0 -> Text(
                    "${angkaJam(b.jamTerjadwal)} jam kerja sudah terjadwal.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Warna.safe,
                )
                b.tanpaSlotDekat -> KakiStatus(StatusPadat, Ikon.Segitiga, "Tenggat kurang dari 48 jam dan belum ada waktu kerja.")
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TombolLembut(if (b.jamTerjadwal > 0) "Susun ulang" else "Pecah dan jadwalkan", onPecah, Modifier.weight(1f))
                TombolSekunder("Selesai", onSelesai, ikon = Ikon.Centang)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DialogTambahTugas(form: FormTugas, onEvent: (TugasEvent) -> Unit) {
    AlertDialog(
        onDismissRequest = { onEvent(TugasEvent.TutupForm) },
        title = { Text("Tambah tugas") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = form.judul,
                    onValueChange = { onEvent(TugasEvent.UbahJudul(it)) },
                    label = { Text("Judul") },
                    supportingText = if (form.judul.isBlank()) ({ Text("Judul wajib diisi.") }) else null,
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyLarge,
                    shape = Bentuk.md,
                    colors = warnaInput(),
                    modifier = Modifier.fillMaxWidth(),
                )
                Text("Tenggat", style = MaterialTheme.typography.labelLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ChipPilih(form.tanggal.panjang(), false, { onEvent(TugasEvent.BukaPilihTanggal) }, ikon = Ikon.Kalender)
                    ChipPilih(form.jam.teks(), false, { onEvent(TugasEvent.BukaPilihJam) }, ikon = Ikon.Jam)
                }
            }
        },
        confirmButton = {
            TombolTeks("Simpan", { onEvent(TugasEvent.Simpan) })
        },
        dismissButton = { TombolTeks("Batal", { onEvent(TugasEvent.TutupForm) }) },
        containerColor = Warna.surface,
    )

    if (form.pilihTanggal) {
        DialogTanggal(form.tanggal, onTutup = { onEvent(TugasEvent.TutupPemilih) }, onPilih = { onEvent(TugasEvent.PilihTanggal(it)) })
    }
    if (form.pilihJam) {
        val state = rememberTimePickerState(form.jam.hour, form.jam.minute, is24Hour = true)
        AlertDialog(
            onDismissRequest = { onEvent(TugasEvent.TutupPemilih) },
            text = { TimePicker(state = state) },
            confirmButton = { TombolTeks("Pakai", { onEvent(TugasEvent.PilihJam(LocalTime.of(state.hour, state.minute))) }) },
            dismissButton = { TombolTeks("Batal", { onEvent(TugasEvent.TutupPemilih) }) },
            containerColor = Warna.surface,
        )
    }
}

/** Material date picker; its millis are UTC midnight of the picked date. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun DialogTanggal(awal: LocalDate, onTutup: () -> Unit, onPilih: (LocalDate) -> Unit) {
    val state = rememberDatePickerState(initialSelectedDateMillis = awal.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli())
    DatePickerDialog(
        onDismissRequest = onTutup,
        confirmButton = {
            TombolTeks("Pakai", {
                state.selectedDateMillis?.let { onPilih(Instant.ofEpochMilli(it).atZone(ZoneOffset.UTC).toLocalDate()) }
            })
        },
        dismissButton = { TombolTeks("Batal", onTutup) },
    ) { DatePicker(state = state) }
}
