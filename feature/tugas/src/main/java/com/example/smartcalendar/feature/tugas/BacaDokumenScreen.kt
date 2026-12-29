package com.example.smartcalendar.feature.tugas

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.smartcalendar.core.mvvm.KumpulkanEfek
import com.example.smartcalendar.core.ui.komponen.BlokAi
import com.example.smartcalendar.core.ui.komponen.ChipPilih
import com.example.smartcalendar.core.ui.komponen.Ikon
import com.example.smartcalendar.core.ui.komponen.KerangkaAi
import com.example.smartcalendar.core.ui.komponen.TombolSekunder
import com.example.smartcalendar.core.ui.komponen.TombolUtama
import com.example.smartcalendar.core.ui.komponen.panjang
import com.example.smartcalendar.core.ui.komponen.teks
import com.example.smartcalendar.core.ui.theme.Bentuk
import com.example.smartcalendar.core.ui.theme.Warna
import com.example.smartcalendar.domain.ai.JenisTanggal
import com.example.smartcalendar.domain.ai.TanggalPenting
import java.time.LocalDate
import kotlin.math.roundToInt
import org.koin.compose.viewmodel.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BacaDokumenRoute(onSelesai: (String?) -> Unit) {
    val vm: BacaDokumenViewModel = koinViewModel()
    val state by vm.state.collectAsStateWithLifecycle()
    KumpulkanEfek(vm.efek) { efek ->
        when (efek) {
            is BacaEfek.Selesai -> onSelesai(efek.pesan)
        }
    }
    BacaDokumenScreen(state, vm::onEvent, onKembali = { onSelesai(null) })
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun BacaDokumenScreen(state: BacaUiState, onEvent: (BacaEvent) -> Unit, onKembali: () -> Unit) {

    Scaffold(
        containerColor = Warna.background,
        topBar = {
            TopAppBar(
                title = { Text("Baca poster", style = MaterialTheme.typography.titleLarge) },
                navigationIcon = { IconButton(onClick = onKembali) { Icon(Ikon.Kiri, contentDescription = "Kembali") } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Warna.background),
            )
        },
        bottomBar = {
            if (state.tahap == TahapBaca.TINJAU) {
                Column(Modifier.background(Warna.surface).navigationBarsPadding().padding(horizontal = 16.dp, vertical = 12.dp)) {
                    TombolUtama(
                        if (state.dipilih.isEmpty()) "Pilih tanggal dulu" else "Masukkan ${state.dipilih.size} tanggal sebagai tenggat",
                        { onEvent(BacaEvent.Masukkan) },
                        Modifier.fillMaxWidth(),
                        aktif = state.dipilih.isNotEmpty(),
                    )
                }
            }
        },
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            when (state.tahap) {
                TahapBaca.AWAL, TahapBaca.GAGAL -> Awal(state, { onEvent(BacaEvent.BacaContoh) })
                TahapBaca.MEMBACA -> KerangkaAi("AI sedang membaca poster…", baris = 5)
                TahapBaca.TINJAU -> Tinjau(state, { onEvent(BacaEvent.Pilih(it)) }, onIsiTanggal = { onEvent(BacaEvent.BukaPilihTanggal(it)) })
            }
        }
    }

    state.mengisiTanggal?.let { i ->
        DialogTanggal(
            awal = state.tanggalAkhir(i) ?: state.hariIni,
            onTutup = { onEvent(BacaEvent.TutupPilihTanggal) },
            onPilih = { onEvent(BacaEvent.IsiTanggal(i, it)) },
        )
    }
}

@Composable
private fun Awal(ui: BacaUiState, onContoh: () -> Unit) {
    Text("Dari poster ke tanggal penting", style = MaterialTheme.typography.headlineMedium)
    Text(
        "AI membaca nama acara dan tanggal penting (pendaftaran, pengumpulan, final) beserta sumber dan tingkat keyakinannya. " +
            "Kamu meninjau dan memilih; tidak ada yang masuk kalender sebelum dipilih.",
        style = MaterialTheme.typography.bodyMedium,
        color = Warna.onSurfaceMuted,
    )
    if (ui.tahap == TahapBaca.GAGAL) {
        Text(
            "Poster belum bisa dibaca. Coba lagi, atau tambah tenggat secara manual dari layar Tugas.",
            style = MaterialTheme.typography.bodyMedium,
            color = Warna.onCautionContainer,
            modifier = Modifier.fillMaxWidth().clip(Bentuk.md).background(Warna.cautionContainer).padding(12.dp),
        )
    }
    TombolUtama("Pakai poster contoh", onContoh, Modifier.fillMaxWidth())
    TombolSekunder("Pilih gambar atau PDF", {}, Modifier.fillMaxWidth(), ikon = Ikon.Dokumen, aktif = false)
    Text(
        if (ui.modeDemo) {
            "Unggah berkas butuh koneksi ke layanan AI dan belum aktif di mode demo. Poster contoh memakai respons tersimpan."
        } else {
            "Gambar atau PDF dikirim ke layanan AI hanya untuk dibaca, lalu tidak disimpan."
        },
        style = MaterialTheme.typography.bodySmall,
        color = Warna.onSurfaceMuted,
    )
}

