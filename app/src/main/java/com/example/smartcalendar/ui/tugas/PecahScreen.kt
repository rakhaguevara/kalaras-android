package com.example.smartcalendar.ui.tugas

import com.example.smartcalendar.ui.komponen.Memuat
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.smartcalendar.engine.BlokKerja
import com.example.smartcalendar.engine.HasilPenyusunan
import com.example.smartcalendar.ui.komponen.BlokAi
import com.example.smartcalendar.ui.komponen.Ikon
import com.example.smartcalendar.ui.komponen.KakiStatus
import com.example.smartcalendar.ui.komponen.KartuPermukaan
import com.example.smartcalendar.ui.komponen.KerangkaAi
import com.example.smartcalendar.ui.komponen.TombolLembut
import com.example.smartcalendar.ui.komponen.TombolTeks
import com.example.smartcalendar.ui.komponen.TombolUtama
import com.example.smartcalendar.ui.komponen.angkaJam
import com.example.smartcalendar.ui.komponen.durasiTeks
import com.example.smartcalendar.ui.komponen.garisPutus
import com.example.smartcalendar.ui.komponen.jamTeks
import com.example.smartcalendar.ui.komponen.panjang
import com.example.smartcalendar.ui.komponen.rentangJam
import com.example.smartcalendar.ui.komponen.tanggal
import com.example.smartcalendar.ui.theme.Bentuk
import com.example.smartcalendar.ui.theme.StatusAman
import com.example.smartcalendar.ui.theme.StatusPadat
import com.example.smartcalendar.ui.theme.Warna
import com.example.smartcalendar.ui.theme.warna
import com.example.smartcalendar.engine.KategoriAcara
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf
import java.time.Duration
import java.time.ZoneId

