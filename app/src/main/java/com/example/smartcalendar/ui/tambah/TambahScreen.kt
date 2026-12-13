package com.example.smartcalendar.ui.tambah

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.smartcalendar.engine.KategoriAcara
import com.example.smartcalendar.ui.komponen.BlokAi
import com.example.smartcalendar.ui.komponen.ChipPilih
import com.example.smartcalendar.ui.komponen.HARI_SINGKAT
import com.example.smartcalendar.ui.komponen.Ikon
import com.example.smartcalendar.ui.komponen.KartuPermukaan
import com.example.smartcalendar.ui.komponen.KerangkaAi
import com.example.smartcalendar.ui.komponen.LencanaAi
import com.example.smartcalendar.ui.komponen.TombolSekunder
import com.example.smartcalendar.ui.komponen.TombolTeks
import com.example.smartcalendar.ui.komponen.TombolUtama
import com.example.smartcalendar.ui.komponen.label
import com.example.smartcalendar.ui.komponen.teks
import com.example.smartcalendar.ui.theme.Bentuk
import com.example.smartcalendar.ui.theme.Warna
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf
import java.time.DayOfWeek
import java.time.LocalTime
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TambahScreen(
    drafId: String?,
    onSelesai: (String?) -> Unit,
    vm: TambahViewModel = koinViewModel(key = "tambah-$drafId") { parametersOf(drafId.orEmpty()) },
) {
    val ui by vm.ui.collectAsStateWithLifecycle()

    LaunchedEffect(ui.selesai) { ui.selesai?.let { onSelesai(it) } }

    val kembali: () -> Unit = {
        when (ui.tahap) {
            Tahap.TULIS, Tahap.MEMBACA -> onSelesai(null)
            Tahap.PERIKSA -> vm.kembaliKeTulis()
            Tahap.MENGHITUNG, Tahap.KEPUTUSAN -> if (ui.form.isEmpty()) onSelesai(null) else vm.kembaliKePeriksa()
        }
    }
    BackHandler(onBack = kembali)

    val judul = when (ui.tahap) {
        Tahap.TULIS, Tahap.MEMBACA -> "Tambah kegiatan"
        Tahap.PERIKSA -> "Periksa draf"
        Tahap.MENGHITUNG, Tahap.KEPUTUSAN -> "Dampak kegiatan"
    }

    Scaffold(
        containerColor = Warna.background,
        topBar = {
            TopAppBar(
                title = { Text(judul, style = MaterialTheme.typography.titleLarge) },
                navigationIcon = {
                    IconButton(onClick = kembali) { Icon(Ikon.Kiri, contentDescription = "Kembali") }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Warna.background),
            )
        },
        bottomBar = {
            Column(
                Modifier
                    .background(Warna.surface)
                    .navigationBarsPadding()
                    .imePadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                when (ui.tahap) {
                    Tahap.TULIS -> {
                        TombolUtama("Baca kalimat", vm::ekstrak, Modifier.fillMaxWidth(), aktif = ui.teks.isNotBlank())
                        TombolTeks("Isi manual", vm::isiManual, Modifier.fillMaxWidth())
                    }
                    Tahap.PERIKSA -> {
                        val lengkap = ui.form.isNotEmpty() && ui.form.all { it.lengkap }
                        if (!lengkap) {
                            Text(
                                "Lengkapi judul, kategori, hari, dan jam dulu.",
                                style = MaterialTheme.typography.bodySmall,
                                color = Warna.onSurfaceMuted,
                            )
                        }
                        TombolUtama("Hitung dampaknya", vm::hitungDampak, Modifier.fillMaxWidth(), aktif = lengkap)
                    }
                    Tahap.KEPUTUSAN -> {
                        TombolUtama("Simpan ke kalender", { vm.simpan(aktif = true) }, Modifier.fillMaxWidth())
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            TombolSekunder("Simpan sebagai draf", { vm.simpan(aktif = false) }, Modifier.weight(1f))
                            TombolTeks("Batal", { onSelesai(null) })
                        }
                    }
                    Tahap.MEMBACA, Tahap.MENGHITUNG -> Unit
                }
            }
        },
    ) { padding ->
        val gulir = rememberScrollState()
        // A new result (first calculation or after picking a slot) starts at the decision, not mid-page.
        LaunchedEffect(ui.hasil, ui.tahap) { gulir.scrollTo(0) }
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(gulir)
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            when (ui.tahap) {
                Tahap.TULIS -> LangkahTulis(ui, vm)
                Tahap.MEMBACA -> {
                    Text("“${ui.teks}”", style = MaterialTheme.typography.bodyLarge, color = Warna.onSurfaceMuted)
                    KerangkaAi()
                }
                Tahap.PERIKSA -> LangkahPeriksa(ui, vm)
                Tahap.MENGHITUNG -> {
                    Text("Menghitung bentrok dan skor beban…", style = MaterialTheme.typography.bodyLarge, color = Warna.onSurfaceMuted)
                }
                Tahap.KEPUTUSAN -> ui.hasil?.let { KartuKeputusan(ui, it, vm::pakaiSlot, vm::koreksi) }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun LangkahTulis(ui: TambahUi, vm: TambahViewModel) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text("Tulis satu kalimat", style = MaterialTheme.typography.headlineMedium, modifier = Modifier.weight(1f))
        LencanaAi("Baru")
    }
    Text(
        "Sebut nama kegiatan, hari, dan jam. AI mengubahnya jadi draf yang kamu periksa sebelum disimpan.",
        style = MaterialTheme.typography.bodyMedium,
        color = Warna.onSurfaceMuted,
    )
    OutlinedTextField(
        value = ui.teks,
        onValueChange = vm::ubahTeks,
        modifier = Modifier.fillMaxWidth(),
        minLines = 3,
        textStyle = MaterialTheme.typography.bodyLarge,
        placeholder = { Text("Misalnya: rapat divisi Rabu jam 7 malam, 2 jam") },
        shape = Bentuk.md,
        colors = warnaInput(),
    )
    if (ui.contoh.isNotEmpty()) {
        Text("Contoh kalimat", style = MaterialTheme.typography.labelLarge, color = Warna.onSurfaceMuted)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            ui.contoh.forEach { c -> ChipPilih(c, terpilih = ui.teks == c, onClick = { vm.ubahTeks(c) }) }
        }
    }
    Text(
        if (ui.modeDemo) {
            "Mode demo: kalimat dibaca dari respons contoh yang tersimpan di aplikasi dan tidak dikirim ke layanan AI."
        } else {
            "Kalimat ini dikirim ke layanan AI hanya untuk dibaca menjadi draf. Jadwalmu yang lain tidak ikut dikirim."
        },
        style = MaterialTheme.typography.bodySmall,
        color = Warna.onSurfaceMuted,
    )
}

