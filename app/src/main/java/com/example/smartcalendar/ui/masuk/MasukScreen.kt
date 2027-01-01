package com.example.smartcalendar.ui.masuk

import androidx.activity.compose.BackHandler
import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.smartcalendar.engine.SuasanaPet
import com.example.smartcalendar.mvvm.KumpulkanEfek
import com.example.smartcalendar.ui.komponen.PanggungKapibara
import com.example.smartcalendar.ui.komponen.TombolSekunder
import com.example.smartcalendar.ui.komponen.TombolTeks
import com.example.smartcalendar.ui.komponen.TombolUtama
import com.example.smartcalendar.ui.komponen.warnaInput
import com.example.smartcalendar.ui.theme.Bentuk
import com.example.smartcalendar.ui.theme.Warna
import kotlinx.coroutines.launch
import org.koin.compose.viewmodel.koinViewModel

/** Email, Google, and phone number sign-in. Template layout: replace with the final design. */
@Composable
fun MasukRoute() {
    val vm: MasukViewModel = koinViewModel()
    val state by vm.state.collectAsStateWithLifecycle()
    val activity = LocalActivity.current
    val scope = rememberCoroutineScope()
    KumpulkanEfek(vm.efek) { efek ->
        if (activity == null) return@KumpulkanEfek
        when (efek) {
            MasukEfek.BukaGoogle -> scope.launch { vm.onEvent(pilihAkunGoogle(activity)) }
            is MasukEfek.KirimSms -> kirimKodeSms(activity, efek.nomor, vm::onEvent)
        }
    }
    MasukScreen(state, vm::onEvent)
}

@Composable
internal fun MasukScreen(state: MasukUiState, onEvent: (MasukEvent) -> Unit) {
    BackHandler(enabled = state.mode != ModeMasuk.MASUK) {
        val sebelumnya = if (state.mode == ModeMasuk.KODE) ModeMasuk.TELEPON else ModeMasuk.MASUK
        onEvent(MasukEvent.Buka(sebelumnya))
    }

    Column(
        Modifier
            .fillMaxSize()
            .background(Warna.background)
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        when (state.mode) {
            ModeMasuk.MASUK -> HalamanMasuk(state, onEvent)
            ModeMasuk.DAFTAR -> HalamanDaftar(state, onEvent)
            ModeMasuk.LUPA -> HalamanLupa(state, onEvent)
            ModeMasuk.TELEPON -> HalamanTelepon(state, onEvent)
            ModeMasuk.KODE -> HalamanKode(state, onEvent)
        }
    }
}

// Halaman masuk
@Composable
private fun HalamanMasuk(state: MasukUiState, onEvent: (MasukEvent) -> Unit) {
    PanggungKapibara(SuasanaPet.SEGAR, Modifier.fillMaxWidth().height(180.dp).clip(Bentuk.lg), lebar = 120.dp)
    Judul("Masuk")
    KolomEmail(state.email, onEvent)
    KolomSandi("Kata sandi", state.sandi, { onEvent(MasukEvent.IsiSandi(it)) }, onSelesai = {
        onEvent(MasukEvent.Kirim)
    })
    Pesan(state)
    TombolKirim("Masuk", state, onEvent)
    TombolTeks("Lupa kata sandi?", { onEvent(MasukEvent.Buka(ModeMasuk.LUPA)) })
    TombolSekunder(
        "Masuk dengan Google",
        { onEvent(MasukEvent.MasukGoogle) },
        Modifier.fillMaxWidth(),
        aktif = !state.memproses,
    )
    TombolSekunder(
        "Masuk dengan nomor HP",
        { onEvent(MasukEvent.Buka(ModeMasuk.TELEPON)) },
        Modifier.fillMaxWidth(),
        aktif = !state.memproses,
    )
    TombolTeks("Coba demo", { onEvent(MasukEvent.CobaDemo) })
    TombolTeks("Belum punya akun? Daftar", { onEvent(MasukEvent.Buka(ModeMasuk.DAFTAR)) })
}

// Halaman daftar
@Composable
private fun HalamanDaftar(state: MasukUiState, onEvent: (MasukEvent) -> Unit) {
    Judul("Buat akun")
    KolomEmail(state.email, onEvent)
    KolomSandi("Kata sandi", state.sandi, { onEvent(MasukEvent.IsiSandi(it)) })
    KolomSandi("Ulangi kata sandi", state.ulangiSandi, { onEvent(MasukEvent.IsiUlangiSandi(it)) }, onSelesai = {
        onEvent(MasukEvent.Kirim)
    })
    Pesan(state)
    TombolKirim("Daftar", state, onEvent)
    TombolTeks("Sudah punya akun? Masuk", { onEvent(MasukEvent.Buka(ModeMasuk.MASUK)) })
}

