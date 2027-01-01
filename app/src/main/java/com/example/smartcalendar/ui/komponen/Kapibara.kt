package com.example.smartcalendar.ui.komponen

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.example.smartcalendar.R
import com.example.smartcalendar.engine.KategoriBeban
import com.example.smartcalendar.engine.SuasanaPet
import com.example.smartcalendar.ui.theme.Warna
import kotlin.math.roundToInt

/** Size on the landscape; the feet touch the bottom edge. Any other size keeps this ratio. */
internal val UKURAN_KAPIBARA = DpSize(58.dp, 47.dp)
private const val LEBAR = 116f
private const val TINGGI = 94f

/** Leg swing in degrees past which the walking frame replaces the standing one. */
private const val AMBANG_LANGKAH = 6f

/**
 * The mascot, rendered from the 3D models in `aset3d/`. Its mood comes from the hours of a day, never stored.
 * [ayun] is the leg swing in degrees while it walks. Decorative unless the caller adds semantics.
 */
@Composable
fun Kapibara(suasana: SuasanaPet, modifier: Modifier = Modifier, ayun: () -> Float = { 0f }) {
    val ayunKini by rememberUpdatedState(ayun)
    // Only a change of frame recomposes, not every step of the swing.
    val langkah by remember {
        derivedStateOf {
            val sudut = ayunKini()
            if (sudut > AMBANG_LANGKAH) 1 else if (sudut < -AMBANG_LANGKAH) -1 else 0
        }
    }
    Image(painterResource(gambarKapibara(suasana, langkah)), contentDescription = null, modifier)
}

@DrawableRes
private fun gambarKapibara(suasana: SuasanaPet, langkah: Int): Int = when (suasana) {
    SuasanaPet.SEGAR -> when (langkah) {
        1 -> R.drawable.kapibara_segar_a
        -1 -> R.drawable.kapibara_segar_b
        else -> R.drawable.kapibara_segar
    }
    SuasanaPet.BIASA -> when (langkah) {
        1 -> R.drawable.kapibara_biasa_a
        -1 -> R.drawable.kapibara_biasa_b
        else -> R.drawable.kapibara_biasa
    }
    SuasanaPet.MENGANTUK -> R.drawable.kapibara_mengantuk
}

/** The mood that matches a load band. */
fun KategoriBeban.suasana(): SuasanaPet = when (this) {
    KategoriBeban.RINGAN -> SuasanaPet.SEGAR
    KategoriBeban.PADAT -> SuasanaPet.BIASA
    KategoriBeban.OVERLOAD -> SuasanaPet.MENGANTUK
}

/** Share of the area's height that the mountains take. */
private const val BAGIAN_GUNUNG = 0.78f

/** Left, top and width of the cloud as shares of the area, where no screen writes on the sky. */
private const val AWAN_KIRI = 0.75f
private const val AWAN_ATAS = 0.44f
private const val AWAN_LEBAR = 0.2f

/** Sky, a cloud and mountains behind [isi]. The pictures are white; the theme gives them their color. */
@Composable
internal fun LatarLanskap(modifier: Modifier = Modifier, isi: @Composable BoxScope.() -> Unit) {
    val (jauh, dekat) = Warna.bukitJauh to Warna.bukitDekat
    // White by day; at night a cloud a little lighter than the sky, not a black one.
    val awan = if (Warna.surface.luminance() > 0.5f) Warna.surface else lerp(Warna.biru, Color.White, 0.25f)
    val gunungJauh = ImageBitmap.imageResource(R.drawable.bukit_jauh)
    val gunungDekat = ImageBitmap.imageResource(R.drawable.bukit_dekat)
    val gambarAwan = ImageBitmap.imageResource(R.drawable.awan)
    Box(
        modifier.background(Warna.biru).drawBehind {
            val lebarAwan = size.width * AWAN_LEBAR
            gambarWarna(
                gambarAwan,
                awan,
                Offset(size.width * AWAN_KIRI, size.height * AWAN_ATAS),
                Size(lebarAwan, lebarAwan * gambarAwan.height / gambarAwan.width),
            )
            val tinggiGunung = size.height * BAGIAN_GUNUNG
            listOf(gunungJauh to jauh, gunungDekat to dekat).forEach { (gambar, warna) ->
                gambarWarna(gambar, warna, Offset(0f, size.height - tinggiGunung), Size(size.width, tinggiGunung))
            }
        },
        content = isi,
    )
}

/** A white shaded picture multiplied by [warna], stretched to [ukuran] at [letak]. */
internal fun DrawScope.gambarWarna(gambar: ImageBitmap, warna: Color, letak: Offset, ukuran: Size) {
    drawImage(
        gambar,
        dstOffset = IntOffset(letak.x.roundToInt(), letak.y.roundToInt()),
        dstSize = IntSize(ukuran.width.roundToInt(), ukuran.height.roundToInt()),
        colorFilter = ColorFilter.tint(warna, BlendMode.Modulate),
    )
}

/** Picture with the capybara on one terrace, for pages without a calendar of their own. */
@Composable
fun PanggungKapibara(suasana: SuasanaPet, modifier: Modifier = Modifier, lebar: Dp = 150.dp) {
    LatarLanskap(modifier) {
        val (tanah, tepi) = Warna.tanah to Warna.tepiRingan
        val rumput = ImageBitmap.imageResource(R.drawable.rumput)
        Box(
            Modifier.align(Alignment.BottomCenter).fillMaxWidth().height(40.dp).drawBehind {
                drawRect(tanah)
                drawRect(tepi, size = Size(size.width, 9.dp.toPx()))
                val tinggi = 9.dp.toPx()
                val lebar = tinggi * rumput.width / rumput.height
                // The picture repeats so the blades keep their shape on any width.
                var x = 0f
                while (x < size.width) {
                    gambarWarna(rumput, tepi, Offset(x, 1.dp.toPx() - tinggi), Size(lebar, tinggi))
                    x += lebar
                }
            },
        )
        Kapibara(
            suasana,
            Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 39.dp)
                .size(lebar, lebar * (TINGGI / LEBAR)),
        )
    }
}
