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
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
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
import com.example.smartcalendar.ui.theme.Bentuk
import com.example.smartcalendar.ui.theme.Warna
import com.example.smartcalendar.ui.theme.tepi
import java.time.LocalDate
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.math.sign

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

/** Sixteen columns are about 25 dp wide; two digits stay apart at 14 sp. */
private val ANGKA_SEMPIT = TextAutoSize.StepBased(minFontSize = 8.sp, maxFontSize = 14.sp)

private val TEPI = 9.dp

/** The tufts on the grass, and the small lift of whatever is written just above a terrace. */
private val TINGGI_PUCUK = 5.dp

private val UKURAN_LARAS = 68.dp

/** Room above the tallest terrace, so Laras always fits. */
private val RUANG_ATAS = 56.dp

/** What the terraces leave free for Laras when the height of the land is chosen. */
private val CADANGAN = 46.dp

/** Keeps the words above the birds, the sun and the moon of the picture. */
private val RUANG_LANGIT = 40.dp
private val GERAK = tween<Float>(420, easing = FastOutSlowInEasing)
private const val LANGKAH_MS = 190
private const val JALAN_MAKS_MS = 720

/**
 * A week (or a semester) as land: terrace height is the load, [kepala] is written on the sky above it.
 * The heights and the limit share one scale, from the day labels ([maksimum] is the full height).
 */
@Composable
internal fun Lanskap(
    pemandangan: Pemandangan,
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
    // The day strip and the land grow with the text, so the numbers stay clear of the limit.
    val besarHuruf = LocalDensity.current.fontScale.coerceIn(1f, 2f)
    val pita = 62.dp * besarHuruf
    LatarLanskap(pemandangan, modifier.fillMaxWidth(), dasar = pita) {
        Column {
            kepala()
            Spacer(Modifier.height(RUANG_LANGIT))
            val tinggiPenuh = (tinggi - 54.dp - CADANGAN) * besarHuruf
            BoxWithConstraints(Modifier.fillMaxWidth().height(pita + tinggiPenuh + RUANG_ATAS)) {
                val lebarKolom = maxWidth / teras.size
                val skala = tinggiPenuh / maksimum.toFloat()
                val puncak = teras.map { petak ->
                    animateFloatAsState(petak.nilai.toFloat(), GERAK, label = "teras")
                }
                // The label takes the half Laras is not standing in.
                val labelKiri = dipilih != null && dipilih >= teras.size / 2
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
                drawRect(tanah.sisiGelap(), Offset(0f, kaki), Size(size.width, size.height - kaki))
                val celah = minOf(3.dp.toPx(), size.width / 8)
                // The last pixels of a block hide behind the day strip, so only its top looks round.
                translate(celah, atas) {
                    clipRect(0f, -TINGGI_PUCUK.toPx(), size.width - celah * 2, kaki - atas) {
                        val ukuran = Size(size.width - celah * 2, kaki - atas + SUDUT_TANAH.toPx())
                        gambarTanah(tanah, warnaTepi, TEPI.toPx(), ukuran)
                    }
                }
            },
    ) {
        if (isi.tampilNilai && isi.nilai > 0) {
            NilaiTeras(isi.nilai, tinggiTanah, pita, garis, tertutup = dipilih, bawahLabel = bawahLabel)
        }
        // Orange, not primary: brown would disappear on the brown strip.
        val tulisan = if (dipilih) Warna.onJeruk else onTanah
        Column(
            Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(pita)
                .padding(horizontal = 3.dp, vertical = 6.dp)
                .then(if (dipilih) Modifier.clip(Bentuk.sm).background(Warna.jeruk) else Modifier),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            if (isi.hari != null) {
                Text(isi.hari, style = MaterialTheme.typography.labelSmall, color = tulisan, maxLines = 1)
            }
            Text(
                isi.angka,
                style = MaterialTheme.typography.titleLarge,
                color = tulisan,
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
    val dasar = tinggiTanah() + if (muat) -(TEPI + ruang + 2.dp) else TINGGI_PUCUK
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
            .offset { IntOffset(0, -(pita + skala * nilai + 4.dp).roundToPx()) }
            .padding(horizontal = 8.dp)
            .clip(Bentuk.xs)
            .background(Warna.langit)
            .padding(horizontal = 8.dp, vertical = 2.dp),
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
                val x = lebarKolom * (tempat + 0.5f) - UKURAN_LARAS / 2
                IntOffset(x.roundToPx(), 0)
            }
            .fillMaxHeight(),
    ) {
        val diri = Modifier
            .align(Alignment.BottomStart)
            .offset {
                val dasar = tinggiLompat(letak.value, tinggiTanah)
                IntOffset(0, -(pita + dasar - UKURAN_LARAS * BAWAH_KAKI).roundToPx())
            }
            .size(UKURAN_LARAS)
            .clickable(MutableInteractionSource(), indication = null, onClick = penghuni.onTekan)
            .semantics {
                role = Role.Button
                contentDescription = penghuni.keterangan
            }
        when {
            // Walking is drawn side on, facing right; flipped for the way back.
            letak.isRunning -> BingkaiLaras(R.drawable.laras_jalan, diri.graphicsLayer { scaleX = hadap }) {
                (letak.value * BINGKAI_PER_HARI).toInt().mod(JUMLAH_BINGKAI)
            }
            penghuni.suasana == SuasanaPet.SEGAR -> LarasBergerak(GerakLaras.KEDIP, diri)
            else -> Laras(penghuni.suasana.gambar(), diri)
        }
    }
}

private const val BINGKAI_PER_HARI = 4
private const val JUMLAH_BINGKAI = 6
private val SUDUT_TANAH = 10.dp

/**
 * A chunk of ground: round top corners, one darker band down its right side, and a scalloped grass cap of
 * [tinggiRumput] with two tufts. Drawn from the origin.
 */
internal fun DrawScope.gambarTanah(tanah: Color, rumput: Color, tinggiRumput: Float, ukuran: Size = size) {
    val sudut = CornerRadius(minOf(SUDUT_TANAH.toPx(), ukuran.width / 4))
    val bongkah = Path().apply {
        addRoundRect(RoundRect(Rect(Offset.Zero, ukuran), topLeft = sudut, topRight = sudut))
    }
    clipPath(bongkah) {
        drawRect(tanah, size = ukuran)
        val sisi = minOf(5.dp.toPx(), ukuran.width / 6)
        drawRect(tanah.sisiGelap(), Offset(ukuran.width - sisi, 0f), Size(sisi, ukuran.height))
        drawRect(rumput, size = Size(ukuran.width, tinggiRumput))
        // Round drips of grass over the dirt, spread evenly on any width.
        val jarak = 13.dp.toPx()
        val jumlah = (ukuran.width / jarak).roundToInt().coerceAtLeast(2)
        repeat(jumlah) { urutan ->
            val pusat = Offset(ukuran.width * (urutan + 0.5f) / jumlah, tinggiRumput - 1.dp.toPx())
            drawCircle(rumput, if (urutan % 2 == 0) 4.dp.toPx() else 2.5.dp.toPx(), pusat)
        }
    }
    val x = ukuran.width * 0.3f
    val ujung = Offset(x, 1.dp.toPx())
    val garis = 3.dp.toPx()
    drawLine(rumput, ujung, Offset(x - 3.dp.toPx(), -3.dp.toPx()), garis, StrokeCap.Round)
    drawLine(rumput, ujung, Offset(x + 3.dp.toPx(), -4.dp.toPx()), garis, StrokeCap.Round)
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
