package com.example.smartcalendar.ui.grup

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.draw.clip
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.smartcalendar.engine.Rentang
import com.example.smartcalendar.engine.angkaJam
import com.example.smartcalendar.ui.komponen.LingkaranOrang
import com.example.smartcalendar.ui.komponen.hariSingkat
import com.example.smartcalendar.ui.komponen.panjang
import com.example.smartcalendar.ui.komponen.rentangJam
import com.example.smartcalendar.ui.komponen.timbulBulat
import com.example.smartcalendar.ui.theme.Bentuk
import com.example.smartcalendar.ui.theme.Warna
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

private const val JAM_AWAL = 7
private const val JAM_AKHIR = 22
private val TINGGI_JAM = 36.dp
private val SELA = 8.dp

/** Taken off the top and bottom of every block and band, so neighbours in time never touch. */
private val RENGGANG = 3.dp
private val TEBAL_SIBUK = 3.dp

@Composable
internal fun IsiHari(ui: GrupUiState, onEvent: (GrupEvent) -> Unit) {
    val berbagi = ui.grup?.berbagi == true
    val kosong = ui.kosongHariIni
    Text(
        when {
            !berbagi -> "Jam sibukmu ditutup"
            kosong.isEmpty() -> "Belum ada waktu yang cocok"
            else -> "${kosong.size} waktu kosong bersama"
        },
        style = MaterialTheme.typography.headlineLarge,
    )
    Text(
        when {
            !berbagi -> "Jam sibuk teman juga tidak tampil sampai kamu berbagi."
            kosong.isEmpty() -> "Coba hari lain."
            else -> "Tekan bagian hijau untuk mengajak."
        },
        style = MaterialTheme.typography.bodyLarge,
        color = Warna.onSurfaceMuted,
        modifier = Modifier.padding(top = 4.dp, bottom = 16.dp),
    )
    val lebarJam = 30.dp * LocalDensity.current.fontScale.coerceAtLeast(1f)
    KepalaOrang(ui, lebarJam)
    KolomJam(ui, lebarJam, onEvent)
    Keterangan(ui)
}

@Composable
private fun KepalaOrang(ui: GrupUiState, lebarJam: Dp) {
    Row(Modifier.padding(bottom = 10.dp), horizontalArrangement = Arrangement.spacedBy(SELA)) {
        Spacer(Modifier.width(lebarJam - SELA))
        ui.orang.forEach { orang ->
            val jam = orang.jamSibuk(ui.dipilih)
            Column(
                Modifier.weight(1f).clearAndSetSemantics {
                    contentDescription =
                        "${orang.nama}, " + if (jam == null) "belum berbagi" else "${angkaJam(jam)} jam sibuk"
                },
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                LingkaranOrang(orang.inisial, aku = orang.aku)
                Text(
                    orang.nama,
                    style = MaterialTheme.typography.labelMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    if (jam == null) "–" else "${angkaJam(jam)} j",
                    style = MaterialTheme.typography.titleLarge,
                    maxLines = 1,
                )
            }
        }
    }
}

