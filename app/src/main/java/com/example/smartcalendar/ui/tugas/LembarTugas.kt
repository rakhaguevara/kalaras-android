package com.example.smartcalendar.ui.tugas

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import com.example.smartcalendar.engine.HasilPenyusunan
import com.example.smartcalendar.engine.Prioritas
import com.example.smartcalendar.engine.angkaJam
import com.example.smartcalendar.ui.komponen.ChipPilih
import com.example.smartcalendar.ui.komponen.Ikon
import com.example.smartcalendar.ui.komponen.KakiStatus
import com.example.smartcalendar.ui.komponen.KepalaLembar
import com.example.smartcalendar.ui.komponen.KontrolSegmen
import com.example.smartcalendar.ui.komponen.Pegangan
import com.example.smartcalendar.ui.komponen.Pengatur
import com.example.smartcalendar.ui.komponen.TombolUtama
import com.example.smartcalendar.ui.komponen.durasiTeks
import com.example.smartcalendar.ui.komponen.label
import com.example.smartcalendar.ui.komponen.panjang
import com.example.smartcalendar.ui.komponen.rentangJam
import com.example.smartcalendar.ui.komponen.tanggal
import com.example.smartcalendar.ui.komponen.teks
import com.example.smartcalendar.ui.komponen.warnaInput
import com.example.smartcalendar.ui.theme.Bentuk
import com.example.smartcalendar.ui.theme.StatusPadat
import com.example.smartcalendar.ui.theme.Warna
import java.time.ZoneId

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun LembarBawah(judul: String, onTutup: () -> Unit, isi: @Composable ColumnScope.() -> Unit) {
    ModalBottomSheet(
        onDismissRequest = onTutup,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = Warna.surface,
        shape = Bentuk.lembar,
        dragHandle = { Pegangan() },
    ) {
        KepalaLembar(judul, onTutup)
        Column(
            Modifier
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 20.dp)
                .navigationBarsPadding()
                .imePadding(),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            content = isi,
        )
    }
}

/** Add or edit a task. Only the title and the deadline are required. */
@Composable
internal fun LembarFormTugas(form: FormTugas, onEvent: (TugasEvent) -> Unit) {
    fun ubah(perubahan: (FormTugas) -> FormTugas) = onEvent(TugasEvent.UbahForm(perubahan))

    LembarBawah(if (form.id == null) "Tugas baru" else "Ubah tugas", { onEvent(TugasEvent.TutupForm) }) {
        Isian("Judul", form.judul, { nilai -> ubah { it.copy(judul = nilai) } })
        Text("Tenggat", style = MaterialTheme.typography.labelLarge)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ChipPilih(form.tanggal.panjang(), false, { ubah { it.copy(pilihTanggal = true) } }, ikon = Ikon.Kalender)
            ChipPilih(form.jam.teks(), false, { ubah { it.copy(pilihJam = true) } }, ikon = Ikon.Jam)
        }
        Text("Prioritas", style = MaterialTheme.typography.labelLarge)
        KontrolSegmen(
            Prioritas.entries.reversed().map { it to it.label },
            form.prioritas,
            { nilai -> ubah { it.copy(prioritas = nilai) } },
            Modifier.fillMaxWidth(),
        )
        Isian("Mata kuliah (opsional)", form.mataKuliah, { nilai -> ubah { it.copy(mataKuliah = nilai) } })
        PengaturJam(form.estimasiJam) { selisih ->
            ubah { it.copy(estimasiJam = (it.estimasiJam + selisih).coerceAtLeast(0.0)) }
        }
        DaftarLangkahForm(form, onEvent)
        TombolUtama(
            "Simpan",
            { onEvent(TugasEvent.Simpan) },
            Modifier.fillMaxWidth(),
            aktif = form.judul.isNotBlank(),
        )
    }

    if (form.pilihTanggal) {
        DialogTanggal(
            form.tanggal,
            onTutup = { ubah { it.copy(pilihTanggal = false) } },
            onPilih = { nilai -> ubah { it.copy(tanggal = nilai, pilihTanggal = false) } },
        )
    }
    if (form.pilihJam) {
        DialogJam(
            form.jam,
            onTutup = { ubah { it.copy(pilihJam = false) } },
            onPilih = { nilai -> ubah { it.copy(jam = nilai, pilihJam = false) } },
        )
    }
}