@Composable
private fun Tinjau(ui: BacaUiState, onPilih: (Int) -> Unit, onIsiTanggal: (Int) -> Unit) {
    val hasil = ui.hasil ?: return
    Text(hasil.namaAcara ?: "Acara tanpa nama", style = MaterialTheme.typography.headlineMedium)
    hasil.penyelenggara?.let { Text(it, style = MaterialTheme.typography.bodyMedium, color = Warna.onSurfaceMuted) }
    BlokAi("Draf dari AI") {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("Periksa dulu sebelum disimpan. Pilih tanggal yang mau dijadikan tenggat.", style = MaterialTheme.typography.bodyMedium, color = Warna.onAiContainer)
            hasil.perluKonfirmasi.forEach { Text("• $it", style = MaterialTheme.typography.bodySmall, color = Warna.onAiContainer) }
            if (hasil.dibuang > 0) {
                Text(
                    "${hasil.dibuang} tanggal dibuang karena tidak valid (misalnya rentang terbalik).",
                    style = MaterialTheme.typography.bodySmall,
                    color = Warna.onAiContainer,
                )
            }
        }
    }
    hasil.tanggal.forEachIndexed { i, t ->
        BarisTanggal(
            t = t,
            tanggalIsian = ui.tanggalIsian[i],
            dipilih = i in ui.dipilih,
            bisaDipilih = ui.bisaDipilih(i),
            onPilih = { onPilih(i) },
            onIsiTanggal = { onIsiTanggal(i) },
        )
    }
}

@Composable
private fun BarisTanggal(
    t: TanggalPenting,
    tanggalIsian: LocalDate?,
    dipilih: Boolean,
    bisaDipilih: Boolean,
    onPilih: () -> Unit,
    onIsiTanggal: () -> Unit,
) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(Bentuk.lg)
            .background(Warna.surface)
            .border(1.dp, if (dipilih) Warna.primary else Warna.outline, Bentuk.lg)
            .clickable(enabled = bisaDipilih, role = Role.Checkbox, onClick = onPilih)
            .padding(12.dp),
    ) {
        Checkbox(
            checked = dipilih,
            onCheckedChange = { onPilih() },
            enabled = bisaDipilih,
            colors = CheckboxDefaults.colors(checkedColor = Warna.primary),
        )
        Spacer(Modifier.width(4.dp))
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(t.jenis.label.uppercase(), style = MaterialTheme.typography.labelSmall, color = Warna.onSurfaceMuted)
            Text(t.judul, style = MaterialTheme.typography.titleMedium)
            val mulai = t.mulai
            val selesai = t.selesai
            val tanggal = when {
                tanggalIsian != null -> "${tanggalIsian.panjang()} (diisi sendiri)"
                mulai == null -> null
                selesai != null && selesai != mulai -> "${mulai.panjang()} – ${selesai.panjang()}"
                else -> mulai.panjang()
            }
            if (tanggal != null) {
                Text(tanggal + (t.jam?.let { ", ${it.teks()}" } ?: ""), style = MaterialTheme.typography.bodyMedium)
            } else {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Ikon.Segitiga, contentDescription = null, tint = Warna.caution, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Tanggal belum terbaca", style = MaterialTheme.typography.bodyMedium, color = Warna.caution)
                }
            }
            if (t.mulai == null || t.perluKonfirmasi) {
                ChipPilih(if (tanggalIsian == null) "Isi tanggal" else "Ubah tanggal", false, onIsiTanggal, ikon = Ikon.Kalender)
            }
            val yakin = (t.keyakinan * 100).roundToInt()
            Text(
                "Keyakinan $yakin% · ${t.sumber}",
                style = MaterialTheme.typography.bodySmall,
                color = if (t.keyakinan < AMBANG_RAGU) Warna.caution else Warna.ai,
            )
        }
    }
}

private val JenisTanggal.label: String
    get() = when (this) {
        JenisTanggal.PENDAFTARAN -> "Pendaftaran"
        JenisTanggal.PENGUMUMAN -> "Pengumuman"
        JenisTanggal.PENGUMPULAN -> "Pengumpulan"
        JenisTanggal.TECHNICAL_MEETING -> "Technical meeting"
        JenisTanggal.FINAL -> "Final"
        JenisTanggal.LAINNYA -> "Lainnya"
    }

/** Below this confidence the row is shown in caution color so the user looks twice. */
private const val AMBANG_RAGU = 0.7
