package com.example.smartcalendar.ui.beban

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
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
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.smartcalendar.engine.EngineConfig
import com.example.smartcalendar.engine.KategoriBeban
import com.example.smartcalendar.engine.RincianSkor
import com.example.smartcalendar.engine.TingkatCheckin
import com.example.smartcalendar.engine.hitungPoin
import com.example.smartcalendar.engine.kategori
import com.example.smartcalendar.ui.theme.Warna
import com.example.smartcalendar.ui.theme.warna
import org.koin.compose.viewmodel.koinViewModel
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.roundToInt

private enum class TabBeban {
    MINGGU,
    SEMESTER,
    REVIEW,
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BebanScreen(vm: BebanViewModel = koinViewModel()) {
    val ui by vm.ui.collectAsStateWithLifecycle()

    var tab by remember { mutableStateOf(TabBeban.MINGGU) }
    var tanggalDipilih by remember(ui.minggu) {
        mutableStateOf(ui.hariIni)
    }
    var rincian by remember { mutableStateOf<LocalDate?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
            .padding(top = 8.dp, bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Text(
            text = "Analisis beban",
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.SemiBold,
        )

        Text(
            text = "Estimasi kapasitas harian (8 jam/hari), peta semester, dan review realisasi",
            style = MaterialTheme.typography.bodyMedium,
            color = Warna.onSurfaceMuted,
        )

        TabBebanSelector(
            tab = tab,
            onPilih = { tab = it },
        )

        when (tab) {
            TabBeban.MINGGU -> {
                KartuSkorPekan(ui)

                KartuPetaMingguan(
                    ui = ui,
                    tanggalDipilih = tanggalDipilih,
                    onPilihHari = { tanggalDipilih = it },
                    onMingguSebelumnya = {
                        // Sesuaikan dengan fungsi navigasi minggu di BebanViewModel jika sudah tersedia
                    },
                    onMingguBerikutnya = {
                        // Sesuaikan dengan fungsi navigasi minggu di BebanViewModel jika sudah tersedia
                    },
                )

                ui.analisis.hari(tanggalDipilih)?.let { hari ->
                    KartuRincianHari(
                        hari = hari,
                        ui = ui,
                        onBukaRincian = { rincian = hari.tanggal },
                    )
                }

                val perhatian = ui.analisis.harian.filter {
                    it.kategori != KategoriBeban.RINGAN
                }

                if (perhatian.isNotEmpty()) {
                    KartuHariPerhatian(
                        hari = perhatian,
                        onPilih = { tanggalDipilih = it },
                    )
                }

                KartuCheckinBaru(
                    ui = ui,
                    onCheckin = vm::checkin,
                )

                KartuProfilKomitmen()
            }

            TabBeban.SEMESTER -> {
                KartuPetaSemester()
            }

            TabBeban.REVIEW -> {
                KartuReviewMingguan()
            }
        }
    }

    rincian?.let { tanggal ->
        ui.analisis.hari(tanggal)?.let { hari ->
            ModalBottomSheet(
                onDismissRequest = { rincian = null },
                sheetState = rememberModalBottomSheetState(
                    skipPartiallyExpanded = true
                ),
                containerColor = Warna.surface,
            ) {
                SheetRincianBaru(
                    hari = hari,
                    ui = ui,
                )
            }
        }
    }
}

@Composable
private fun TabBebanSelector(
    tab: TabBeban,
    onPilih: (TabBeban) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(30.dp))
            .background(Warna.surfaceAlt)
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        listOf(
            TabBeban.MINGGU to "Minggu ini",
            TabBeban.SEMESTER to "Semester",
            TabBeban.REVIEW to "Review",
        ).forEach { (item, judul) ->
            val aktif = tab == item

            Text(
                text = judul,
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(24.dp))
                    .background(
                        if (aktif) Warna.surface else Color.Transparent
                    )
                    .clickable { onPilih(item) }
                    .padding(vertical = 11.dp),
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = if (aktif) {
                    FontWeight.SemiBold
                } else {
                    FontWeight.Normal
                },
                color = Warna.onSurface,
            )
        }
    }
}

