package com.example.smartcalendar.ui.beranda

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.draw.clip
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.smartcalendar.engine.Acara
import com.example.smartcalendar.engine.Rentang
import com.example.smartcalendar.ui.komponen.durasiTeks
import com.example.smartcalendar.ui.komponen.jamTeks
import com.example.smartcalendar.ui.komponen.rentangJam
import com.example.smartcalendar.ui.komponen.timbulBulat
import com.example.smartcalendar.ui.theme.Bentuk
import com.example.smartcalendar.ui.theme.Warna
import com.example.smartcalendar.ui.theme.warna
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import kotlin.math.ceil
import kotlin.math.floor

private val TINGGI_JAM = 46.dp
private val LEBAR_JAM = 38.dp
private const val JAM_AWAL = 7
private const val JAM_AKHIR = 20
private const val SELANG_GARIS = 2

/** The day to scale: a block is exactly as tall as it is long, and free time is named in between. */
@Composable
internal fun PenggarisHari(
    acara: List<Acara>,
    celah: List<Rentang>,
    tanggal: LocalDate,
    zona: ZoneId,
    onBuka: (Acara) -> Unit,
) {
    val awalHari = tanggal.atStartOfDay(zona).toInstant()

    /** Hours since midnight; an event that runs past midnight ends at the bottom. */
    fun Instant.jamKe(): Float = (Duration.between(awalHari, this).toMinutes() / 60f).coerceIn(0f, 24f)

    val dari = minOf(JAM_AWAL, acara.minOfOrNull { floor(it.mulai.jamKe()).toInt() } ?: JAM_AWAL)
    val sampai = maxOf(JAM_AKHIR, acara.maxOfOrNull { ceil(it.selesai.jamKe()).toInt() } ?: JAM_AKHIR)
    val skalaHuruf = LocalDensity.current.fontScale.coerceAtLeast(1f)
    val tinggiJam = TINGGI_JAM * skalaHuruf
    val lebarJam = LEBAR_JAM * skalaHuruf

    BoxWithConstraints(Modifier.fillMaxWidth().padding(top = 8.dp).height(tinggiJam * (sampai - dari) + 10.dp)) {
        for (jam in dari..sampai step SELANG_GARIS) GarisJam(jam, tinggiJam * (jam - dari), lebarJam)
        celah.filter { it.mulai.jamKe() < sampai }.forEach { kosong ->
            val atas = kosong.mulai.jamKe()
            val bawah = kosong.selesai.jamKe().coerceAtMost(sampai.toFloat())
            LabelKosong(
                kosong,
                Modifier
                    .offset(lebarJam, tinggiJam * (atas - dari))
                    .size(maxWidth - lebarJam, tinggiJam * (bawah - atas)),
            )
        }
        acara.zip(bagiLajur(acara)).forEach { (isi, lajur) ->
            val lebar = (maxWidth - lebarJam) / lajur.jumlah
            val tinggi = tinggiJam * (isi.selesai.jamKe() - isi.mulai.jamKe())
            BlokHari(
                isi,
                zona,
                ringkas = tinggi < tinggiJam * 0.95f,
                onClick = { onBuka(isi) },
                modifier = Modifier
                    .offset(lebarJam + lebar * lajur.urutan, tinggiJam * (isi.mulai.jamKe() - dari) + 2.dp)
                    // 8 dp less: 2 above, 4 for the edge under the block, 2 below. Short ones keep one line of text.
                    .size(
                        lebar - if (lajur.jumlah > 1) 6.dp else 0.dp,
                        maxOf(tinggi - 8.dp, minOf(tinggi - 1.dp, 22.dp)),
                    ),
            )
        }
    }
}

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
            .width(lebarJam - 8.dp)
            .clearAndSetSemantics { },
    )
}

@Composable
private fun LabelKosong(kosong: Rentang, modifier: Modifier) {
    Box(modifier.padding(horizontal = 10.dp), contentAlignment = Alignment.CenterStart) {
        Text(
            "Kosong ${durasiTeks(kosong.jam)}",
            style = MaterialTheme.typography.labelLarge,
            color = Warna.onSafeContainer,
        )
    }
}

@Composable
private fun BlokHari(acara: Acara, zona: ZoneId, ringkas: Boolean, onClick: () -> Unit, modifier: Modifier) {
    val warna = acara.kategori.warna().garis
    val dasar = modifier
        .timbulBulat(warna, 8.dp)
        .clip(Bentuk.sm)
        .background(warna)
        .clickable(role = Role.Button, onClick = onClick)
    if (ringkas) {
        Row(
            dasar.padding(horizontal = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            JudulBlok(acara.judul, Modifier.weight(1f, fill = false))
            Text(acara.mulai.jamTeks(zona), style = MaterialTheme.typography.bodySmall, color = Warna.onPrimary)
        }
        return
    }
    Column(dasar.padding(horizontal = 10.dp, vertical = 4.dp)) {
        JudulBlok(acara.judul)
        Text(
            listOfNotNull(rentangJam(acara.mulai, acara.selesai, zona), acara.lokasi).joinToString(", "),
            style = MaterialTheme.typography.bodySmall,
            color = Warna.onPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun JudulBlok(judul: String, modifier: Modifier = Modifier) {
    Text(
        judul,
        style = MaterialTheme.typography.labelLarge,
        color = Warna.onPrimary,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = modifier,
    )
}

/** Place of a block when events overlap: lane [urutan] of [jumlah] side by side. */
internal data class Lajur(val urutan: Int, val jumlah: Int)

/** One [Lajur] per event of [acara], which must be sorted by start. */
internal fun bagiLajur(acara: List<Acara>): List<Lajur> {
    val hasil = mutableListOf<Lajur>()
    var indeks = 0
    while (indeks < acara.size) {
        // A cluster is a run of events that touch each other; its width is shared by all of them.
        val ujungLajur = mutableListOf<Instant>()
        val urutan = mutableListOf<Int>()
        do {
            val isi = acara[indeks++]
            val kosong = ujungLajur.indexOfFirst { !it.isAfter(isi.mulai) }
            if (kosong < 0) ujungLajur += isi.selesai else ujungLajur[kosong] = isi.selesai
            urutan += if (kosong < 0) ujungLajur.lastIndex else kosong
        } while (indeks < acara.size && ujungLajur.any { it.isAfter(acara[indeks].mulai) })
        urutan.mapTo(hasil) { Lajur(it, ujungLajur.size) }
    }
    return hasil
}
