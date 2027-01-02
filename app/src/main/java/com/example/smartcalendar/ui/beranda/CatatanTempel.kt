package com.example.smartcalendar.ui.beranda

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.smartcalendar.R
import com.example.smartcalendar.engine.Prioritas
import com.example.smartcalendar.engine.kemajuanPersen
import com.example.smartcalendar.ui.komponen.Ikon
import com.example.smartcalendar.ui.komponen.label
import com.example.smartcalendar.ui.komponen.tenggatRingkas
import com.example.smartcalendar.ui.theme.Bentuk
import com.example.smartcalendar.ui.theme.Warna
import com.example.smartcalendar.ui.theme.WarnaCatatan
import com.example.smartcalendar.ui.theme.catatan
import java.time.Instant
import java.time.ZoneId

/** Sizes of the concept sheets; a note grows past them with long titles or large text. */
private val TINGGI_SEPARUH = 195.dp
private val TINGGI_LEBAR = 163.dp
private val UKURAN_PENSIL = 124.dp

/** Task notes, two side by side; a lone one is as wide as the page, with Laras writing beside it. */
@Composable
internal fun CatatanTempel(
    catatan: List<CatatanTugas>,
    zona: ZoneId,
    sekarang: Instant,
    larasTampil: Boolean,
    onBuka: (String) -> Unit,
) {
    Column(Modifier.padding(top = 4.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        catatan.chunked(2).forEach { baris ->
            if (baris.size == 1) {
                val isi = baris.single()
                LembarCatatan(isi, zona, sekarang, miring = -0.7f, Modifier.fillMaxWidth(), true, larasTampil) {
                    onBuka(isi.tugas.id)
                }
            } else {
                Row(Modifier.height(IntrinsicSize.Max), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    baris.forEachIndexed { urutan, isi ->
                        val miring = if (urutan == 0) -1.6f else 1.6f
                        val letak = Modifier.weight(1f).fillMaxHeight()
                        LembarCatatan(isi, zona, sekarang, miring, letak) { onBuka(isi.tugas.id) }
                    }
                }
            }
        }
    }
}

@Composable
private fun LembarCatatan(
    catatan: CatatanTugas,
    zona: ZoneId,
    sekarang: Instant,
    miring: Float,
    modifier: Modifier,
    lebar: Boolean = false,
    laras: Boolean = false,
    onBuka: () -> Unit,
) {
    val tugas = catatan.tugas
    val warna = Warna.catatan(tugas.prioritas)
    Box(
        modifier
            .rotate(miring)
            .drawBehind { lembarKertas(warna, miringSelotip = if (tugas.prioritas == Prioritas.SEDANG) 5f else -5f) }
            // The press ripple stays on the paper, below the tape.
            .padding(top = 15.dp)
            .clip(RoundedCornerShape(8.dp))
            .clickable(role = Role.Button, onClick = onBuka)
            .heightIn(min = (if (lebar) TINGGI_LEBAR else TINGGI_SEPARUH) - 15.dp),
    ) {
        Column(
            Modifier.padding(start = 16.dp, end = if (laras) UKURAN_PENSIL + 16.dp else 14.dp, top = 19.dp)
                .padding(bottom = 22.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            LencanaPrioritas(tugas.prioritas, warna)
            Text(
                tugas.judul,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Ikon.Kalender, contentDescription = "Tenggat", Modifier.size(14.dp), tint = warna.aksen)
                TeksCatatan(tugas.tenggatRingkas(zona, sekarang), warna)
            }
            if (catatan.terjadwal) {
                TeksCatatan("${tugas.kemajuanPersen}% selesai", warna)
                BarKemajuan(tugas.kemajuanPersen / 100f, warna)
            } else {
                TeksCatatan("Belum dijadwalkan", warna)
            }
        }
        if (laras) {
            Image(
                painterResource(R.drawable.laras_pensil),
                contentDescription = null,
                Modifier.align(Alignment.BottomEnd).padding(end = 12.dp, bottom = 6.dp).size(UKURAN_PENSIL),
            )
        }
    }
}

@Composable
private fun TeksCatatan(teks: String, warna: WarnaCatatan) =
    Text(teks, style = MaterialTheme.typography.labelMedium, color = warna.aksen)

/** The priority as a word with signal bars: three for high, one for low. */
@Composable
private fun LencanaPrioritas(prioritas: Prioritas, warna: WarnaCatatan) {
    Row(
        Modifier.clip(Bentuk.xs).background(warna.aksen).padding(horizontal = 8.dp, vertical = 3.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Canvas(Modifier.size(9.dp, 8.dp)) {
            repeat(Prioritas.entries.size - prioritas.ordinal) { urutan ->
                val tinggi = (4 + 2 * urutan).dp.toPx()
                val letak = Offset((3.3f * urutan).dp.toPx(), size.height - tinggi)
                drawRoundRect(warna.diAksen, letak, Size(2.2.dp.toPx(), tinggi), CornerRadius(1.dp.toPx()))
            }
        }
        Text(prioritas.label, style = MaterialTheme.typography.labelSmall, color = warna.diAksen)
    }
}

@Composable
private fun BarKemajuan(bagian: Float, warna: WarnaCatatan) {
    Box(Modifier.fillMaxWidth().height(7.dp).clip(CircleShape).background(warna.lipatan)) {
        Box(Modifier.fillMaxWidth(bagian).fillMaxHeight().clip(CircleShape).background(warna.aksen))
    }
}

/** The sheet of the concept: slightly uneven edges, a folded corner, a soft shadow, grain, and striped tape. */
private fun DrawScope.lembarKertas(warna: WarnaCatatan, miringSelotip: Float) {
    fun px(nilai: Int) = nilai.dp.toPx()
    val kanan = size.width - px(3)
    val bawah = size.height - px(4)
    val tepi = Path().apply {
        moveTo(px(8), px(15))
        quadraticTo(size.width / 2, px(13), kanan - px(6), px(15))
        quadraticTo(kanan, px(15), kanan, px(21))
        lineTo(kanan - px(1), bawah - px(19))
        lineTo(kanan - px(21), bawah)
        quadraticTo(size.width / 2, bawah + px(2), px(10), bawah)
        quadraticTo(px(4), bawah, px(4), bawah - px(6))
        lineTo(px(3), px(22))
        quadraticTo(px(3), px(15), px(8), px(15))
        close()
    }
    translate(top = px(3)) { drawPath(tepi, Color(0x21503918)) }
    drawPath(tepi, warna.kertas)
    val lipat = Path().apply {
        moveTo(kanan - px(21), bawah)
        relativeQuadraticTo(px(4), -px(7), px(2), -px(15))
        relativeQuadraticTo(0f, -px(4), px(4), -px(4))
        relativeQuadraticTo(px(9), px(2), px(14), 0f)
        close()
    }
    drawPath(lipat, warna.lipatan)
    butirKertas(warna.aksen.copy(alpha = 0.1f), kanan - px(12), bawah - px(8))
    translate(size.width / 2 - px(32), px(5)) { selotip(warna.selotip, miringSelotip) }
}

/** Paper grain: one dot per 230 dp², spread evenly by two irrational steps so no pattern shows. */
private fun DrawScope.butirKertas(warna: Color, kanan: Float, bawah: Float) {
    val awal = Offset(8.dp.toPx(), 19.dp.toPx())
    val jumlah = (size.width / density * (size.height / density) / 230).toInt()
    repeat(jumlah) { urutan ->
        val letak = Offset(
            awal.x + (urutan * 0.7548777f % 1f) * (kanan - awal.x),
            awal.y + (urutan * 0.5698403f % 1f) * (bawah - awal.y),
        )
        drawCircle(warna, (if (urutan % 3 == 0) 0.6f else 0.32f).dp.toPx(), letak)
    }
}

/** A 64 dp strip with torn ends and six light slashes. */
private fun DrawScope.selotip(warna: Color, miring: Float) {
    fun px(nilai: Int): Float = nilai.dp.toPx()
    val lebar: Dp = 64.dp
    val sobekan = listOf(4, 3, 4, 4, 3, 3)
    val bentuk = Path().apply {
        moveTo(0f, 0f)
        lineTo(lebar.toPx(), 0f)
        sobekan.forEachIndexed { urutan, turun -> relativeLineTo(px(if (urutan % 2 == 0) -2 else 2), px(turun)) }
        lineTo(0f, px(21))
        sobekan.reversed().forEachIndexed { urutan, naik ->
            relativeLineTo(px(if (urutan % 2 == 0) 2 else -2), -px(naik))
        }
        close()
    }
    rotate(miring, pivot = Offset(px(32), px(10))) {
        drawPath(bentuk, warna.copy(alpha = 0.82f))
        repeat(6) { urutan ->
            val x = px(6 + 10 * urutan)
            drawLine(Color.White.copy(alpha = 0.24f), Offset(x, px(3)), Offset(x - px(4), px(17)), 2.5.dp.toPx())
        }
    }
}