@Composable
private fun KartuSkorPekan(ui: BebanUi) {
    KartuBeban {
        Text(
            "Beban pekan ini",
            style = MaterialTheme.typography.labelLarge,
            color = Warna.onSurfaceMuted,
        )

        Spacer(Modifier.height(8.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "${ui.analisis.skor}",
                style = MaterialTheme.typography.displayMedium,
                fontWeight = FontWeight.Bold,
            )

            Text(
                text = " /100",
                style = MaterialTheme.typography.bodyMedium,
                color = Warna.onSurfaceMuted,
            )

            Spacer(Modifier.weight(1f))

            ChipStatus(ui.analisis.skor, kategori(ui.analisis.skor))
        }

        LinearProgressIndicator(
            progress = { (ui.analisis.skor / 100f).coerceIn(0f, 1f) },
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(20.dp)),
            color = kategori(ui.analisis.skor).warna().aksen,
            trackColor = Warna.surfaceAlt,
        )

        Spacer(Modifier.height(4.dp))

        Text(
            text = if (ui.analisis.rawan) {
                "Pekan ini perlu perhatian karena terdapat beberapa hari dengan beban tinggi."
            } else {
                "Pekan ini masih relatif terkendali berdasarkan analisis beban harian."
            },
            style = MaterialTheme.typography.bodySmall,
            color = Warna.onSurfaceMuted,
        )
    }
}

@Composable
private fun KartuPetaMingguan(
    ui: BebanUi,
    tanggalDipilih: LocalDate,
    onPilihHari: (LocalDate) -> Unit,
    onMingguSebelumnya: () -> Unit,
    onMingguBerikutnya: () -> Unit,
) {
    KartuBeban {
        Text(
            "Peta beban 7 hari",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            TextButton(onClick = onMingguSebelumnya) {
                Text("‹ Sebelumnya")
            }

            Text(
                text = rentangMingguLokal(ui.minggu),
                style = MaterialTheme.typography.labelMedium,
                textAlign = TextAlign.Center,
            )

            TextButton(onClick = onMingguBerikutnya) {
                Text("Berikutnya ›")
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            ui.analisis.harian.forEach { hari ->
                val aktif = tanggalDipilih == hari.tanggal
                val warna = hari.kategori.warna()

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            if (aktif) warna.wadah else warna.wadah.copy(alpha = 0.65f)
                        )
                        .clickable {
                            onPilihHari(hari.tanggal)
                        }
                        .padding(vertical = 9.dp, horizontal = 2.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                    Text(
                        hari.tanggal.format(
                            DateTimeFormatter.ofPattern("EEE", Locale("id", "ID"))
                        ).replaceFirstChar { it.uppercase() },
                        style = MaterialTheme.typography.labelSmall,
                        color = warna.teks,
                    )

                    Text(
                        "${hari.skor}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = warna.teks,
                    )

                    Text(
                        when (hari.kategori) {
                            KategoriBeban.RINGAN -> "Ringan"
                            KategoriBeban.PADAT -> "Padat"
                            KategoriBeban.OVERLOAD -> "Over"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = warna.teks,
                    )
                }
            }
        }

        Text(
            "Ambang: di bawah 50 ringan, 50–74 padat, dan 75 ke atas overload.",
            style = MaterialTheme.typography.bodySmall,
            color = Warna.onSurfaceMuted,
        )
    }
}

@Composable
private fun KartuRincianHari(
    hari: RincianSkor,
    ui: BebanUi,
    onBukaRincian: () -> Unit,
) {
    val warna = hari.kategori.warna()

    KartuBeban {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    hari.tanggal.format(
                        DateTimeFormatter.ofPattern("EEEE, d MMM", Locale("id", "ID"))
                    ).replaceFirstChar { it.uppercase() },
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                )

                Text(
                    "Rincian beban harian",
                    style = MaterialTheme.typography.bodySmall,
                    color = Warna.onSurfaceMuted,
                )
            }

            ChipStatus(hari.skor, hari.kategori)
        }

        Spacer(Modifier.height(8.dp))

        Text(
            "Jam terpakai hari ini",
            style = MaterialTheme.typography.labelMedium,
        )

        Row(
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                "${formatJam(hari.totalJam)} / ${formatJam(ui.profil.kapasitasJam)} jam",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
        }

        LinearProgressIndicator(
            progress = {
                (hari.totalJam / ui.profil.kapasitasJam.coerceAtLeast(1.0))
                    .toFloat()
                    .coerceIn(0f, 1f)
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(7.dp)
                .clip(RoundedCornerShape(20.dp)),
            color = warna.aksen,
            trackColor = Warna.surfaceAlt,
        )

        HorizontalDivider(color = Warna.outline)

        BarisInfo("Jam kegiatan", formatJam(hari.jamTerikat))
        BarisInfo("Jam kerja tugas", formatJam(hari.jamTugas))
        BarisInfo("Jam transit", formatJam(hari.jamTransit))

        HorizontalDivider(color = Warna.outline)

        BarisInfo(
            "Jeda antar-acara",
            if (hari.j > 0) "Perlu perhatian" else "Cukup",
        )

        BarisInfo(
            "Waktu istirahat",
            if (hari.m > 0) "Terpotong" else "Terjaga",
        )

        BarisInfo(
            "Tugas jatuh tempo",
            if (hari.q > 0) "Ada tugas tanpa slot" else "Tidak ada masalah",
        )

        TextButton(
            onClick = onBukaRincian,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text("Lihat rincian rumus dan faktor")
        }
    }
}

