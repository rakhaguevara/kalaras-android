package com.example.smartcalendar.ui.tugas

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import com.example.smartcalendar.ui.komponen.TombolTeks
import com.example.smartcalendar.ui.theme.Warna
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneOffset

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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun DialogJam(awal: LocalTime, onTutup: () -> Unit, onPilih: (LocalTime) -> Unit) {
    val state = rememberTimePickerState(awal.hour, awal.minute, is24Hour = true)
    AlertDialog(
        onDismissRequest = onTutup,
        text = { TimePicker(state = state) },
        confirmButton = {
            TombolTeks("Pakai", { onPilih(LocalTime.of(state.hour, state.minute)) })
        },
        dismissButton = { TombolTeks("Batal", onTutup) },
        containerColor = Warna.surface,
    )
}
