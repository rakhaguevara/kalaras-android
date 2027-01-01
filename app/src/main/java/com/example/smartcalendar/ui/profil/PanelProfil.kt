package com.example.smartcalendar.ui.profil

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import com.example.smartcalendar.data.Persona
import com.example.smartcalendar.data.Tema
import com.example.smartcalendar.engine.EngineConfig
import com.example.smartcalendar.engine.SuasanaPet
import com.example.smartcalendar.ui.komponen.BarisSaklar
import com.example.smartcalendar.ui.komponen.ChipPilih
import com.example.smartcalendar.ui.komponen.Ikon
import com.example.smartcalendar.ui.komponen.KepalaLembar
import com.example.smartcalendar.ui.komponen.KontrolSegmen
import com.example.smartcalendar.ui.komponen.Memuat
import com.example.smartcalendar.ui.komponen.PanggungKapibara
import com.example.smartcalendar.ui.komponen.Pegangan
import com.example.smartcalendar.ui.komponen.TombolSekunder
import com.example.smartcalendar.ui.komponen.TombolUtama
import com.example.smartcalendar.ui.komponen.warnaInput
import com.example.smartcalendar.ui.theme.Bentuk
import com.example.smartcalendar.ui.theme.Warna

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun PanelProfil(panel: Panel, state: ProfilUiState, onEvent: (ProfilEvent) -> Unit) {
    ModalBottomSheet(
        onDismissRequest = { onEvent(ProfilEvent.TutupPanel) },
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = Warna.surface,
        shape = Bentuk.lembar,
        dragHandle = { Pegangan() },
    ) {
        KepalaLembar(panel.judul) { onEvent(ProfilEvent.TutupPanel) }
        Column(
            Modifier
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 20.dp)
                .navigationBarsPadding()
                .imePadding(),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            when (panel) {
                Panel.IDENTITAS -> IsiIdentitas(state, onEvent)
                Panel.TEMA -> IsiTema(state.sesi.tema, onEvent)
                Panel.PENGINGAT -> IsiPengingat(state.sesi.pengingatAktif, onEvent)
                Panel.PET -> IsiPet(state.sesi.petTampil, onEvent)
                Panel.CONTOH -> IsiContoh(state.persona, onEvent)
                Panel.DATA -> IsiData(state, onEvent)
                Panel.SKOR -> IsiSkor()
                Panel.AKUN -> IsiAkun(state, onEvent)
            }
        }
    }
}

@Composable
private fun Isian(
    label: String,
    nilai: String,
    kapital: KeyboardCapitalization = KeyboardCapitalization.Words,
    onUbah: (String) -> Unit,
) {
    OutlinedTextField(
        value = nilai,
        onValueChange = onUbah,
        label = { Text(label) },
        singleLine = true,
        textStyle = MaterialTheme.typography.bodyLarge,
        shape = Bentuk.md,
        colors = warnaInput(),
        keyboardOptions = KeyboardOptions(capitalization = kapital),
        modifier = Modifier.fillMaxWidth(),
    )
}

@Composable
private fun IsiIdentitas(state: ProfilUiState, onEvent: (ProfilEvent) -> Unit) {
    Isian("Nama panggilan", state.isianNama) { onEvent(ProfilEvent.UbahNama(it)) }
    Isian("Program studi (opsional)", state.isianProdi) { onEvent(ProfilEvent.UbahProdi(it)) }
    TombolUtama(
        "Simpan",
        { onEvent(ProfilEvent.SimpanIdentitas) },
        Modifier.fillMaxWidth(),
        aktif = state.isianNama.isNotBlank(),
    )
}

internal val Tema.label: String
    get() = when (this) {
        Tema.PERANGKAT -> "Ikuti HP"
        Tema.TERANG -> "Terang"
        Tema.GELAP -> "Gelap"
    }

@Composable
private fun IsiTema(terpilih: Tema, onEvent: (ProfilEvent) -> Unit) {
    KontrolSegmen(Tema.entries.map { it to it.label }, terpilih, { onEvent(ProfilEvent.AturTema(it)) })
}

@Composable
private fun IsiPet(tampil: Boolean, onEvent: (ProfilEvent) -> Unit) {
    PanggungKapibara(SuasanaPet.SEGAR, Modifier.fillMaxWidth().height(180.dp).clip(Bentuk.lg))
    BarisSaklar("Tampilkan kapibara", "Ikut lelah saat harimu penuh", tampil) { onEvent(ProfilEvent.AturPet(it)) }
}

