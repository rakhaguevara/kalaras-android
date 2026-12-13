package com.example.smartcalendar.ui.beban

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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.smartcalendar.engine.EngineConfig
import com.example.smartcalendar.engine.KategoriBeban
import com.example.smartcalendar.engine.RincianSkor
import com.example.smartcalendar.engine.TingkatCheckin
import com.example.smartcalendar.engine.hitungPoin
import com.example.smartcalendar.engine.kategori
import com.example.smartcalendar.ui.komponen.AngkaUnit
import com.example.smartcalendar.ui.komponen.ChipBeban
import com.example.smartcalendar.ui.komponen.ChipPilih
import com.example.smartcalendar.ui.komponen.Ikon
import com.example.smartcalendar.ui.komponen.JalurHeatmap
import com.example.smartcalendar.ui.komponen.KakiStatus
import com.example.smartcalendar.ui.komponen.KartuPermukaan
import com.example.smartcalendar.ui.komponen.KeteranganHeatmap
import com.example.smartcalendar.ui.komponen.KontrolSegmen
import com.example.smartcalendar.ui.komponen.Pegangan
import com.example.smartcalendar.ui.komponen.SelHeatmap
import com.example.smartcalendar.ui.komponen.angkaDesimal
import com.example.smartcalendar.ui.komponen.angkaJam
import com.example.smartcalendar.ui.komponen.label
import com.example.smartcalendar.ui.komponen.panjang
import com.example.smartcalendar.ui.komponen.rentangMinggu
import com.example.smartcalendar.ui.theme.Bentuk
import com.example.smartcalendar.ui.theme.StatusBentrok
import com.example.smartcalendar.ui.theme.Warna
import com.example.smartcalendar.ui.theme.warna
import org.koin.compose.viewmodel.koinViewModel
import java.time.LocalDate
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BebanScreen(vm: BebanViewModel = koinViewModel()) {
    val ui by vm.ui.collectAsStateWithLifecycle()
    var rincian by remember { mutableStateOf<LocalDate?>(null) }

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
            .padding(top = 8.dp, bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("Beban minggu", style = MaterialTheme.typography.headlineLarge)
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = { vm.geserMinggu(-1) }) { Icon(Ikon.Kiri, contentDescription = "Minggu sebelumnya") }
            Text(rentangMinggu(ui.minggu), style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center, modifier = Modifier.weight(1f))
            IconButton(onClick = { vm.geserMinggu(1) }) { Icon(Ikon.Kanan, contentDescription = "Minggu berikutnya") }
        }

        KartuPermukaan(Modifier.fillMaxWidth()) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Skor minggu", style = MaterialTheme.typography.labelLarge, color = Warna.onSurfaceMuted)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    AngkaUnit("${ui.analisis.skor}", "dari 100", Modifier.weight(1f))
                    ChipBeban(ui.analisis.skor, kategori(ui.analisis.skor))
                }
                Text(
                    "Separuh rata-rata harian, separuh hari terberat.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Warna.onSurfaceMuted,
                )
                if (ui.analisis.rawan) {
                    KakiStatus(
                        StatusBentrok, Ikon.Seru,
                        "Minggu ini perlu perhatian: dua hari overload, atau tiga hari padat berturut-turut.",
                    )
                }
            }
        }

        KontrolSegmen(
            pilihan = listOf(Lapisan.SKOR to "Skor beban", Lapisan.POIN to "Poin"),
            terpilih = ui.lapisan,
            onPilih = vm::ubahLapisan,
            modifier = Modifier.fillMaxWidth(),
        )
        val sel = ui.analisis.harian.map {
            SelHeatmap(it.tanggal, if (ui.lapisan == Lapisan.SKOR) it.skor else ui.poin(it.tanggal) ?: it.skor)
        }
        JalurHeatmap(sel, dipilih = ui.hariIni.takeIf { d -> sel.any { it.tanggal == d } }, onPilih = { rincian = it })
        KeteranganHeatmap()
        Text(
            if (ui.lapisan == Lapisan.SKOR) {
                "Ketuk satu hari untuk melihat penyebab skornya."
            } else {
                "Poin = skor beban ditambah check-in: lumayan penuh +${EngineConfig.TAMBAHAN_LUMAYAN_PENUH}, " +
                    "kewalahan +${EngineConfig.TAMBAHAN_KEWALAHAN}. Hari tanpa check-in tidak ditambah."
            },
            style = MaterialTheme.typography.bodySmall,
            color = Warna.onSurfaceMuted,
        )

        KartuCheckin(ui, vm::checkin)

        val perhatian = ui.analisis.harian.filter { it.kategori != KategoriBeban.RINGAN }
        if (perhatian.isNotEmpty()) {
            Text("Hari yang perlu perhatian", style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding(top = 4.dp))
            perhatian.forEach { r ->
                KartuPermukaan(Modifier.fillMaxWidth(), onClick = { rincian = r.tanggal }, padding = 12.dp) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(r.tanggal.panjang(), style = MaterialTheme.typography.titleMedium)
                            Text(penyebabUtama(r), style = MaterialTheme.typography.bodySmall, color = Warna.onSurfaceMuted)
                        }
                        ChipBeban(r.skor, r.kategori)
                    }
                }
            }
        }
    }

    rincian?.let { tgl -> ui.analisis.hari(tgl)?.let { SheetRincian(it, ui, onTutup = { rincian = null }) } }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun KartuCheckin(ui: BebanUi, onCheckin: (TingkatCheckin) -> Unit) {
    KartuPermukaan(Modifier.fillMaxWidth()) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Check-in hari ini", style = MaterialTheme.typography.titleLarge)
            Text("Bagaimana rasanya hari ini? Satu ketukan cukup, boleh dilewati.", style = MaterialTheme.typography.bodyMedium, color = Warna.onSurfaceMuted)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                TingkatCheckin.entries.forEach { t -> ChipPilih(t.label, ui.checkinHariIni == t, { onCheckin(t) }) }
            }
            ui.poinHariIni?.let { p ->
                HorizontalDivider(color = Warna.outline)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    AngkaUnit("${p.nilai}", "poin hari ini", Modifier.weight(1f))
                    ChipBeban(p.nilai, p.kategori)
                }
                ui.nasihat?.let { n ->
                    val w = if (ui.perluDukungan) StatusBentrok else p.kategori.warna()
                    Text(
                        n,
                        style = MaterialTheme.typography.bodyMedium,
                        color = w.teks,
                        modifier = Modifier.fillMaxWidth().clip(Bentuk.md).background(w.wadah).padding(12.dp),
                    )
                }
                Text("Nasihat dari templat, bukan dari AI.", style = MaterialTheme.typography.bodySmall, color = Warna.onSurfaceMuted)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SheetRincian(r: RincianSkor, ui: BebanUi, onTutup: () -> Unit) {
    ModalBottomSheet(
        onDismissRequest = onTutup,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = Warna.surface,
        shape = Bentuk.xl.copy(bottomStart = CornerSize(0), bottomEnd = CornerSize(0)),
        dragHandle = { Pegangan() },
    ) {
        Column(
            Modifier.padding(horizontal = 16.dp).padding(bottom = 16.dp).navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(r.tanggal.panjang(), style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))
                ChipBeban(r.skor, r.kategori)
            }
            Text(
                "Skor = min(100, 70R + 10J + 10M + 10Q)",
                style = MaterialTheme.typography.bodySmall,
                color = Warna.onSurfaceMuted,
            )
            BarisFaktor(
                "R · jam terisi",
                "${angkaJam(r.totalJam)} dari ${angkaJam(ui.profil.kapasitasJam)} jam kapasitas " +
                    "(kegiatan ${angkaJam(r.jamTerikat)}, kerja tugas ${angkaJam(r.jamTugas)}, transit ${angkaJam(r.jamTransit)}). R = ${angkaDesimal(r.r)}",
                EngineConfig.BOBOT_R * r.r,
            )
            BarisFaktor(
                "J · jeda kurang",
                "Jeda antarkegiatan yang lebih pendek dari minimum. J = ${angkaDesimal(r.j)}",
                EngineConfig.BOBOT_J * r.j,
            )
            BarisFaktor(
                "M · istirahat terpotong",
                if (r.m > 0) "Jarak ke kegiatan pertama esok hari kurang dari jam tidur minimum ditambah persiapan." else "Waktu istirahat ke esok hari cukup.",
                EngineConfig.BOBOT_M * r.m,
            )
            BarisFaktor(
                "Q · deadline tanpa slot",
                "Tugas dengan deadline dalam 48 jam yang belum punya waktu kerja. Q = ${angkaDesimal(r.q)}",
                EngineConfig.BOBOT_Q * r.q,
            )
            ui.checkin[r.tanggal]?.let { c ->
                val p = hitungPoin(r.skor, c)
                Text(
                    "Check-in: ${c.label}. Poin hari ini ${p.nilai} (${p.kategori.label}); skor beban tetap ${r.skor}.",
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        }
    }
}

@Composable
private fun BarisFaktor(judul: String, isi: String, kontribusi: Double) {
    Row {
        Column(Modifier.weight(1f)) {
            Text(judul, style = MaterialTheme.typography.labelLarge)
            Spacer(Modifier.height(2.dp))
            Text(isi, style = MaterialTheme.typography.bodySmall, color = Warna.onSurfaceMuted)
        }
        Spacer(Modifier.width(12.dp))
        Text("+${kontribusi.roundToInt()}", style = MaterialTheme.typography.titleMedium)
    }
}

/** The largest contributor to the day's score, in words. */
private fun penyebabUtama(r: RincianSkor): String {
    val faktor = listOf(
        EngineConfig.BOBOT_R * r.r to "Terisi ${angkaJam(r.totalJam)} jam",
        EngineConfig.BOBOT_J * r.j to "Ada jeda yang kurang",
        EngineConfig.BOBOT_M * r.m to "Waktu istirahat terpotong",
        EngineConfig.BOBOT_Q * r.q to "Deadline dekat tanpa slot",
    ).filter { it.first > 0 }.sortedByDescending { it.first }
    return faktor.joinToString(" · ") { it.second }.ifEmpty { "Tidak ada faktor yang menonjol" }
}