@Composable
private fun Isian(
    label: String,
    nilai: String,
    onUbah: (String) -> Unit,
    onSelesai: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    OutlinedTextField(
        value = nilai,
        onValueChange = onUbah,
        label = { Text(label) },
        singleLine = true,
        textStyle = MaterialTheme.typography.bodyLarge,
        shape = Bentuk.md,
        colors = warnaInput(),
        keyboardOptions = KeyboardOptions(
            capitalization = KeyboardCapitalization.Sentences,
            imeAction = if (onSelesai == null) ImeAction.Next else ImeAction.Done,
        ),
        keyboardActions = KeyboardActions(onDone = { onSelesai?.invoke() }),
        modifier = modifier.fillMaxWidth(),
    )
}

@Composable
private fun PengaturJam(jam: Double, onGeser: (Double) -> Unit) {
    Pengatur(
        "Perkiraan durasi",
        if (jam > 0) "${angkaJam(jam)} jam" else "Belum diisi",
        null,
        onKurang = { onGeser(-LANGKAH_JAM) },
        onTambah = { onGeser(LANGKAH_JAM) },
    )
}

@Composable
private fun DaftarLangkahForm(form: FormTugas, onEvent: (TugasEvent) -> Unit) {
    Text("Langkah", style = MaterialTheme.typography.labelLarge)
    form.langkah.forEach { langkah ->
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(langkah.judul, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
            IconButton({
                onEvent(
                    TugasEvent.UbahForm { it.copy(langkah = it.langkah.filter { lain -> lain.id != langkah.id }) },
                )
            }) { Icon(Ikon.Tutup, contentDescription = "Hapus langkah ${langkah.judul}") }
        }
    }
    Row(verticalAlignment = Alignment.CenterVertically) {
        Isian(
            "Tambah langkah",
            form.langkahBaru,
            { nilai -> onEvent(TugasEvent.UbahForm { it.copy(langkahBaru = nilai) }) },
            onSelesai = { onEvent(TugasEvent.TambahLangkah) },
            modifier = Modifier.weight(1f),
        )
        IconButton({ onEvent(TugasEvent.TambahLangkah) }, enabled = form.langkahBaru.isNotBlank()) {
            Icon(Ikon.Tambah, contentDescription = "Masukkan langkah")
        }
    }
}

/** The proposed time; nothing enters the calendar before "Pakai waktu ini". */
@Composable
internal fun LembarCariWaktu(cari: CariWaktu, zona: ZoneId, onEvent: (TugasEvent) -> Unit) {
    LembarBawah(cari.tugas.judul, { onEvent(TugasEvent.TutupCari) }) {
        PengaturJam(cari.jam) { onEvent(TugasEvent.UbahJamCari(it)) }
        when (val hasil = cari.hasil) {
            null -> Text("Isi dulu kira-kira butuh berapa jam.", style = MaterialTheme.typography.bodyLarge)

            is HasilPenyusunan.Rencana -> {
                hasil.blok.sortedBy { it.mulai }.forEach { blok ->
                    Column {
                        Text(blok.mulai.tanggal(zona).panjang(), style = MaterialTheme.typography.titleMedium)
                        Text(
                            rentangJam(blok.mulai, blok.selesai, zona),
                            style = MaterialTheme.typography.bodyLarge,
                            color = Warna.onSurfaceMuted,
                        )
                    }
                }
                TombolUtama("Pakai waktu ini", { onEvent(TugasEvent.PakaiWaktu) }, Modifier.fillMaxWidth())
            }

            is HasilPenyusunan.TidakMuat -> KakiStatus(
                StatusPadat,
                Ikon.Segitiga,
                "Kurang ${durasiTeks(hasil.kekuranganJam)} waktu kosong sebelum tenggat. " +
                    "Kurangi durasinya atau mundurkan tenggat.",
            )
        }
    }
}
