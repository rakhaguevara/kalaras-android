package com.example.smartcalendar.ui.beban

import com.example.smartcalendar.ui.theme.Bentuk
import com.example.smartcalendar.ui.komponen.timbulBulat
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.smartcalendar.engine.EngineConfig
import com.example.smartcalendar.engine.ProfilKapasitas
import com.example.smartcalendar.engine.RincianSkor
import com.example.smartcalendar.engine.angkaJam
import com.example.smartcalendar.engine.hitungPoin
import com.example.smartcalendar.ui.komponen.ChipBeban
import com.example.smartcalendar.ui.komponen.Ikon
import com.example.smartcalendar.ui.komponen.KakiStatus
import com.example.smartcalendar.ui.komponen.TombolTeks
import com.example.smartcalendar.ui.komponen.label
import com.example.smartcalendar.ui.komponen.panjang
import com.example.smartcalendar.ui.komponen.panjangLengkap
import com.example.smartcalendar.ui.theme.StatusPadat
import com.example.smartcalendar.ui.theme.Warna
import kotlin.math.roundToInt

/** One of the four parts of a daily score, in points. */
private class BagianSkor(val judul: String, val keterangan: String, val poin: Double, val warna: Color)

@Composable
private fun bagianSkor(hari: RincianSkor, profil: ProfilKapasitas) = listOf(
    BagianSkor(
        "Jam terpakai",
        "${angkaJam(hari.totalJam)} dari ${angkaJam(profil.kapasitasJam)} jam",
        EngineConfig.BOBOT_R * hari.r,
        Warna.primary,
    ),
    BagianSkor(
        "Jeda yang kurang",
        "Minimal ${profil.jedaMin.toMinutes()} menit",
        EngineConfig.BOBOT_J * hari.j,
        Warna.tepiPadat,
    ),
    BagianSkor(
        "Tidur yang terpotong",
        "Minimal ${angkaJam(profil.tidurMin.toMinutes() / 60.0)} jam",
        EngineConfig.BOBOT_M * hari.m,
        Warna.onSurfaceMuted,
    ),
    BagianSkor(
        "Tugas mendesak tanpa waktu",
        "Tenggat ${EngineConfig.JENDELA_DEADLINE.toDays()} hari ke depan",
        EngineConfig.BOBOT_Q * hari.q,
        Warna.tepiPenuh,
    ),
)

/** The chosen day: its band, what the score is made of, and the hours over the limit. */
@Composable
internal fun RincianHari(hari: RincianSkor, ui: BebanUiState, onKapasitas: () -> Unit) {
    val bagian = bagianSkor(hari, ui.profil)
    Row(
        Modifier.fillMaxWidth().padding(top = 28.dp, bottom = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            hari.tanggal.panjang(),
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.weight(1f),
        )
        ChipBeban(hari.skor, hari.kategori)
    }
    BilahBagian(hari.skor, bagian)
    bagian.forEach { BarisBagian(it) }
    val lewat = hari.totalJam - ui.profil.kapasitasJam
    if (lewat > 0) {
        KakiStatus(
            StatusPadat,
            Ikon.Segitiga,
            "Melewati kapasitas ${angkaJam(lewat)} jam",
            Modifier.padding(top = 12.dp),
            aksi = "Ubah kapasitas" to onKapasitas,
        )
    }
}

/** The parts side by side on a track of 100 points. */
@Composable
private fun BilahBagian(skor: Int, bagian: List<BagianSkor>) {
    val sisa = (SKOR_PENUH - bagian.sumOf { it.poin }).coerceAtLeast(0.0)
    Row(
        Modifier
            .fillMaxWidth()
            .height(34.dp)
            .timbulBulat(Warna.outline, 16.dp, 4.dp)
            .clip(Bentuk.md)
            .background(Warna.langitMuda)
            .clearAndSetSemantics { contentDescription = "Skor $skor dari 100" },
    ) {
        bagian.filter { it.poin > 0 }.forEach {
            Box(Modifier.weight(it.poin.toFloat()).fillMaxHeight().background(it.warna))
        }
        if (sisa > 0) Box(Modifier.weight(sisa.toFloat()))
    }
}

@Composable
private fun BarisBagian(bagian: BagianSkor) {
    Row(
        Modifier.fillMaxWidth().semantics(mergeDescendants = true) { }.padding(vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(14.dp).clip(CircleShape).background(bagian.warna))
        Column(Modifier.weight(1f)) {
            Text(bagian.judul, style = MaterialTheme.typography.titleMedium)
            Text(bagian.keterangan, style = MaterialTheme.typography.bodyMedium, color = Warna.onSurfaceMuted)
        }
        Text("${bagian.poin.roundToInt()}", style = MaterialTheme.typography.titleLarge)
    }
    HorizontalDivider(color = Warna.outline)
}

@Composable
// The offset takes back the padding of the button, so its text lines up with the page.
internal fun TombolCaraHitung(onBuka: () -> Unit) =
    TombolTeks("Cara hitung skor", onBuka, Modifier.offset(x = (-12).dp))

/** The formula with the numbers of this day. */
@Composable
internal fun SheetRincian(hari: RincianSkor, ui: BebanUiState) {
    Column(
        Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .navigationBarsPadding()
            .padding(horizontal = 20.dp)
            .padding(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(hari.tanggal.panjangLengkap(), style = MaterialTheme.typography.headlineMedium)
        ChipBeban(hari.skor, hari.kategori)
        Text("Skor hari adalah jumlah empat bagian, paling tinggi 100.", style = MaterialTheme.typography.bodyLarge)
        HorizontalDivider(color = Warna.outline)
        BarisFaktor(
            "Jam terpakai",
            "70 dikali jam terpakai dibagi kapasitas. Kegiatan ${angkaJam(hari.jamTerikat)} jam, " +
                "tugas ${angkaJam(hari.jamTugas)} jam, perjalanan ${angkaJam(hari.jamTransit)} jam.",
            EngineConfig.BOBOT_R * hari.r,
        )
        BarisFaktor(
            "Jeda yang kurang",
            "10 bila tiga jeda atau lebih lebih pendek dari ${ui.profil.jedaMin.toMinutes()} menit.",
            EngineConfig.BOBOT_J * hari.j,
        )
        BarisFaktor(
            "Tidur yang terpotong",
            "10 bila kegiatan malam terlalu dekat dengan kegiatan pagi berikutnya.",
            EngineConfig.BOBOT_M * hari.m,
        )
        BarisFaktor(
            "Tugas mendesak tanpa waktu",
            "10 bila dua tugas atau lebih bertenggat dekat dan belum punya waktu.",
            EngineConfig.BOBOT_Q * hari.q,
        )
        ui.checkin[hari.tanggal]?.let { checkin ->
            HorizontalDivider(color = Warna.outline)
            Text(
                "Check-in: ${checkin.label}. Poin hari ini ${hitungPoin(hari.skor, checkin).nilai}. " +
                    "Skor beban tetap ${hari.skor}.",
                style = MaterialTheme.typography.bodyMedium,
            )
        }
    }
}

@Composable
private fun BarisFaktor(judul: String, isi: String, poin: Double) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Column(Modifier.weight(1f)) {
            Text(judul, style = MaterialTheme.typography.titleMedium)
            Text(isi, style = MaterialTheme.typography.bodyMedium, color = Warna.onSurfaceMuted)
        }
        Text("+${poin.roundToInt()}", style = MaterialTheme.typography.titleLarge)
    }
}