/** One column per person from 07.00 to 22.00, with the shared free time across all of them. */
@Composable
private fun KolomJam(ui: GrupUiState, lebarJam: Dp, onEvent: (GrupEvent) -> Unit) {
    val tinggiJam = TINGGI_JAM * LocalDensity.current.fontScale.coerceAtLeast(1f)
    val zona = ui.zona
    fun letak(waktu: Instant): Dp = tinggiJam * (waktu.jamDalamHari(ui.dipilih, zona) - JAM_AWAL)

    BoxWithConstraints(Modifier.fillMaxWidth().height(tinggiJam * (JAM_AKHIR - JAM_AWAL))) {
        val lebar = (maxWidth - lebarJam + SELA) / ui.orang.size
        for (jam in JAM_AWAL until JAM_AKHIR step 2) GarisJam(jam, tinggiJam * (jam - JAM_AWAL), lebarJam)
        ui.orang.forEachIndexed { urutan, orang ->
            val kiri = lebarJam + lebar * urutan
            val sibuk = orang.sibuk?.get(ui.dipilih)
            if (sibuk == null) {
                val latar = Modifier.offset(x = kiri).size(lebar - SELA, maxHeight)
                Box(latar.clip(Bentuk.sm).background(Warna.surfaceAlt))
            }
            sibuk.orEmpty().forEach { blok ->
                val kotak = Modifier
                    .offset(kiri, letak(blok.mulai) + RENGGANG)
                    .size(
                        lebar - SELA,
                        (letak(blok.selesai) - letak(blok.mulai) - RENGGANG * 2 - TEBAL_SIBUK).coerceAtLeast(8.dp),
                    )
                BlokSibuk(orang, blok, zona, kotak) { onEvent(GrupEvent.LihatMilikku(blok)) }
            }
        }
        // The band stops before the columns at the end that share nothing.
        val terbuka = ui.orang.indexOfLast { it.sibuk != null } + 1
        ui.kosongHariIni.forEach { kosong ->
            val kotak = Modifier
                .offset(lebarJam, letak(kosong.mulai) + RENGGANG)
                .size(lebar * terbuka - SELA, letak(kosong.selesai) - letak(kosong.mulai) - RENGGANG * 2)
            PitaKosong(rentangJam(kosong.mulai, kosong.selesai, zona), kotak) { onEvent(GrupEvent.BukaForm(kosong)) }
        }
        ui.orang.forEachIndexed { urutan, orang ->
            if (orang.sibuk == null) {
                TandaTertutup(
                    if (ui.grup?.berbagi == true) "Belum berbagi" else "Tidak tampil",
                    Modifier.offset(x = lebarJam + lebar * urutan).size(lebar - SELA, maxHeight),
                )
            }
        }
    }
}

private fun Instant.jamDalamHari(tanggal: LocalDate, zona: ZoneId): Float =
    (epochSecond - tanggal.atStartOfDay(zona).toEpochSecond()) / 3600f

@Composable
private fun GarisJam(jam: Int, atas: Dp, lebarJam: Dp) {
    HorizontalDivider(Modifier.offset(y = atas), color = Warna.outline)
    Text(
        "$jam".padStart(2, '0'),
        style = MaterialTheme.typography.bodySmall,
        color = Warna.onSurfaceMuted,
        modifier = Modifier
            .offset(y = atas - 8.dp)
            .background(Warna.background)
            .width(lebarJam - 6.dp)
            .clearAndSetSemantics { },
    )
}

@Composable
private fun BlokSibuk(orang: Orang, blok: Rentang, zona: ZoneId, modifier: Modifier, onLihat: () -> Unit) {
    val keterangan = "${orang.nama} sibuk ${rentangJam(blok.mulai, blok.selesai, zona)}"
    val warna = if (orang.aku) Warna.primary else Warna.teman
    Box(
        modifier
            .timbulBulat(warna, 8.dp, tebal = TEBAL_SIBUK)
            .clip(Bentuk.sm)
            .background(warna)
            // Only the user's own hours have something to tell.
            .then(if (orang.aku) Modifier.clickable(role = Role.Button, onClick = onLihat) else Modifier)
            .semantics { contentDescription = keterangan },
    )
}

@Composable
private fun PitaKosong(teks: String, modifier: Modifier, onAjak: () -> Unit) {
    Box(
        modifier
            .clip(Bentuk.sm)
            .background(Warna.kosongBersama)
            .clickable(onClickLabel = "Ajak grup", role = Role.Button, onClick = onAjak),
        contentAlignment = Alignment.Center,
    ) {
        Text(teks, style = MaterialTheme.typography.labelLarge, color = Warna.onKosongBersama)
    }
}

/** Written upright along the column; the header above already says it to a screen reader. */
@Composable
private fun TandaTertutup(teks: String, modifier: Modifier) {
    Box(modifier.clearAndSetSemantics { }, contentAlignment = Alignment.Center) {
        Text(
            teks,
            style = MaterialTheme.typography.labelLarge,
            color = Warna.onSurfaceMuted,
            maxLines = 1,
            modifier = Modifier.wrapContentSize(unbounded = true).rotate(90f),
        )
    }
}