// Halaman lupa kata sandi
@Composable
private fun HalamanLupa(state: MasukUiState, onEvent: (MasukEvent) -> Unit) {
    Judul("Lupa kata sandi")
    Text(
        "Masukkan email akunmu untuk mengatur ulang kata sandi.",
        style = MaterialTheme.typography.bodyLarge,
        color = Warna.onSurfaceMuted,
    )
    KolomEmail(state.email, onEvent)
    Pesan(state)
    TombolKirim("Kirim tautan", state, onEvent)
    TombolTeks("Kembali ke halaman masuk", { onEvent(MasukEvent.Buka(ModeMasuk.MASUK)) })
}

// Halaman nomor HP
@Composable
private fun HalamanTelepon(state: MasukUiState, onEvent: (MasukEvent) -> Unit) {
    Judul("Masuk dengan nomor HP")
    Text(
        "Kami kirim kode lewat SMS ke nomormu.",
        style = MaterialTheme.typography.bodyLarge,
        color = Warna.onSurfaceMuted,
    )
    KolomAngka("Nomor HP", state.nomor, { onEvent(MasukEvent.IsiNomor(it)) }, KeyboardType.Phone) {
        onEvent(MasukEvent.Kirim)
    }
    Pesan(state)
    TombolKirim("Kirim kode", state, onEvent)
    TombolTeks("Kembali ke halaman masuk", { onEvent(MasukEvent.Buka(ModeMasuk.MASUK)) })
}

// Halaman kode SMS
@Composable
private fun HalamanKode(state: MasukUiState, onEvent: (MasukEvent) -> Unit) {
    Judul("Masukkan kode")
    Text(
        "6 angka dikirim ke ${nomorBaku(state.nomor)}.",
        style = MaterialTheme.typography.bodyLarge,
        color = Warna.onSurfaceMuted,
    )
    KolomAngka("Kode SMS", state.kode, { onEvent(MasukEvent.IsiKode(it)) }, KeyboardType.NumberPassword) {
        onEvent(MasukEvent.Kirim)
    }
    Pesan(state)
    TombolKirim("Masuk", state, onEvent)
    TombolTeks("Ganti nomor atau kirim ulang", { onEvent(MasukEvent.Buka(ModeMasuk.TELEPON)) })
}

@Composable
private fun KolomAngka(
    label: String,
    nilai: String,
    onUbah: (String) -> Unit,
    papanKetik: KeyboardType,
    onSelesai: () -> Unit,
) {
    OutlinedTextField(
        value = nilai,
        onValueChange = onUbah,
        label = { Text(label) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = papanKetik, imeAction = ImeAction.Done),
        keyboardActions = KeyboardActions(onDone = { onSelesai() }),
        shape = Bentuk.md,
        colors = warnaInput(),
        modifier = Modifier.fillMaxWidth(),
    )
}

/** Main button of a page; it waits while Firebase answers. */
@Composable
private fun TombolKirim(teks: String, state: MasukUiState, onEvent: (MasukEvent) -> Unit) {
    TombolUtama(
        if (state.memproses) "Memproses…" else teks,
        { onEvent(MasukEvent.Kirim) },
        Modifier.fillMaxWidth(),
        aktif = !state.memproses,
    )
}

@Composable
private fun Judul(teks: String) {
    Text(teks, style = MaterialTheme.typography.headlineLarge, color = Warna.ink)
}

/** Validation error or confirmation above the main button. */
@Composable
private fun Pesan(state: MasukUiState) {
    val teks = state.galat ?: state.info ?: return
    Text(
        teks,
        style = MaterialTheme.typography.bodyMedium,
        color = if (state.galat != null) Warna.alert else Warna.safe,
    )
}

@Composable
private fun KolomEmail(email: String, onEvent: (MasukEvent) -> Unit) {
    OutlinedTextField(
        value = email,
        onValueChange = { onEvent(MasukEvent.IsiEmail(it)) },
        label = { Text("Email") },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next),
        shape = Bentuk.md,
        colors = warnaInput(),
        modifier = Modifier.fillMaxWidth(),
    )
}

@Composable
private fun KolomSandi(label: String, sandi: String, onUbah: (String) -> Unit, onSelesai: (() -> Unit)? = null) {
    var terlihat by rememberSaveable { mutableStateOf(false) }
    OutlinedTextField(
        value = sandi,
        onValueChange = onUbah,
        label = { Text(label) },
        singleLine = true,
        visualTransformation = if (terlihat) VisualTransformation.None else PasswordVisualTransformation(),
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Password,
            imeAction = if (onSelesai == null) ImeAction.Next else ImeAction.Done,
        ),
        keyboardActions = KeyboardActions(onDone = { onSelesai?.invoke() }),
        trailingIcon = { TombolTeks(if (terlihat) "Tutup" else "Lihat", { terlihat = !terlihat }) },
        shape = Bentuk.md,
        colors = warnaInput(),
        modifier = Modifier.fillMaxWidth(),
    )
}
