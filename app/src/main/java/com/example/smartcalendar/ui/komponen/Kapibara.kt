package com.example.smartcalendar.ui.komponen

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.vector.Group
import androidx.compose.ui.graphics.vector.Path as PathVektor
import androidx.compose.ui.graphics.vector.PathNode
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.graphics.vector.VectorComposable
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import com.example.smartcalendar.engine.KategoriBeban
import com.example.smartcalendar.engine.SuasanaPet
import com.example.smartcalendar.ui.theme.Warna

/** Size on the landscape; the feet touch the bottom edge. Any other size keeps this ratio. */
internal val UKURAN_KAPIBARA = DpSize(58.dp, 47.dp)
private const val LEBAR = 116f
private const val TINGGI = 94f

/** Lying down, the whole body is this much lower. */
private const val TURUN_TIDUR = 14f

private val BULU = Color(0xFFB98250)
private val KAKI = Color(0xFFA06D40)
private val KAKI_JAUH = Color(0xFF8F5F37)
private val MONCONG = Color(0xFF7A4E2D)
private val MATA = Color(0xFF2A1C12)
private val JERUK = Color(0xFFF0952B)
private val DAUN = Color(0xFF4F7736)

private fun jalur(data: String) = PathParser().parsePathString(data).toNodes()

private val BADAN = jalur("M10 42C12 26 30 20 50 22L74 18 78 66C60 74 28 74 14 68 8 62 8 52 10 42Z")

/** With the head down the shoulder would stick out, so the back slopes into the neck. */
private val BADAN_TIDUR = jalur("M10 42C12 26 30 20 50 22C62 23 72 30 80 42L78 66C60 74 28 74 14 68 8 62 8 52 10 42Z")
private val KEPALA = jalur("M62 18 68 8 78 9 80 16 104 21 110 30V43L104 49H78L62 46Z")
private val UJUNG_MONCONG = jalur("M98 21 104 21 110 30V43L104 49H97Z")
private val TELINGA = jalur("M66 9 76 8 75 17 68 18Z")
private val BENTUK_MATA = jalur("M82 24h6v5h-6z")
private val BUAH = jalur("M74 5a8 8 0 1 0 16 0a8 8 0 1 0 -16 0z")
private val TANGKAI = jalur("M82 -3 90 -7 88 0Z")

/**
 * The mascot, drawn from the prototype. Its mood comes from the hours of a day, never stored.
 * [ayun] is the leg swing in degrees while it walks. Decorative unless the caller adds semantics.
 */
@Composable
fun Kapibara(suasana: SuasanaPet, modifier: Modifier = Modifier, ayun: () -> Float = { 0f }) {
    val lukisan = rememberVectorPainter(
        defaultWidth = LEBAR.dp,
        defaultHeight = TINGGI.dp,
        viewportWidth = LEBAR,
        viewportHeight = TINGGI,
        autoMirror = false,
    ) { _, _ ->
        val tidur = suasana == SuasanaPet.MENGANTUK
        // The leaf rises above the drawing, so everything starts 8 lower.
        Group(translationY = if (tidur) 8f + TURUN_TIDUR else 8f) {
            if (!tidur) {
                Kaki(24f, 62f, 24f, KAKI_JAUH, ayun())
                Kaki(70f, 62f, 24f, KAKI_JAUH, -ayun())
            }
            Isi(if (tidur) BADAN_TIDUR else BADAN, BULU)
            if (!tidur) {
                Kaki(34f, 64f, 22f, KAKI, -ayun())
                Kaki(60f, 64f, 22f, KAKI, ayun())
            }
            KepalaKapibara(suasana)
        }
    }
    Image(lukisan, contentDescription = null, modifier)
}

@Composable
@VectorComposable
private fun KepalaKapibara(suasana: SuasanaPet) {
    val tidur = suasana == SuasanaPet.MENGANTUK
    Group(translationX = if (tidur) 4f else 0f, translationY = if (tidur) 20f else 0f) {
        Isi(KEPALA, BULU)
        Isi(UJUNG_MONCONG, MONCONG)
        Isi(TELINGA, MONCONG)
        val bukaan = when (suasana) {
            SuasanaPet.SEGAR -> 1f
            SuasanaPet.BIASA -> 0.55f
            SuasanaPet.MENGANTUK -> 0.35f
        }
        // The lid comes down from above: the eye shrinks toward its lower edge.
        Group(scaleY = bukaan, pivotY = 29f) { Isi(BENTUK_MATA, MATA) }
        if (!tidur) {
            Isi(BUAH, JERUK)
            Isi(TANGKAI, DAUN)
        }
    }
}

@Composable
@VectorComposable
private fun Kaki(x: Float, y: Float, panjang: Float, warna: Color, putaran: Float) {
    Group(rotation = putaran, pivotX = x + 5.5f, pivotY = y) {
        Isi(remember(x, y, panjang) { jalur("M$x ${y}h11v${panjang}h-11z") }, warna)
    }
}

@Composable
@VectorComposable
private fun Isi(bentuk: List<PathNode>, warna: Color) {
    PathVektor(pathData = bentuk, fill = SolidColor(warna))
}

/** The mood that matches a load band. */
fun KategoriBeban.suasana(): SuasanaPet = when (this) {
    KategoriBeban.RINGAN -> SuasanaPet.SEGAR
    KategoriBeban.PADAT -> SuasanaPet.BIASA
    KategoriBeban.OVERLOAD -> SuasanaPet.MENGANTUK
}

// Hills of the prototype in a 390 x 180 box.
private fun bukit(data: String): Path = PathParser().parsePathString(data).toPath()
private val BUKIT_JAUH = bukit("M0 90 62 58 118 82 196 34 268 74 322 48 390 84V180H0Z")
private val BUKIT_DEKAT = bukit("M0 130 84 96 158 122 236 88 318 118 390 98V180H0Z")

/** Two rows of hills in the lower part of the area, stretched to its width. */
internal fun DrawScope.gambarBukit(jauh: Color, dekat: Color) {
    val bagian = 0.78f
    val atas = size.height * (1 - bagian)
    drawContext.canvas.save()
    drawContext.canvas.translate(0f, atas)
    scale(size.width / 390f, size.height * bagian / 180f, pivot = Offset.Zero) {
        drawPath(BUKIT_JAUH, jauh)
        drawPath(BUKIT_DEKAT, dekat)
    }
    drawContext.canvas.restore()
}

/** Sky and hills behind [isi]. */
@Composable
internal fun LatarLanskap(modifier: Modifier = Modifier, isi: @Composable BoxScope.() -> Unit) {
    val (jauh, dekat) = Warna.bukitJauh to Warna.bukitDekat
    Box(modifier.background(Warna.biru).drawBehind { gambarBukit(jauh, dekat) }, content = isi)
}

/** Picture with the capybara on one terrace, for pages without a calendar of their own. */
@Composable
fun PanggungKapibara(suasana: SuasanaPet, modifier: Modifier = Modifier, lebar: Dp = 150.dp) {
    LatarLanskap(modifier) {
        Box(Modifier.align(Alignment.BottomCenter).fillMaxWidth().height(40.dp).background(Warna.tanah)) {
            Box(Modifier.fillMaxWidth().height(9.dp).background(Warna.tepiRingan))
        }
        Kapibara(
            suasana,
            Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 39.dp)
                .size(lebar, lebar * (TINGGI / LEBAR)),
        )
    }
}
