package com.example.smartcalendar.ui.tugas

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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.smartcalendar.ui.komponen.ChipPilih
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
import com.example.smartcalendar.ui.komponen.teks
import com.example.smartcalendar.ui.tambah.warnaInput
import com.example.smartcalendar.ui.theme.Bentuk
import com.example.smartcalendar.ui.theme.StatusPadat
import com.example.smartcalendar.ui.theme.Warna
import org.koin.compose.viewmodel.koinViewModel
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZoneOffset

@Composable
fun TugasScreen(
    onPecah: (String) -> Unit,
    onBacaPoster: () -> Unit,
    vm: TugasViewModel = koinViewModel(),
) {
    val ui by vm.ui.collectAsStateWithLifecycle()
    var tambah by remember { mutableStateOf(false) }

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
            TombolTeks("Tambah tugas", { tambah = true })
        }
        if (ui.belum.isEmpty()) {
            Text("Tidak ada tugas yang menunggu.", style = MaterialTheme.typography.bodyMedium, color = Warna.onSurfaceMuted)
        }
        ui.belum.forEach { b -> KartuTugas(b, ui.zona, onPecah = { onPecah(b.tugas.id) }, onSelesai = { vm.selesai(b.tugas.id) }) }

        if (ui.selesai.isNotEmpty()) {
            Text("Selesai", style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding(top = 8.dp))
            ui.selesai.forEach { t ->
                Text(
                    t.judul,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Warna.onSurfaceMuted,
                    textDecoration = TextDecoration.LineThrough,
                )
            }
        }
    }

    if (tambah) DialogTambahTugas(ui.zona, ui.sekarang, onTutup = { tambah = false }, onSimpan = { j, t -> vm.tambah(j, t); tambah = false })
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
private fun DialogTambahTugas(zona: ZoneId, sekarang: Instant, onTutup: () -> Unit, onSimpan: (String, Instant) -> Unit) {
    var judul by remember { mutableStateOf("") }
    var tanggal by remember { mutableStateOf(sekarang.tanggal(zona).plusDays(3)) }
    var jam by remember { mutableStateOf(LocalTime.of(23, 59)) }
    var pilihTanggal by remember { mutableStateOf(false) }
    var pilihJam by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onTutup,
        title = { Text("Tambah tugas") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = judul,
                    onValueChange = { judul = it },
                    label = { Text("Judul") },
                    supportingText = if (judul.isBlank()) ({ Text("Judul wajib diisi.") }) else null,
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyLarge,
                    shape = Bentuk.md,
                    colors = warnaInput(),
                    modifier = Modifier.fillMaxWidth(),
                )
                Text("Tenggat", style = MaterialTheme.typography.labelLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ChipPilih(tanggal.panjang(), false, { pilihTanggal = true }, ikon = Ikon.Kalender)
                    ChipPilih(jam.teks(), false, { pilihJam = true }, ikon = Ikon.Jam)
                }
            }
        },
        confirmButton = {
            TombolTeks("Simpan", {
                if (judul.isNotBlank()) onSimpan(judul, tanggal.atTime(jam).atZone(zona).toInstant())
            })
        },
        dismissButton = { TombolTeks("Batal", onTutup) },
        containerColor = Warna.surface,
    )

    if (pilihTanggal) {
        DialogTanggal(tanggal, onTutup = { pilihTanggal = false }, onPilih = { tanggal = it; pilihTanggal = false })
    }
    if (pilihJam) {
        val state = rememberTimePickerState(jam.hour, jam.minute, is24Hour = true)
        AlertDialog(
            onDismissRequest = { pilihJam = false },
            text = { TimePicker(state = state) },
            confirmButton = { TombolTeks("Pakai", { jam = LocalTime.of(state.hour, state.minute); pilihJam = false }) },
            dismissButton = { TombolTeks("Batal", { pilihJam = false }) },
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