@Composable
private fun KartuHariPerhatian(
    hari: List<RincianSkor>,
    onPilih: (LocalDate) -> Unit,
) {
    KartuBeban {
        Text(
            "Hari perlu perhatian",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
        )

        hari.forEach { item ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { onPilih(item.tanggal) }
                    .padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f)) {
                    Text(
                        item.tanggal.format(
                            DateTimeFormatter.ofPattern("EEEE, d MMM", Locale("id", "ID"))
                        ).replaceFirstChar { it.uppercase() },
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium,
                    )

                    Text(
                        "Ketuk untuk melihat rincian hari",
                        style = MaterialTheme.typography.bodySmall,
                        color = Warna.onSurfaceMuted,
                    )
                }

                ChipStatus(item.skor, item.kategori)
            }
        }
    }
}

@Composable
private fun KartuCheckinBaru(
    ui: BebanUi,
    onCheckin: (TingkatCheckin) -> Unit,
) {
    KartuBeban {
        Text(
            "Check-in hari ini",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
        )

        Text(
            "Bagaimana rasanya hari ini? Pilih kondisi yang paling sesuai.",
            style = MaterialTheme.typography.bodySmall,
            color = Warna.onSurfaceMuted,
        )

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            TingkatCheckin.entries.forEach { tingkat ->
                FilterChip(
                    selected = ui.checkinHariIni == tingkat,
                    onClick = { onCheckin(tingkat) },
                    label = {
                        Text(labelCheckin(tingkat))
                    },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }

        ui.poinHariIni?.let { poin ->
            HorizontalDivider(color = Warna.outline)

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f)) {
                    Text(
                        "${poin.nilai} poin",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        "Poin beban hari ini",
                        style = MaterialTheme.typography.bodySmall,
                        color = Warna.onSurfaceMuted,
                    )
                }

                ChipStatus(poin.nilai, poin.kategori)
            }
        }

        ui.nasihat?.let { nasihat ->
            Text(
                nasihat,
                style = MaterialTheme.typography.bodyMedium,
                color = Warna.onSurface,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Warna.surfaceAlt)
                    .padding(12.dp),
            )
        }

        Text(
            "Nasihat berasal dari templat aplikasi, bukan hasil AI.",
            style = MaterialTheme.typography.bodySmall,
            color = Warna.onSurfaceMuted,
        )
    }
}

@Composable
private fun KartuProfilKomitmen() {
    KartuBeban {
        Text(
            "Profil komitmen organisasi",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
        )

        Text(
            "Rentang jam bersifat perkiraan untuk membantu menyeimbangkan kegiatan.",
            style = MaterialTheme.typography.bodySmall,
            color = Warna.onSurfaceMuted,
        )

        Text(
            "Data komitmen organisasi belum tersedia pada BebanViewModel.",
            style = MaterialTheme.typography.bodyMedium,
            color = Warna.onSurfaceMuted,
        )
    }
}

@Composable
private fun KartuPetaSemester() {
    KartuBeban {
        Text(
            "Peta beban semester",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.SemiBold,
        )

        Text(
            "Ringkasan beban selama satu semester",
            style = MaterialTheme.typography.bodyMedium,
            color = Warna.onSurfaceMuted,
        )

        Spacer(Modifier.height(8.dp))

        Text(
            "Riwayat 16 minggu belum tersedia.",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Medium,
        )

        Text(
            "Untuk menampilkan peta semester seperti referensi desain, aplikasi perlu menyimpan dan menyediakan riwayat analisis beban setiap minggu.",
            style = MaterialTheme.typography.bodyMedium,
            color = Warna.onSurfaceMuted,
        )
    }
}

