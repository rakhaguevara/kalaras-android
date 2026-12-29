package com.example.smartcalendar.ui.tugas

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.smartcalendar.ui.komponen.ChipPilih
import com.example.smartcalendar.ui.komponen.Ikon
import com.example.smartcalendar.ui.komponen.TombolTeks
import com.example.smartcalendar.ui.komponen.panjang
import com.example.smartcalendar.ui.komponen.tanggal
import com.example.smartcalendar.ui.komponen.teks
import com.example.smartcalendar.ui.komponen.warnaInput
import com.example.smartcalendar.ui.theme.Bentuk
import com.example.smartcalendar.ui.theme.Warna
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneOffset

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun DialogTambahTugas(form: FormTugas, onEvent: (TugasEvent) -> Unit) {
    AlertDialog(
        onDismissRequest = { onEvent(TugasEvent.TutupForm) },
        title = { Text("Tambah tugas") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                IsianJudul(form.judul, onEvent)
                Text("Tenggat", style = MaterialTheme.typography.labelLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ChipPilih(form.tanggal.panjang(), false, {
                        onEvent(TugasEvent.BukaPilihTanggal)
                    }, ikon = Ikon.Kalender)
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
        DialogTanggal(form.tanggal, onTutup = {
            onEvent(TugasEvent.TutupPemilih)
        }, onPilih = { onEvent(TugasEvent.PilihTanggal(it)) })
    }
    if (form.pilihJam) DialogJam(form.jam, onEvent)
}

/** Material date picker; its millis are UTC midnight of the picked date. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun DialogTanggal(awal: LocalDate, onTutup: () -> Unit, onPilih: (LocalDate) -> Unit) {
    val state =
        rememberDatePickerState(
            initialSelectedDateMillis = awal.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli(),
        )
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

@Composable
private fun IsianJudul(judul: String, onEvent: (TugasEvent) -> Unit) {
    OutlinedTextField(
        value = judul,
        onValueChange = { onEvent(TugasEvent.UbahJudul(it)) },
        label = { Text("Judul") },
        supportingText = if (judul.isBlank()) ({ Text("Judul wajib diisi.") }) else null,
        singleLine = true,
        textStyle = MaterialTheme.typography.bodyLarge,
        shape = Bentuk.md,
        colors = warnaInput(),
        modifier = Modifier.fillMaxWidth(),
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DialogJam(awal: LocalTime, onEvent: (TugasEvent) -> Unit) {
    val state = rememberTimePickerState(awal.hour, awal.minute, is24Hour = true)
    AlertDialog(
        onDismissRequest = { onEvent(TugasEvent.TutupPemilih) },
        text = { TimePicker(state = state) },
        confirmButton = {
            TombolTeks("Pakai", { onEvent(TugasEvent.PilihJam(LocalTime.of(state.hour, state.minute))) })
        },
        dismissButton = { TombolTeks("Batal", { onEvent(TugasEvent.TutupPemilih) }) },
        containerColor = Warna.surface,
    )
}