@Composable
private fun Keterangan(ui: GrupUiState) {
    FlowRow(
        Modifier.padding(top = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Kunci(Warna.primary, "Kamu")
        if (ui.jumlahBerbagi > 1) {
            Kunci(Warna.teman, "Teman sibuk")
            Kunci(Warna.kosongBersama, "${ui.jumlahBerbagi} orang kosong")
        }
    }
    val belum = ui.orang.filter { it.sibuk == null }.map { it.nama }
    if (ui.grup?.berbagi == true && belum.isNotEmpty()) {
        Text(
            "${belum.joinToString(" dan ")} belum berbagi, jadi belum ikut dihitung.",
            style = MaterialTheme.typography.bodyMedium,
            color = Warna.onSurfaceMuted,
            modifier = Modifier.padding(top = 8.dp),
        )
    }
}

@Composable
private fun Kunci(warna: Color, teks: String) {
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(12.dp).background(warna))
        Text(teks, style = MaterialTheme.typography.bodyMedium)
    }
}

/** Busy hours of everyone per day; pressing a day opens it. */
@Composable
internal fun IsiPekan(ui: GrupUiState, onPilih: (LocalDate) -> Unit) {
    val lebarNama = 62.dp * LocalDensity.current.fontScale.coerceIn(1f, 1.5f)
    Text("Jam sibuk minggu ini", style = MaterialTheme.typography.headlineLarge)
    Column(Modifier.padding(top = 12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            Spacer(Modifier.width(lebarNama))
            ui.pekan.forEach { tanggal ->
                Column(
                    Modifier
                        .weight(1f)
                        .clickable(onClickLabel = "Buka hari", role = Role.Button) { onPilih(tanggal) }
                        .semantics(mergeDescendants = true) { contentDescription = tanggal.panjang() }
                        .heightIn(min = 52.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Text(tanggal.hariSingkat(), style = MaterialTheme.typography.labelSmall)
                    Text("${tanggal.dayOfMonth}", style = MaterialTheme.typography.titleLarge)
                }
            }
        }
        ui.orang.forEach { BarisOrang(it, ui.pekan, lebarNama) }
        if (ui.jumlahBerbagi > 1) {
            BarisPekan("Kosong bareng", lebarNama) {
                ui.pekan.forEach { tanggal ->
                    val jam = ui.kosong[tanggal].orEmpty().sumOf { it.jam }
                    SelJam(jam, Warna.kosongBersama, Warna.onKosongBersama, Modifier.weight(1f))
                }
            }
        }
    }
    Text(
        "Dihitung dari pukul 07.00 sampai 22.00.",
        style = MaterialTheme.typography.bodyMedium,
        color = Warna.onSurfaceMuted,
        modifier = Modifier.padding(top = 8.dp),
    )
}

@Composable
private fun BarisOrang(orang: Orang, pekan: List<LocalDate>, lebarNama: Dp) = BarisPekan(orang.nama, lebarNama) {
    if (orang.sibuk == null) {
        Box(
            Modifier.weight(1f).heightIn(min = 44.dp).clip(Bentuk.sm).background(Warna.surfaceAlt),
            contentAlignment = Alignment.Center,
        ) {
            Text("Belum berbagi", style = MaterialTheme.typography.bodyMedium, color = Warna.onSurfaceMuted)
        }
        return@BarisPekan
    }
    pekan.forEach { tanggal ->
        val jam = orang.jamSibuk(tanggal) ?: 0.0
        val (latar, teks) = when {
            jam == 0.0 -> Warna.surface to Warna.onSurfaceMuted
            jam <= 3 -> Warna.langitMuda to Warna.ink
            jam <= 5 -> Warna.langit to Warna.ink
            else -> Warna.tanah to Warna.onTanah
        }
        SelJam(jam, latar, teks, Modifier.weight(1f))
    }
}

@Composable
private fun BarisPekan(nama: String, lebarNama: Dp, isi: @Composable RowScope.() -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(nama, style = MaterialTheme.typography.labelMedium, modifier = Modifier.width(lebarNama))
        isi()
    }
}

@Composable
private fun SelJam(jam: Double, latar: Color, teks: Color, modifier: Modifier) {
    Box(modifier.heightIn(min = 44.dp).clip(Bentuk.sm).background(latar), contentAlignment = Alignment.Center) {
        Text(
            angkaJam(jam),
            style = MaterialTheme.typography.titleLarge,
            color = teks,
            textAlign = TextAlign.Center,
            maxLines = 1,
        )
    }
}
