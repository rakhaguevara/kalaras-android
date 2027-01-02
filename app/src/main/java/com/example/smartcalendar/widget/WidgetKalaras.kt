package com.example.smartcalendar.widget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.appwidget.updateAll
import androidx.glance.background
import androidx.glance.color.ColorProvider
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.padding
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextAlign
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.example.smartcalendar.MainActivity
import com.example.smartcalendar.data.Jam
import com.example.smartcalendar.data.KalenderRepository
import com.example.smartcalendar.data.Keadaan
import com.example.smartcalendar.data.PreferensiRepository
import com.example.smartcalendar.data.Tema
import com.example.smartcalendar.ui.theme.Palet
import com.example.smartcalendar.ui.theme.PaletGelap
import com.example.smartcalendar.ui.theme.PaletTerang
import org.koin.core.component.KoinComponent
import org.koin.core.component.get

/** Shared loading for every Kalaras widget. Nothing personal is drawn while logged out. */
abstract class WidgetKalaras :
    GlanceAppWidget(),
    KoinComponent {

    // Each widget adapts to the size the user gives it.
    override val sizeMode: SizeMode = SizeMode.Exact

    @Composable
    protected abstract fun Isi(keadaan: Keadaan, jam: Jam)

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val preferensi = get<PreferensiRepository>()
        val repo = get<KalenderRepository>()
        val jam = get<Jam>()
        provideContent {
            val sesi by preferensi.sesi.collectAsState(initial = null)
            val keadaan by repo.keadaan.collectAsState()
            CompositionLocalProvider(
                LocalTema provides (sesi?.tema ?: Tema.PERANGKAT),
                LocalPetTampil provides (sesi?.petTampil ?: true),
            ) {
                when {
                    sesi == null -> Unit
                    sesi?.sudahMasuk != true -> BelumMasuk()
                    else -> Isi(keadaan, jam)
                }
            }
        }
    }
}

suspend fun perbaruiSemuaWidget(context: Context) {
    listOf(KalenderWidget(), TanggalWidget(), BebanWidget(), DeadlineWidget()).forEach { it.updateAll(context) }
}

@Composable
private fun BelumMasuk() {
    Box(kartu().padding(12.dp), contentAlignment = Alignment.Center) {
        Teks("Masuk untuk melihat jadwalmu.", tengah = true, baris = 3)
    }
}

internal val LocalTema = staticCompositionLocalOf { Tema.PERANGKAT }

/** A palette color for a widget: fixed to the theme chosen in the app, or switched by the launcher. */
@Composable
internal fun warna(pilih: Palet.() -> Color): ColorProvider = when (LocalTema.current) {
    Tema.PERANGKAT -> ColorProvider(day = PaletTerang.pilih(), night = PaletGelap.pilih())
    Tema.TERANG -> ColorProvider(PaletTerang.pilih())
    Tema.GELAP -> ColorProvider(PaletGelap.pilih())
}

/** Rounded widget background that opens the app when tapped. */
@Composable
internal fun kartu(latar: Palet.() -> Color = { surface }): GlanceModifier = GlanceModifier
    .fillMaxSize()
    .background(warna(latar))
    .cornerRadius(18.dp)
    .clickable(actionStartActivity<MainActivity>())

@Composable
internal fun Teks(
    teks: String,
    ukuran: TextUnit = 13.sp,
    warna: ColorProvider = warna { onSurfaceMuted },
    tebal: Boolean = false,
    tengah: Boolean = false,
    modifier: GlanceModifier = GlanceModifier,
    baris: Int = 2,
) {
    Text(
        teks,
        modifier = modifier,
        style = TextStyle(
            color = warna,
            fontSize = ukuran,
            fontWeight = if (tebal) FontWeight.Bold else FontWeight.Normal,
            textAlign = if (tengah) TextAlign.Center else TextAlign.Start,
        ),
        maxLines = baris,
    )
}
