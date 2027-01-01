package com.example.smartcalendar.ui.komponen

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.smartcalendar.R
import com.example.smartcalendar.engine.KategoriBeban
import com.example.smartcalendar.engine.SuasanaPet
import com.example.smartcalendar.engine.angkaJam
import com.example.smartcalendar.ui.theme.Warna
import com.example.smartcalendar.ui.theme.tepi
import java.time.LocalDate
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.math.sign
import kotlin.math.sin

/** One terrace. [tampilNilai] is off when the columns are too narrow for a number. */
internal data class Teras(
    val nilai: Double,
    val tepi: KategoriBeban,
    val hari: String?,
    val angka: String,
    val keterangan: String,
    val tampilNilai: Boolean = true,
)

/** The dashed limit across the terraces. */
internal data class BatasLanskap(val nilai: Double, val label: String)

/** The capybara on the selected terrace; pressing it tells [keterangan] in full. */
internal data class PenghuniLanskap(val suasana: SuasanaPet, val keterangan: String, val onTekan: () -> Unit)

/** A terrace for one day. */
internal fun terasHari(tanggal: LocalDate, nilai: Double, tepi: KategoriBeban, keterangan: String) = Teras(
    nilai = nilai,
    tepi = tepi,
    hari = tanggal.hariSingkat(),
    angka = "${tanggal.dayOfMonth}",
    keterangan = "${tanggal.panjang()}, $keterangan",
)

/** Sixteen columns leave about 20 dp for a week number. */
private val ANGKA_SEMPIT = TextAutoSize.StepBased(minFontSize = 8.sp, maxFontSize = 20.sp)

private val TEPI = 9.dp

/** Depth of a terrace: its top face rises this far above the value, its side takes this much of the column. */
private val TEBAL = 6.dp
private val TINGGI_RUMPUT = 7.dp

/** Room above the tallest terrace, so the capybara always fits. */
private val RUANG_ATAS = 46.dp
private val GERAK = tween<Float>(420, easing = FastOutSlowInEasing)
private const val LANGKAH_MS = 190
private const val JALAN_MAKS_MS = 720

/**
 * A week (or a semester) as land: terrace height is the load, [kepala] is written on the sky above it.
 * The heights and the limit share one scale, from the day labels ([maksimum] is the full height).
 */