/** F10: AI breaks the activity into steps, the user edits them, the engine places them backwards from the deadline. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PecahScreen(
    tugasId: String,
    onSelesai: (String?) -> Unit,
    vm: PecahViewModel = koinViewModel(key = "pecah-$tugasId") { parametersOf(tugasId) },
) {
    val ui by vm.ui.collectAsStateWithLifecycle()
    LaunchedEffect(ui.selesai) { ui.selesai?.let { onSelesai(it) } }

    Scaffold(
        containerColor = Warna.background,
        topBar = {
            TopAppBar(
                title = { Text("Pecah dan jadwalkan", style = MaterialTheme.typography.titleLarge) },
                navigationIcon = { IconButton(onClick = { onSelesai(null) }) { Icon(Ikon.Kiri, contentDescription = "Kembali") } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Warna.background),
            )
        },
        bottomBar = {
            if (!ui.memuat && ui.tugas != null) {
                Column(
                    Modifier.background(Warna.surface).navigationBarsPadding().padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    when (ui.hasil) {
                        null -> if (ui.menyusun) {
                            Memuat("Menyusun jadwal…")
                        } else {
                            TombolUtama("Susun jadwal", vm::susun, Modifier.fillMaxWidth(), aktif = ui.langkah.isNotEmpty())
                        }
                        is HasilPenyusunan.Rencana -> {
                            TombolUtama("Masukkan ke kalender", vm::masukkan, Modifier.fillMaxWidth())
                            TombolTeks("Ubah langkah", vm::ubahLangkah, Modifier.fillMaxWidth())
                        }
                        is HasilPenyusunan.TidakMuat -> TombolLembut("Ubah langkah", vm::ubahLangkah, Modifier.fillMaxWidth())
                    }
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
            val tugas = ui.tugas
            if (tugas == null) {
                Text("Tugas ini tidak ditemukan.", style = MaterialTheme.typography.bodyLarge)
                return@Column
            }
            Text(tugas.judul, style = MaterialTheme.typography.headlineMedium)
            Text(
                "Tenggat ${tugas.deadline.tanggal(ui.zona).panjang()}, ${tugas.deadline.jamTeks(ui.zona)}",
                style = MaterialTheme.typography.bodyMedium,
                color = Warna.onSurfaceMuted,
            )

            when {
                ui.memuat -> KerangkaAi("AI sedang memecah kegiatan…", baris = 4)
                ui.hasil == null -> DaftarLangkah(ui, vm)
                else -> HasilSusun(ui.hasil!!, ui)
            }
        }
    }
}

@Composable
private fun DaftarLangkah(ui: PecahUi, vm: PecahViewModel) {
    when (ui.sumber) {
        SumberLangkah.AI -> BlokAi("Langkah dari AI") {
            Text(
                "Durasi adalah perkiraan, diambil dari titik tengah rentang. Ubah atau hapus sebelum disusun." +
                    (ui.catatanAi?.let { " $it" } ?: ""),
                style = MaterialTheme.typography.bodyMedium,
                color = Warna.onAiContainer,
            )
        }
        SumberLangkah.CADANGAN -> Text(
            "AI belum bisa memecah kegiatan ini. Ini langkah umum dengan durasi awal; sesuaikan sebelum disusun.",
            style = MaterialTheme.typography.bodyMedium,
            color = Warna.onCautionContainer,
            modifier = Modifier.fillMaxWidth().clip(Bentuk.md).background(Warna.cautionContainer).padding(12.dp),
        )
    }

    ui.langkah.forEach { b ->
        KartuPermukaan(Modifier.fillMaxWidth(), padding = 12.dp) {
          Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(28.dp).clip(CircleShape).background(Warna.surfaceAlt), contentAlignment = Alignment.Center) {
                    Text("${b.langkah.urutan}", style = MaterialTheme.typography.labelLarge)
                }
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text(b.langkah.judul, style = MaterialTheme.typography.titleMedium)
                    if (b.estimasiMin != null && b.estimasiMaks != null) {
                        Text(
                            "Perkiraan AI ${angkaJam(b.estimasiMin)}–${angkaJam(b.estimasiMaks)} jam",
                            style = MaterialTheme.typography.bodySmall,
                            color = Warna.ai,
                        )
                    }
                }
                IconButton(onClick = { vm.hapus(b.langkah.id) }) { Icon(Ikon.Hapus, contentDescription = "Hapus langkah", tint = Warna.onSurfaceMuted) }
            }
            Row(Modifier.padding(top = 4.dp, start = 38.dp), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { vm.ubahDurasi(b.langkah.id, -0.5) }) { Icon(Ikon.Kurang, contentDescription = "Kurangi setengah jam") }
                Text(durasiTeks(b.langkah.durasiJam), style = MaterialTheme.typography.titleMedium)
                IconButton(onClick = { vm.ubahDurasi(b.langkah.id, 0.5) }) { Icon(Ikon.Tambah, contentDescription = "Tambah setengah jam") }
            }
          }
        }
    }
    Text(
        "Total ${angkaJam(ui.totalJam)} jam. Blok kerja 45 menit sampai 3 jam, disusun mundur dari tenggat dengan jeda satu hari, " +
            "di hari yang paling ringan, tanpa membuat hari mana pun overload.",
        style = MaterialTheme.typography.bodySmall,
        color = Warna.onSurfaceMuted,
    )
}

@Composable
private fun HasilSusun(hasil: HasilPenyusunan, ui: PecahUi) {
    when (hasil) {
        is HasilPenyusunan.Rencana -> {
            KakiStatus(
                StatusAman, Ikon.Aman,
                "Semua langkah muat sebelum tenggat. Blok di bawah masih draf sampai kamu masukkan.",
            )
            DaftarBlok(hasil.blok, ui.zona)
        }
        is HasilPenyusunan.TidakMuat -> {
            KakiStatus(
                StatusPadat, Ikon.Segitiga,
                "Belum muat: kurang ${angkaJam(hasil.kekuranganJam)} jam sebelum tenggat." +
                    (hasil.hariTerpadat?.let { " Hari terpadat: ${it.panjang()}." } ?: ""),
            )
            Text(
                "Tidak ada yang dipaksakan masuk. Pilihannya: kurangi durasi atau langkah, minta perpanjangan tenggat, " +
                    "atau geser kegiatan lain lewat Cek kegiatan.",
                style = MaterialTheme.typography.bodyMedium,
            )
            val tidakMuat = ui.langkah.filter { it.langkah.id in hasil.langkahTidakMuat }
            if (tidakMuat.isNotEmpty()) {
                Text("Langkah yang belum dapat tempat", style = MaterialTheme.typography.labelLarge)
                tidakMuat.forEach { Text("• ${it.langkah.judul}", style = MaterialTheme.typography.bodyMedium) }
            }
            if (hasil.blokTerpasang.isNotEmpty()) {
                Text("Yang sudah dapat tempat", style = MaterialTheme.typography.labelLarge)
                DaftarBlok(hasil.blokTerpasang, ui.zona)
            }
        }
    }
}

@Composable
private fun DaftarBlok(blok: List<BlokKerja>, zona: ZoneId) {
    val w = KategoriAcara.TUGAS.warna()
    blok.groupBy { it.mulai.tanggal(zona) }.forEach { (tgl, isi) ->
        Text(tgl.panjang(), style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 4.dp))
        isi.forEach { b ->
            Row(
                Modifier.fillMaxWidth().clip(Bentuk.md).background(Warna.surface).garisPutus(w.garis).padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f)) {
                    Text(b.judul, style = MaterialTheme.typography.labelLarge)
                    Text(
                        "${rentangJam(b.mulai, b.selesai, zona)} · ${durasiTeks(Duration.between(b.mulai, b.selesai).toMinutes() / 60.0)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = Warna.onSurfaceMuted,
                    )
                }
                Text("Draf", style = MaterialTheme.typography.labelSmall, color = Warna.onSurfaceMuted)
            }
        }
    }
}
