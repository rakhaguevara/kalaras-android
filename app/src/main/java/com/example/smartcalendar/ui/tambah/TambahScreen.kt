
package com.example.smartcalendar.ui.tambah

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.smartcalendar.ui.komponen.ChipPilih
import com.example.smartcalendar.ui.komponen.Ikon
import com.example.smartcalendar.ui.komponen.KartuPermukaan
import com.example.smartcalendar.ui.komponen.KerangkaAi
import com.example.smartcalendar.ui.komponen.Memuat
import com.example.smartcalendar.ui.komponen.TombolSekunder
import com.example.smartcalendar.ui.komponen.TombolUtama
import com.example.smartcalendar.ui.komponen.label
import com.example.smartcalendar.ui.komponen.teks
import com.example.smartcalendar.ui.theme.Bentuk
import com.example.smartcalendar.ui.theme.Warna
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf
import java.time.format.DateTimeFormatter
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TambahScreen(
    drafId: String?,
    onSelesai: (String?) -> Unit,
    vm: TambahViewModel = koinViewModel(
        key = "tambah-$drafId"
    ) {
        parametersOf(drafId.orEmpty())
    },
) {
    val ui by vm.ui.collectAsStateWithLifecycle()

    var tabAktif by remember {
        mutableStateOf("Kalimat")
    }

    LaunchedEffect(ui.selesai) {
        ui.selesai?.let(onSelesai)
    }

    // Fungsi untuk mengatur tombol kembali
    val kembali: () -> Unit = {
        when (ui.tahap) {
            Tahap.TULIS,
            Tahap.MEMBACA -> onSelesai(null)

            Tahap.PERIKSA -> vm.kembaliKeTulis()

            Tahap.MENGHITUNG,
            Tahap.KEPUTUSAN -> {
                if (ui.form.isEmpty()) {
                    onSelesai(null)
                } else {
                    vm.kembaliKePeriksa()
                }
            }
        }
    }

    BackHandler(onBack = kembali)

    Dialog(
        onDismissRequest = kembali,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false,
        ),
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(0.92f)
                    .align(Alignment.BottomCenter)
                    .clip(
                        RoundedCornerShape(
                            topStart = 28.dp,
                            topEnd = 28.dp,
                        )
                    )
                    .background(Warna.surface)
                    .imePadding(),
            ) {

                // Handle dialog
                Box(
                    modifier = Modifier
                        .padding(top = 10.dp)
                        .size(
                            width = 40.dp,
                            height = 5.dp,
                        )
                        .clip(CircleShape)
                        .background(
                            Warna.outlineStrong.copy(alpha = 0.35f)
                        )
                        .align(Alignment.CenterHorizontally),
                )

                // Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            start = 20.dp,
                            end = 12.dp,
                            top = 12.dp,
                            bottom = 8.dp,
                        ),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Tambah kegiatan",
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = Warna.ink,
                    )

                    IconButton(onClick = kembali) {
                        Icon(
                            imageVector = Ikon.Tutup,
                            contentDescription = "Tutup",
                            tint = Warna.onSurfaceMuted,
                        )
                    }
                }

                // Tab pilihan input
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 22.dp)
                        .clip(CircleShape)
                        .background(Warna.surfaceAlt)
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    listOf(
                        "Kalimat",
                        "Tempel WA",
                        "Atur sendiri",
                    ).forEach { tab ->

                        val aktif = tabAktif == tab

                        Text(
                            text = tab,
                            modifier = Modifier
                                .weight(1f)
                                .clip(CircleShape)
                                .background(
                                    if (aktif) {
                                        Warna.surface
                                    } else {
                                        Color.Transparent
                                    }
                                )
                                .clickable {
                                    tabAktif = tab

                                    // Kembali ke tahap menulis ketika berpindah tab
                                    if (ui.tahap != Tahap.TULIS) {
                                        vm.kembaliKeTulis()
                                    }

                                    if (tab == "Atur sendiri") {
                                        vm.isiManual()
                                    }
                                }
                                .padding(
                                    horizontal = 6.dp,
                                    vertical = 10.dp,
                                ),
                            textAlign = TextAlign.Center,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (aktif) {
                                Warna.ink
                            } else {
                                Warna.onSurfaceMuted
                            },
                        )
                    }
                }

                HorizontalDivider(
                    modifier = Modifier.padding(top = 12.dp),
                    color = Warna.outline,
                )

                // Konten utama
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(
                            horizontal = 20.dp,
                            vertical = 16.dp,
                        ),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    when (ui.tahap) {

                        // Tahap menulis
                        Tahap.TULIS -> {

                            if (tabAktif == "Tempel WA") {

                                Text(
                                    text = "Tempel pesan ajakan dari WhatsApp",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Warna.ink,
                                )

                                OutlinedTextField(
                                    value = ui.teks,
                                    onValueChange = vm::ubahTeks,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(150.dp),
                                    minLines = 4,
                                    textStyle = MaterialTheme.typography.bodyLarge,
                                    placeholder = {
                                        Text(
                                            "Salin-tempel pesan rapat, kepanitiaan, atau info tugas dari grup WhatsApp",
                                            color = Warna.onSurfaceMuted,
                                        )
                                    },
                                    shape = Bentuk.md,
                                    colors = warnaInput(),
                                )

                                // Catatan keamanan pesan
                                KartuPermukaan(
                                    modifier = Modifier.fillMaxWidth(),
                                    padding = 14.dp,
                                ) {
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        verticalAlignment = Alignment.Top,
                                    ) {
                                        Text(
                                            text = "♢",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = Warna.onSurfaceMuted,
                                        )

                                        Text(
                                            text = "Pesan tempelan diperlakukan sebagai data, bukan perintah. " +
                                                    "Bagian yang belum disebut akan ditandai untuk kamu lengkapi.",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = Warna.onSurfaceMuted,
                                        )
                                    }
                                }

                            } else {

                                Text(
                                    text = "Tulis rencana dalam satu kalimat",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Warna.ink,
                                )

                                OutlinedTextField(
                                    value = ui.teks,
                                    onValueChange = vm::ubahTeks,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(120.dp),
                                    minLines = 3,
                                    textStyle = MaterialTheme.typography.bodyLarge,
                                    placeholder = {
                                        Text(
                                            "Contoh: Rapat UKM Selasa jam 7 malam, 2 jam"
                                        )
                                    },
                                    shape = Bentuk.md,
                                    colors = warnaInput(),
                                )

                                Text(
                                    text = "Tulis nama kegiatan, hari, dan jam. " +
                                            "AI akan membantu mengubahnya menjadi draf.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Warna.onSurfaceMuted,
                                )

                                if (ui.contoh.isNotEmpty()) {
                                    Text(
                                        text = "Contoh kalimat",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = Warna.onSurfaceMuted,
                                    )

                                    ui.contoh.forEach { contoh ->
                                        ChipPilih(
                                            teks = contoh,
                                            terpilih = ui.teks == contoh,
                                            onClick = {
                                                vm.ubahTeks(contoh)
                                            },
                                        )
                                    }
                                }
                            }
                        }

                        // Tahap membaca kalimat oleh AI
                        Tahap.MEMBACA -> {
                            Text(
                                text = "Sedang membaca kalimat…",
                                style = MaterialTheme.typography.titleMedium,
                            )

                            KerangkaAi()
                        }

                        // Tahap pemeriksaan draf
                        Tahap.PERIKSA -> {

                            Text(
                                text = "Tulis rencana dalam satu kalimat",
                                style = MaterialTheme.typography.titleMedium,
                                color = Warna.ink,
                            )

                            OutlinedTextField(
                                value = ui.teks,
                                onValueChange = vm::ubahTeks,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 96.dp),
                                minLines = 2,
                                textStyle = MaterialTheme.typography.bodyLarge,
                                shape = Bentuk.md,
                                colors = warnaInput(),
                            )

                            // Informasi privasi
                            KartuPermukaan(
                                modifier = Modifier.fillMaxWidth(),
                                padding = 14.dp,
                            ) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    verticalAlignment = Alignment.Top,
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Lock,
                                        contentDescription = "Privasi",
                                        tint = Warna.onSurfaceMuted,
                                        modifier = Modifier.size(18.dp),
                                    )

                                    Text(
                                        text = "Hanya teks kalimat yang dikirim untuk " +
                                                "diekstrak menjadi draf. Hasil tidak masuk " +
                                                "kalender sebelum kamu menyetujuinya.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = Warna.onSurfaceMuted,
                                    )
                                }
                            }

                            // Pratinjau tanggal setiap sesi
                            val sesiPratinjau = ui.form.flatMap { form ->

                                val tanggalSesi = form.hari
                                    .sortedBy { it.value }
                                    .mapNotNull { hari ->
                                        (0L..6L)
                                            .map { selisih ->
                                                ui.hariIni.plusDays(selisih)
                                            }
                                            .firstOrNull {
                                                it.dayOfWeek == hari
                                            }
                                    }

                                if (tanggalSesi.isEmpty()) {
                                    listOf(form to ui.hariIni)
                                } else {
                                    tanggalSesi.map { tanggal ->
                                        form to tanggal
                                    }
                                }
                            }

                            // Kartu pratinjau draf AI
                            KartuPermukaan(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(
                                        width = 1.dp,
                                        color = Warna.ai.copy(alpha = 0.45f),
                                        shape = Bentuk.lg,
                                    ),
                                padding = 14.dp,
                            ) {
                                Column(
                                    verticalArrangement = Arrangement.spacedBy(10.dp),
                                ) {

                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Text(
                                            text = "Draf AI · periksa sebelum simpan",
                                            modifier = Modifier.weight(1f),
                                            style = MaterialTheme.typography.labelLarge,
                                            color = Warna.ai,
                                        )

                                        Text(
                                            text = "${sesiPratinjau.size} sesi",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = Warna.onSurfaceMuted,
                                        )
                                    }

                                    // Daftar pratinjau kegiatan
                                    sesiPratinjau.forEach { (form, tanggal) ->

                                        KartuPermukaan(
                                            modifier = Modifier.fillMaxWidth(),
                                            padding = 12.dp,
                                        ) {
                                            Column(
                                                verticalArrangement = Arrangement.spacedBy(6.dp),
                                            ) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                ) {
                                                    Text(
                                                        text = form.judul.ifBlank {
                                                            "Kegiatan tanpa judul"
                                                        },
                                                        modifier = Modifier.weight(1f),
                                                        style = MaterialTheme.typography.titleMedium,
                                                        fontWeight = FontWeight.Medium,
                                                    )

                                                    form.kategori?.let { kategori ->
                                                        Text(
                                                            text = kategori.label,
                                                            modifier = Modifier
                                                                .clip(CircleShape)
                                                                .background(
                                                                    Warna.tintPeach.first
                                                                )
                                                                .padding(
                                                                    horizontal = 10.dp,
                                                                    vertical = 5.dp,
                                                                ),
                                                            style = MaterialTheme.typography.labelMedium,
                                                            color = Warna.caution,
                                                        )
                                                    }
                                                }

                                                val tanggalTeks = tanggal.format(
                                                    DateTimeFormatter.ofPattern(
                                                        "EEEE, d MMM",
                                                        Locale("id", "ID"),
                                                    ),
                                                )

                                                val jamTeks = if (
                                                    form.jamMulai != null &&
                                                    form.jamSelesai != null
                                                ) {
                                                    "${form.jamMulai.teks()}–" +
                                                            form.jamSelesai.teks()
                                                } else {
                                                    "Jam belum lengkap"
                                                }

                                                Text(
                                                    text = "$tanggalTeks · $jamTeks",
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    color = Warna.onSurfaceMuted,
                                                )
                                            }
                                        }
                                    }

                                    // Judul bagian lokasi
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Text(
                                            text = "⌖  Lokasi kegiatan",
                                            modifier = Modifier.weight(1f),
                                            style = MaterialTheme.typography.labelLarge,
                                            color = Warna.onPrimaryContainer,
                                        )

                                        Text(
                                            text = "Opsional",
                                            modifier = Modifier
                                                .clip(CircleShape)
                                                .background(Warna.cautionContainer)
                                                .padding(
                                                    horizontal = 10.dp,
                                                    vertical = 4.dp,
                                                ),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Warna.onCautionContainer,
                                        )
                                    }

                                    // Input lokasi setiap kegiatan
                                    ui.form.forEach { form ->

                                        OutlinedTextField(
                                            value = form.lokasi,
                                            onValueChange = { lokasi ->
                                                vm.ubahForm(
                                                    form.id,
                                                    "lokasi",
                                                ) {
                                                    it.copy(lokasi = lokasi)
                                                }
                                            },
                                            modifier = Modifier.fillMaxWidth(),
                                            singleLine = true,
                                            placeholder = {
                                                Text("Student Center Lt. 2")
                                            },
                                            shape = Bentuk.md,
                                            colors = warnaInput(),
                                        )
                                    }
                                }
                            }
                        }

                        // Tahap menghitung dampak
                        Tahap.MENGHITUNG -> {
                            Memuat(
                                "Menghitung bentrok dan skor beban…"
                            )
                        }

                        // Tahap menampilkan keputusan
                        Tahap.KEPUTUSAN -> {
                            ui.hasil?.let { hasil ->
                                KartuKeputusan(
                                    ui,
                                    hasil,
                                    vm::pakaiSlot,
                                    vm::koreksi,
                                )
                            }
                        }
                    }
                }

                // Tombol bagian bawah
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Warna.surface)
                        .navigationBarsPadding()
                        .padding(
                            horizontal = 16.dp,
                            vertical = 12.dp,
                        ),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {

                    when (ui.tahap) {

                        // Tombol tahap menulis
                        Tahap.TULIS -> {

                            if (tabAktif == "Tempel WA") {

                                TombolUtama(
                                    teks = "Ekstrak pesan jadi draf",
                                    onClick = {
                                        if (ui.teks.isNotBlank()) {
                                            vm.ekstrak()
                                        }
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                    aktif = ui.teks.isNotBlank()
                                )

                            } else {

                                TombolUtama(
                                    "Cek dampak di jadwal",
                                    vm::ekstrak,
                                    Modifier.fillMaxWidth(),
                                    aktif = ui.teks.isNotBlank(),
                                )

                                TombolSekunder(
                                    "Ubah teks masukan",
                                    vm::isiManual,
                                    Modifier.fillMaxWidth(),
                                )
                            }
                        }

                        // Tombol tahap pemeriksaan
                        Tahap.PERIKSA -> {
                            val lengkap =
                                ui.form.isNotEmpty() &&
                                        ui.form.all { it.lengkap }

                            if (!lengkap) {
                                Text(
                                    text = "Lengkapi judul, kategori, hari, dan jam dulu.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Warna.onSurfaceMuted,
                                )
                            }

                            TombolUtama(
                                "Cek dampak di jadwal",
                                vm::hitungDampak,
                                Modifier.fillMaxWidth(),
                                aktif = lengkap,
                            )

                            TombolSekunder(
                                "Ubah teks masukan",
                                vm::kembaliKeTulis,
                                Modifier.fillMaxWidth(),
                            )
                        }

                        // Tombol tahap keputusan
                        Tahap.KEPUTUSAN -> {
                            TombolUtama(
                                "Jadwalkan ke kalender",
                                { vm.simpan(aktif = true) },
                                Modifier.fillMaxWidth(),
                            )

                            TombolSekunder(
                                "Batal",
                                { onSelesai(null) },
                                Modifier.fillMaxWidth(),
                            )
                        }

                        Tahap.MEMBACA,
                        Tahap.MENGHITUNG -> Unit
                    }
                }
            }
        }
    }
}

@Composable
internal fun warnaInput() = OutlinedTextFieldDefaults.colors(
    unfocusedBorderColor = Warna.outlineStrong,
    focusedBorderColor = Warna.primary,
    unfocusedContainerColor = Warna.surface,
    focusedContainerColor = Warna.surface,
)