@Composable
private fun IsiContoh(terpilih: Persona, onEvent: (ProfilEvent) -> Unit) {
    Text(
        "Mengganti contoh memuat ulang kalender. Waktu demo berhenti di Senin 07.00 minggu ini.",
        style = MaterialTheme.typography.bodyMedium,
        color = Warna.onSurfaceMuted,
    )
    Persona.entries.forEach { persona ->
        ChipPilih(
            "${persona.nama}, ${persona.label.lowercase()}",
            terpilih == persona,
            { onEvent(ProfilEvent.PilihPersona(persona)) },
            Modifier.fillMaxWidth(),
        )
    }
    Text(terpilih.deskripsi, style = MaterialTheme.typography.bodyMedium)
    TombolSekunder("Kembalikan data contoh", { onEvent(ProfilEvent.Ulang) }, Modifier.fillMaxWidth())
}

/** The score formula with the weights the engine really uses. */
@Composable
private fun IsiSkor() {
    val bobot = listOf(
        EngineConfig.BOBOT_R to "jam terpakai dibagi kapasitas, termasuk tugas dan waktu tempuh",
        EngineConfig.BOBOT_J to "jeda antarkegiatan yang terlalu pendek",
        EngineConfig.BOBOT_M to "waktu tidur yang terpotong",
        EngineConfig.BOBOT_Q to "tugas dengan tenggat 2 hari lagi yang belum punya waktu",
    )
    Text("Skor hari, paling tinggi 100", style = MaterialTheme.typography.titleMedium)
    bobot.forEach { (nilai, arti) ->
        Text("${nilai.toInt()} untuk $arti", style = MaterialTheme.typography.bodyLarge)
    }
    HorizontalDivider(color = Warna.outline)
    Text("Skor minggu", style = MaterialTheme.typography.titleMedium)
    Text("Separuh dari hari terberat, separuh dari rata-rata 7 hari.", style = MaterialTheme.typography.bodyLarge)
    HorizontalDivider(color = Warna.outline)
    Text(
        "Di bawah ${EngineConfig.AMBANG_PADAT} ringan, mulai ${EngineConfig.AMBANG_PADAT} padat, " +
            "mulai ${EngineConfig.AMBANG_OVERLOAD} overload.",
        style = MaterialTheme.typography.bodyLarge,
    )
}

@Composable
private fun IsiData(state: ProfilUiState, onEvent: (ProfilEvent) -> Unit) {
    Text(
        "Jadwal, tugas, dan check-in hanya ada di aplikasi ini selama mode demo, dan kembali ke data contoh " +
            "saat aplikasi ditutup.",
        style = MaterialTheme.typography.bodyLarge,
    )
    HorizontalDivider(color = Warna.outline)
    Text("Hapus data jadwal", style = MaterialTheme.typography.titleMedium)
    Text(
        "Semua kegiatan, tugas, dan check-in hilang. Akunmu tetap ada.",
        style = MaterialTheme.typography.bodyMedium,
        color = Warna.onSurfaceMuted,
    )
    KonfirmasiHapus("Hapus data jadwal", state, onEvent) { onEvent(ProfilEvent.HapusData) }
}

@Composable
private fun IsiAkun(state: ProfilUiState, onEvent: (ProfilEvent) -> Unit) {
    TombolSekunder("Keluar", { onEvent(ProfilEvent.Keluar) }, Modifier.fillMaxWidth(), ikon = Ikon.Keluar)
    HorizontalDivider(color = Warna.outline)
    Text("Hapus akun", style = MaterialTheme.typography.titleMedium)
    Text(
        "Akun, profil, jadwal, dan tugasmu hilang selamanya.",
        style = MaterialTheme.typography.bodyMedium,
        color = Warna.onSurfaceMuted,
    )
    if (state.menghapus) {
        Memuat("Menghapus akun…")
    } else {
        KonfirmasiHapus("Hapus akun saya", state, onEvent) { onEvent(ProfilEvent.HapusAkun) }
    }
    state.galat?.let { Text(it, style = MaterialTheme.typography.bodyMedium, color = Warna.alert) }
}

/** Nothing is deleted until the word is typed out. */
@Composable
private fun KonfirmasiHapus(
    tombol: String,
    state: ProfilUiState,
    onEvent: (ProfilEvent) -> Unit,
    onHapus: () -> Unit,
) {
    Isian("Ketik $KATA_HAPUS untuk melanjutkan", state.isianHapus, KeyboardCapitalization.Characters) {
        onEvent(ProfilEvent.UbahIsianHapus(it))
    }
    Button(
        onHapus,
        Modifier.fillMaxWidth().heightIn(min = 48.dp),
        enabled = state.bolehHapus,
        shape = Bentuk.md,
        colors = ButtonDefaults.buttonColors(
            containerColor = Warna.alertContainer,
            contentColor = Warna.onAlertContainer,
        ),
    ) { Text(tombol, style = MaterialTheme.typography.labelLarge) }
}