@Composable
internal fun Lanskap(
    teras: List<Teras>,
    dipilih: Int?,
    batas: BatasLanskap,
    maksimum: Double,
    tinggi: Dp,
    modifier: Modifier = Modifier,
    penghuni: PenghuniLanskap? = null,
    onPilih: ((Int) -> Unit)? = null,
    kepala: @Composable () -> Unit,
) {
    LatarLanskap(modifier.fillMaxWidth()) {
        Column {
            kepala()
            // The day strip and the land grow with the text, so the numbers stay clear of the limit.
            val besarHuruf = LocalDensity.current.fontScale.coerceIn(1f, 2f)
            val pita = 54.dp * besarHuruf
            val tinggiPenuh = (tinggi - 54.dp - RUANG_ATAS) * besarHuruf
            BoxWithConstraints(Modifier.fillMaxWidth().height(pita + tinggiPenuh + RUANG_ATAS)) {
                val lebarKolom = maxWidth / teras.size
                val skala = tinggiPenuh / maksimum.toFloat()
                val puncak = teras.map { petak ->
                    animateFloatAsState(petak.nilai.toFloat(), GERAK, label = "teras")
                }
                val labelKiri = dipilih != null && dipilih >= teras.size * 0.7
                Row(Modifier.fillMaxSize()) {
                    teras.forEachIndexed { urutan, isi ->
                        KolomTeras(
                            isi,
                            dipilih = urutan == dipilih,
                            tinggiTanah = { (skala * puncak[urutan].value).coerceAtLeast(0.dp) + TEPI },
                            pita = pita,
                            garis = skala * batas.nilai.toFloat(),
                            // The label of the limit covers about two columns at its end.
                            bawahLabel = if (labelKiri) urutan < 2 else urutan >= teras.size - 2,
                            onPilih = onPilih?.let { { it(urutan) } },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
                GarisBatas(batas, skala, pita, puncak, labelKiri)
                if (penghuni != null && dipilih != null) {
                    PejalanTeras(penghuni, dipilih, lebarKolom, pita) { urutan -> skala * puncak[urutan].value + TEPI }
                }
            }
        }
    }
}

@Composable
private fun KolomTeras(
    isi: Teras,
    dipilih: Boolean,
    tinggiTanah: () -> Dp,
    pita: Dp,
    garis: Dp,
    bawahLabel: Boolean,
    onPilih: (() -> Unit)?,
    modifier: Modifier = Modifier,
) {
    val (tanah, warnaTepi) = Warna.tanah to isi.tepi.tepi()
    val onTanah = if (dipilih) Warna.onPrimary else Warna.onTanah
    val rumput = ImageBitmap.imageResource(R.drawable.rumput)
    Box(
        modifier
            .fillMaxHeight()
            .then(if (onPilih == null) Modifier else Modifier.clickable(onClick = onPilih))
            .clearAndSetSemantics {
                contentDescription = isi.keterangan
                selected = dipilih
                if (onPilih != null) {
                    role = Role.Button
                    onClick {
                        onPilih()
                        true
                    }
                }
            }
            .drawBehind {
                val atas = size.height - pita.toPx() - tinggiTanah().toPx()
                val kaki = size.height - pita.toPx()
                val tebal = minOf(TEBAL.toPx(), size.width / 4)
                val muka = size.width - tebal
                drawRect(tanah, Offset(0f, kaki), Size(size.width, size.height - kaki))
                gambarBalok(Rect(0f, atas, muka, kaki), tebal, tanah, warnaAtas = warnaTepi)
                drawRect(warnaTepi, Offset(0f, atas), Size(muka, TEPI.toPx()))
                val tinggiRumput = TINGGI_RUMPUT.toPx()
                val alas = atas - tebal / 2
                gambarWarna(rumput, warnaTepi, Offset(tebal / 2, alas - tinggiRumput), Size(muka, tinggiRumput))
            },
    ) {
        if (isi.tampilNilai && isi.nilai > 0) {
            NilaiTeras(isi.nilai, tinggiTanah, pita, garis, tertutup = dipilih, bawahLabel = bawahLabel)
        }
        Column(
            Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(pita)
                .then(if (dipilih) Modifier.background(Warna.primary) else Modifier),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            if (isi.hari != null) {
                Text(isi.hari, style = MaterialTheme.typography.labelSmall, color = onTanah, maxLines = 1)
            }
            Text(
                isi.angka,
                style = MaterialTheme.typography.titleLarge,
                color = onTanah,
                maxLines = 1,
                autoSize = if (isi.hari == null) ANGKA_SEMPIT else null,
            )
        }
    }
}

/**
 * The number sits in the ground; on a low terrace it sits above it, unless the capybara stands there.
 * It steps aside for the limit at [garis], which would otherwise strike it through.
 */
@Composable
private fun BoxScope.NilaiTeras(
    nilai: Double,
    tinggiTanah: () -> Dp,
    pita: Dp,
    garis: Dp,
    tertutup: Boolean,
    bawahLabel: Boolean,
) {
    val gaya = MaterialTheme.typography.titleLarge.copy(
        fontSize = MaterialTheme.typography.titleMedium.fontSize * 1.15f,
        lineHeight = MaterialTheme.typography.titleMedium.lineHeight,
        textAlign = TextAlign.Center,
    )
    val ruang = with(LocalDensity.current) { gaya.lineHeight.toDp() }
    val muat = tinggiTanah() >= TEPI + ruang + 2.dp
    if (!muat && tertutup) return
    // A number above a low terrace has to clear the top face; the grass may pass behind it.
    val dasar = tinggiTanah() + if (muat) -(TEPI + ruang + 2.dp) else TEBAL / 2 + 2.dp
    val tercoret = garis > dasar && garis < dasar + ruang
    if (tercoret && !muat && bawahLabel) return
    val letak = when {
        !tercoret -> dasar
        muat -> (garis - ruang - 1.dp).coerceAtLeast(0.dp)
        else -> garis + 2.dp
    }
    Text(
        angkaJam(nilai),
        style = gaya,
        color = if (muat) Warna.onTanah else Warna.ink,
        maxLines = 1,
        modifier = Modifier.align(Alignment.BottomCenter).offset { IntOffset(0, -(pita + letak).roundToPx()) },
    )
}

@Composable
private fun BoxScope.GarisBatas(
    batas: BatasLanskap,
    skala: Dp,
    pita: Dp,
    puncak: List<State<Float>>,
    labelKiri: Boolean,
) {
    val nilai by animateFloatAsState(batas.nilai.toFloat(), GERAK, label = "batas")
    val (warnaLangit, warnaTanah) = Warna.onPrimaryContainer to Warna.onTanah
    Box(
        Modifier.fillMaxSize().drawBehind {
            val y = size.height - (pita + skala * nilai).toPx()
            val putus = PathEffect.dashPathEffect(floatArrayOf(6.dp.toPx(), 4.dp.toPx()))
            val lebar = size.width / puncak.size
            puncak.forEachIndexed { urutan, tinggi ->
                // In front of a terrace the line must stand out against the ground, not the sky.
                val warna = if (tinggi.value > nilai) warnaTanah else warnaLangit
                clipRect(left = lebar * urutan, right = lebar * (urutan + 1)) {
                    drawLine(warna, Offset(0f, y), Offset(size.width, y), 2.dp.toPx(), pathEffect = putus)
                }
            }
        },
    )
    Text(
        batas.label,
        style = MaterialTheme.typography.labelSmall,
        color = Warna.onPrimaryContainer,
        modifier = Modifier
            .align(if (labelKiri) Alignment.BottomStart else Alignment.BottomEnd)
            .offset { IntOffset(0, -(pita + skala * nilai).roundToPx()) }
            .background(Warna.biru)
            .padding(horizontal = 6.dp, vertical = 1.dp),
    )
}

/** Walks to the selected terrace, one hop per day. */
@Composable
private fun PejalanTeras(
    penghuni: PenghuniLanskap,
    dipilih: Int,
    lebarKolom: Dp,
    pita: Dp,
    tinggiTanah: (Int) -> Dp,
) {
    val letak = remember { Animatable(dipilih.toFloat()) }
    var hadap by remember { mutableFloatStateOf(1f) }
    LaunchedEffect(dipilih) {
        val jarak = dipilih - letak.value
        if (jarak == 0f) return@LaunchedEffect
        hadap = sign(jarak)
        val lama = (abs(jarak) * LANGKAH_MS).roundToInt().coerceAtMost(JALAN_MAKS_MS)
        letak.animateTo(dipilih.toFloat(), tween(lama, easing = LinearEasing))
    }
    // A shorter week can replace a longer one while the capybara is still on its way.
    Box(
        Modifier
            .offset {
                val tempat = letak.value
                val x = lebarKolom * (tempat + 0.5f) - UKURAN_KAPIBARA.width / 2
                IntOffset(x.roundToPx(), 0)
            }
            .fillMaxHeight(),
    ) {
        Kapibara(
            penghuni.suasana,
            Modifier
                .align(Alignment.BottomStart)
                .offset {
                    val dasar = tinggiLompat(letak.value, tinggiTanah)
                    IntOffset(0, -(pita + dasar + TEBAL / 2 - 1.dp).roundToPx())
                }
                .size(UKURAN_KAPIBARA)
                .graphicsLayer { scaleX = hadap }
                .clickable(MutableInteractionSource(), indication = null, onClick = penghuni.onTekan)
                .semantics {
                    role = Role.Button
                    contentDescription = penghuni.keterangan
                },
            ayun = { 16f * sin(2 * PI * letak.value).toFloat() },
        )
    }
}

/** Ground height at a place between two terraces, with a hop over the higher one. */
private fun tinggiLompat(tempat: Float, tinggiTanah: (Int) -> Dp): Dp {
    val kiri = tempat.toInt()
    val maju = tempat - kiri
    val dari = tinggiTanah(kiri)
    if (maju == 0f) return dari
    val ke = tinggiTanah(kiri + 1)
    val puncak = maxOf(dari, ke) + 9.dp
    return if (maju < 0.5f) {
        val sisa = 1 - 2 * maju
        puncak + (dari - puncak) * (sisa * sisa)
    } else {
        val turun = 2 * maju - 1
        puncak + (ke - puncak) * (turun * turun)
    }
}