@Composable
private fun KartuReviewMingguan() {
    KartuBeban {
        Text(
            "Review mingguan",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.SemiBold,
        )

        Text(
            "Evaluasi rencana dan realisasi kegiatan",
            style = MaterialTheme.typography.bodyMedium,
            color = Warna.onSurfaceMuted,
        )

        Spacer(Modifier.height(8.dp))

        Text(
            "Data realisasi kegiatan belum tersedia.",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Medium,
        )

        Text(
            "Untuk menampilkan persentase realisasi, ringkasan evaluasi, dan rekomendasi kalibrasi kapasitas, aplikasi perlu memiliki data kegiatan yang sudah terlaksana dan belum terlaksana.",
            style = MaterialTheme.typography.bodyMedium,
            color = Warna.onSurfaceMuted,
        )
    }
}

@Composable
private fun SheetRincianBaru(
    hari: RincianSkor,
    ui: BebanUi,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .padding(bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            hari.tanggal.format(
                DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy", Locale("id", "ID"))
            ).replaceFirstChar { it.uppercase() },
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
        )

        ChipStatus(hari.skor, hari.kategori)

        Text(
            "Skor = min(100, 70R + 10J + 10M + 10Q)",
            style = MaterialTheme.typography.bodySmall,
            color = Warna.onSurfaceMuted,
        )

        HorizontalDivider(color = Warna.outline)

        BarisFaktorBaru(
            "R · Jam terisi",
            "${formatJam(hari.totalJam)} dari ${formatJam(ui.profil.kapasitasJam)} jam kapasitas.",
            EngineConfig.BOBOT_R * hari.r,
        )

        BarisFaktorBaru(
            "J · Jeda kurang",
            "Mengukur jeda antarkegiatan yang lebih pendek dari batas minimum.",
            EngineConfig.BOBOT_J * hari.j,
        )

        BarisFaktorBaru(
            "M · Istirahat terpotong",
            "Mengukur waktu istirahat yang terganggu oleh kegiatan berikutnya.",
            EngineConfig.BOBOT_M * hari.m,
        )

        BarisFaktorBaru(
            "Q · Deadline tanpa slot",
            "Mengukur tugas dengan deadline dekat yang belum memiliki waktu kerja.",
            EngineConfig.BOBOT_Q * hari.q,
        )

        ui.checkin[hari.tanggal]?.let { checkin ->
            val poin = hitungPoin(hari.skor, checkin)

            HorizontalDivider(color = Warna.outline)

            Text(
                "Check-in: ${labelCheckin(checkin)}. Poin hari ini ${poin.nilai}. Skor beban tetap ${hari.skor}.",
                style = MaterialTheme.typography.bodyMedium,
            )
        }
    }
}

@Composable
private fun BarisFaktorBaru(
    judul: String,
    isi: String,
    kontribusi: Double,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top,
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                judul,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
            )

            Text(
                isi,
                style = MaterialTheme.typography.bodySmall,
                color = Warna.onSurfaceMuted,
            )
        }

        Text(
            "+${kontribusi.roundToInt()}",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
        )
    }
}

@Composable
private fun BarisInfo(
    judul: String,
    isi: String,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            judul,
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.bodySmall,
            color = Warna.onSurfaceMuted,
        )

        Text(
            isi,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.Medium,
        )
    }
}

@Composable
private fun ChipStatus(
    skor: Int,
    kategori: KategoriBeban,
) {
    val warna = kategori.warna()

    Text(
        text = when (kategori) {
            KategoriBeban.RINGAN -> "$skor Ringan"
            KategoriBeban.PADAT -> "$skor Padat"
            KategoriBeban.OVERLOAD -> "$skor Overload"
        },
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(warna.wadah)
            .padding(horizontal = 10.dp, vertical = 6.dp),
        color = warna.teks,
        style = MaterialTheme.typography.labelSmall,
        fontWeight = FontWeight.SemiBold,
    )
}

@Composable
private fun KartuBeban(
    content: @Composable () -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = Warna.surface,
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp,
        ),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            content()
        }
    }
}

private fun labelCheckin(tingkat: TingkatCheckin): String {
    return when (tingkat) {
        TingkatCheckin.LEGA -> "Lega"
        TingkatCheckin.LUMAYAN_PENUH -> "Lumayan penuh"
        TingkatCheckin.KEWALAHAN -> "Kewalahan"
    }
}

private fun formatJam(jam: Double): String {
    return String.format(Locale.US, "%.1f", jam)
}

private fun rentangMingguLokal(tanggal: LocalDate): String {
    val awal = tanggal
    val akhir = tanggal.plusDays(6)

    val format = DateTimeFormatter.ofPattern("d MMM", Locale("id", "ID"))

    return "${awal.format(format)} – ${akhir.format(format)}"
}