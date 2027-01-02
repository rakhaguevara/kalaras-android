package com.example.smartcalendar.ui.komponen

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.MotionDurationScale
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.example.smartcalendar.R
import com.example.smartcalendar.engine.KategoriBeban
import com.example.smartcalendar.engine.SuasanaPet
import kotlin.math.roundToInt
import kotlinx.coroutines.delay

/** Share of a mascot picture below the feet, so a caller can stand Laras on a line. */
internal const val BAWAH_KAKI = 0.04f

/** The picture for a mood. The mood comes from the hours of a day, never stored. */
@DrawableRes
fun SuasanaPet.gambar(): Int = when (this) {
    SuasanaPet.SEGAR -> R.drawable.laras_segar
    SuasanaPet.BIASA -> R.drawable.laras_biasa
    SuasanaPet.MENGANTUK -> R.drawable.laras_mengantuk
}

/** The picture for the load band of a score; an overloaded day shows the tower of papers. */
@DrawableRes
fun KategoriBeban.gambar(): Int = when (this) {
    KategoriBeban.RINGAN -> R.drawable.laras_segar
    KategoriBeban.PADAT -> R.drawable.laras_biasa
    KategoriBeban.OVERLOAD -> R.drawable.laras_overload
}

/** The mood that matches a load band. */
fun KategoriBeban.suasana(): SuasanaPet = when (this) {
    KategoriBeban.RINGAN -> SuasanaPet.SEGAR
    KategoriBeban.PADAT -> SuasanaPet.BIASA
    KategoriBeban.OVERLOAD -> SuasanaPet.MENGANTUK
}

/** Laras the capybara, Kalaras' mascot. Decorative unless the caller adds semantics. */
@Composable
fun Laras(@DrawableRes gambar: Int, modifier: Modifier = Modifier) {
    Image(painterResource(gambar), contentDescription = null, modifier)
}

/** Six square frames side by side; [jeda] is the rest between two plays and [diam] the frame shown then. */
enum class GerakLaras(@DrawableRes val strip: Int, val durasi: List<Long>, val jeda: Long = 0, val diam: Int = 0) {
    KEDIP(R.drawable.laras_kedip, listOf(200, 70, 70, 90, 70, 200), jeda = 5000),
    KOKI(R.drawable.laras_koki_gerak, List(6) { 130L }, diam = 2),
    MIKIR(R.drawable.laras_mikir_gerak, listOf(200, 160, 160, 200, 160, 160)),
}

/** Frame [bingkai] of a strip. The frame is read while drawing, so a new frame does not recompose. */
@Composable
internal fun BingkaiLaras(@DrawableRes strip: Int, modifier: Modifier = Modifier, bingkai: () -> Int) {
    val gambar = ImageBitmap.imageResource(strip)
    Spacer(
        modifier.drawBehind {
            val sisi = gambar.height
            drawImage(
                gambar,
                srcOffset = IntOffset(sisi * bingkai(), 0),
                srcSize = IntSize(sisi, sisi),
                dstSize = IntSize(size.width.roundToInt(), size.height.roundToInt()),
            )
        },
    )
}

/** Plays [gerak] while on screen; stays on its still frame when the system turns animations off. */
@Composable
fun LarasBergerak(gerak: GerakLaras, modifier: Modifier = Modifier) {
    var bingkai by remember(gerak) { mutableIntStateOf(gerak.diam) }
    LaunchedEffect(gerak) {
        if (coroutineContext[MotionDurationScale]?.scaleFactor == 0f) return@LaunchedEffect
        while (true) {
            delay(gerak.jeda)
            gerak.durasi.forEachIndexed { urutan, lama ->
                bingkai = urutan
                delay(lama)
            }
            bingkai = gerak.diam
        }
    }
    BingkaiLaras(gerak.strip, modifier) { bingkai }
}

/** Laras on the meadow, for pages without a calendar of their own. */
@Composable
fun PanggungLaras(@DrawableRes gambar: Int, modifier: Modifier = Modifier, ukuran: Dp = 160.dp) {
    LatarLanskap(Pemandangan.BUNGA, modifier) {
        Laras(gambar, Modifier.align(Alignment.BottomCenter).padding(bottom = 8.dp).size(ukuran))
    }
}
