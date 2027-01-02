package com.example.smartcalendar.widget

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color as WarnaAndroid
import android.graphics.Paint
import android.util.TypedValue
import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.core.content.res.ResourcesCompat
import androidx.glance.ColorFilter
import androidx.glance.GlanceModifier
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.LocalContext
import androidx.glance.LocalSize
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.ContentScale
import androidx.glance.layout.Row
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.unit.ColorProvider
import com.example.smartcalendar.R
import com.example.smartcalendar.data.Tema
import com.example.smartcalendar.engine.RincianSkor
import com.example.smartcalendar.engine.SuasanaPet
import com.example.smartcalendar.ui.komponen.gambar
import com.example.smartcalendar.ui.theme.Palet
import com.example.smartcalendar.ui.theme.tepi
import java.time.LocalDate
import kotlin.math.ceil

/*
 * The landscape of the app in the parts Glance can draw: boxes, tinted images, and text as an image.
 */

/** Off when the user hides Laras in Profil. */
internal val LocalPetTampil = staticCompositionLocalOf { true }

private const val SKOR_PENUH = 100f
private val TEPI = 5.dp

/** Ground left under a day without load. */
private val DASAR = 8.dp
private val UKURAN_LARAS = 52.dp

/** A heading in the app's own display font, which a launcher cannot load, so it is sent as a tinted image. */
@Composable
internal fun Judul(teks: String, ukuran: Int, warna: ColorProvider = warna { ink }) {
    val context = LocalContext.current
    val metrik = context.resources.displayMetrics
    val cat = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = WarnaAndroid.WHITE
        typeface = ResourcesCompat.getFont(context, R.font.nunito)
        fontVariationSettings = "'wght' 800"
        textSize = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, ukuran.toFloat(), metrik)
    }
    val lebar = ceil(cat.measureText(teks)).toInt().coerceAtLeast(1)
    val tinggi = ceil(cat.descent() - cat.ascent()).toInt()
    val gambar = Bitmap.createBitmap(metrik, lebar, tinggi, Bitmap.Config.ARGB_8888)
    Canvas(gambar).drawText(teks, 0f, -cat.ascent(), cat)
    Image(
        ImageProvider(gambar),
        contentDescription = teks,
        modifier = GlanceModifier.size((lebar / metrik.density).dp, (tinggi / metrik.density).dp),
        colorFilter = ColorFilter.tint(warna),
    )
}

/** The landscape of Beranda behind [isi]; day or night follows the theme. */
@Composable
internal fun Langit(isi: @Composable () -> Unit) {
    val gambar = when (LocalTema.current) {
        Tema.PERANGKAT -> R.drawable.pemandangan_widget
        Tema.TERANG -> R.drawable.pemandangan_jawa_siang
        Tema.GELAP -> R.drawable.pemandangan_jawa_malam
    }
    Box(kartu { langit }) {
        Image(ImageProvider(gambar), contentDescription = null, GlanceModifier.fillMaxSize(), ContentScale.Crop)
        isi()
    }
}

/** Draws nothing when the user hid her in Profil. */
@Composable
internal fun LarasWidget(suasana: SuasanaPet) {
    if (!LocalPetTampil.current) return
    val gambar = ImageProvider(suasana.gambar())
    Image(gambar, contentDescription = null, GlanceModifier.size(UKURAN_LARAS))
}

/** A terrace edge with [tinggi] of ground below it. */
@Composable
internal fun Tanah(
    tinggi: Dp,
    modifier: GlanceModifier = GlanceModifier.fillMaxWidth(),
    tepi: Palet.() -> Color = { tepiRingan },
    isi: @Composable () -> Unit = {},
) {
    Column(modifier) {
        Box(GlanceModifier.fillMaxWidth().height(TEPI).background(warna(tepi))) {}
        Box(
            GlanceModifier.fillMaxWidth().height(tinggi).background(warna { tanah }),
            contentAlignment = Alignment.Center,
            content = isi,
        )
    }
}

/** The week as terraces in the lower [ruang] of the widget, with Laras on [hariIni] when she fits. */
@Composable
internal fun TerasPekan(harian: List<RincianSkor>, hariIni: LocalDate, suasana: SuasanaPet, ruang: Dp) {
    val puncak = (ruang - UKURAN_LARAS - TEPI - DASAR).coerceAtLeast(DASAR)
    fun tinggiTanah(hari: RincianSkor): Dp = DASAR + puncak * (hari.skor / SKOR_PENUH)

    Box(GlanceModifier.fillMaxSize(), contentAlignment = Alignment.BottomStart) {
        Row(GlanceModifier.fillMaxWidth(), verticalAlignment = Alignment.Bottom) {
            harian.forEach { hari ->
                val kolom = GlanceModifier.defaultWeight().padding(horizontal = 3.dp)
                Tanah(tinggiTanah(hari), kolom, { tepi(hari.kategori) })
            }
        }
        val urutan = harian.indexOfFirst { it.tanggal == hariIni }
        if (urutan < 0) return@Box
        val pijakan = tinggiTanah(harian[urutan]) + TEPI
        if (pijakan + UKURAN_LARAS <= ruang) {
            val lebar = LocalSize.current.width
            val kiri = (lebar / harian.size * (urutan + 0.5f) - UKURAN_LARAS / 2)
                .coerceIn(0.dp, (lebar - UKURAN_LARAS).coerceAtLeast(0.dp))
            Box(GlanceModifier.padding(start = kiri, bottom = pijakan)) { LarasWidget(suasana) }
        }
    }
}