@Composable
private fun LangkahPeriksa(ui: TambahUi, vm: TambahViewModel) {
    if (ui.dariAi) {
        BlokAi("Draf dari AI") {
            Text(
                "Periksa dulu sebelum disimpan. Bagian bertanda perlu dicek belum jelas dari kalimatmu.",
                style = MaterialTheme.typography.bodyMedium,
                color = Warna.onAiContainer,
            )
        }
    } else if (ui.pesanAi != null) {
        Text(
            ui.pesanAi,
            style = MaterialTheme.typography.bodyMedium,
            color = Warna.onCautionContainer,
            modifier = Modifier.fillMaxWidth().clip(Bentuk.md).background(Warna.cautionContainer).padding(12.dp),
        )
    }
    ui.form.forEach { f -> KartuForm(f, ui.dariAi) { bidang, ubah -> vm.ubahForm(f.id, bidang, ubah) } }
}

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
private fun KartuForm(f: FormDraf, dariAi: Boolean, ubah: (String, (FormDraf) -> FormDraf) -> Unit) {
    var pilihJam by remember { mutableStateOf<String?>(null) }

    KartuPermukaan(Modifier.fillMaxWidth()) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            if (dariAi && f.keyakinan != null) {
                Text(
                    "Keyakinan AI ${(f.keyakinan * 100).roundToInt()}%" + (f.catatan?.let { " · $it" } ?: ""),
                    style = MaterialTheme.typography.bodySmall,
                    color = Warna.ai,
                )
            }
            Bidang("Judul", "judul" in f.perluCek) {
                OutlinedTextField(
                    value = f.judul,
                    onValueChange = { v -> ubah("judul") { it.copy(judul = v) } },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyLarge,
                    shape = Bentuk.md,
                    colors = warnaInput(),
                )
            }
            Bidang("Kategori", "kategori" in f.perluCek) {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    KategoriAcara.entries.filter { it != KategoriAcara.TUGAS }.forEach { k ->
                        ChipPilih(k.label, f.kategori == k, { ubah("kategori") { it.copy(kategori = k) } })
                    }
                }
            }
            Bidang("Hari", "hari" in f.perluCek || "aturan_ulang" in f.perluCek) {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    DayOfWeek.entries.forEach { d ->
                        ChipPilih(HARI_SINGKAT.getValue(d), d in f.hari, {
                            ubah("hari") { it.copy(hari = if (d in it.hari) it.hari - d else it.hari + d) }
                        })
                    }
                }
                Row(Modifier.padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("Ulangi tiap minggu", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                    Switch(
                        checked = f.ulang,
                        onCheckedChange = { v -> ubah("aturan_ulang") { it.copy(ulang = v) } },
                        colors = SwitchDefaults.colors(checkedTrackColor = Warna.primary),
                    )
                }
            }
            Bidang("Jam", "jam" in f.perluCek) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ChipPilih("Mulai ${f.jamMulai?.teks() ?: "--.--"}", false, { pilihJam = "mulai" }, ikon = Ikon.Jam)
                    ChipPilih("Selesai ${f.jamSelesai?.teks() ?: "--.--"}", false, { pilihJam = "selesai" }, ikon = Ikon.Jam)
                }
                if (f.jamMulai != null && f.jamSelesai != null && !f.jamSelesai.isAfter(f.jamMulai) && f.jamSelesai != f.jamMulai) {
                    Text("Selesai keesokan harinya.", style = MaterialTheme.typography.bodySmall, color = Warna.onSurfaceMuted)
                }
            }
            Bidang("Lokasi (opsional)", "lokasi" in f.perluCek) {
                OutlinedTextField(
                    value = f.lokasi,
                    onValueChange = { v -> ubah("lokasi") { it.copy(lokasi = v) } },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyLarge,
                    shape = Bentuk.md,
                    colors = warnaInput(),
                )
                Text(
                    "Lokasi berbeda menambah waktu transit di hitungan jeda.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Warna.onSurfaceMuted,
                )
            }
        }
    }

    pilihJam?.let { bidang ->
        val awal = (if (bidang == "mulai") f.jamMulai else f.jamSelesai) ?: LocalTime.of(19, 0)
        val state = rememberTimePickerState(awal.hour, awal.minute, is24Hour = true)
        AlertDialog(
            onDismissRequest = { pilihJam = null },
            title = { Text(if (bidang == "mulai") "Jam mulai" else "Jam selesai") },
            text = { TimePicker(state = state) },
            confirmButton = {
                TombolTeks("Pakai", {
                    val t = LocalTime.of(state.hour, state.minute)
                    ubah("jam") { if (bidang == "mulai") it.copy(jamMulai = t) else it.copy(jamSelesai = t) }
                    pilihJam = null
                })
            },
            dismissButton = { TombolTeks("Batal", { pilihJam = null }) },
            containerColor = Warna.surface,
        )
    }
}

/** Field with a visible label above it; unclear AI fields get a caution marker in words. */
@Composable
private fun Bidang(label: String, perluCek: Boolean, isi: @Composable () -> Unit) {
    Column {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(label, style = MaterialTheme.typography.labelLarge, modifier = Modifier.weight(1f))
            if (perluCek) {
                Icon(Ikon.Segitiga, contentDescription = null, tint = Warna.caution, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("Perlu dicek", style = MaterialTheme.typography.labelSmall, color = Warna.caution)
            }
        }
        Spacer(Modifier.height(6.dp))
        isi()
    }
}

@Composable
internal fun warnaInput() = OutlinedTextFieldDefaults.colors(
    unfocusedBorderColor = Warna.outlineStrong,
    focusedBorderColor = Warna.primary,
    unfocusedContainerColor = Warna.surface,
    focusedContainerColor = Warna.surface,
)
