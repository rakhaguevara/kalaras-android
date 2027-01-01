package com.example.smartcalendar.widget

import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.min
import androidx.compose.ui.unit.sp
import androidx.glance.ColorFilter
import androidx.glance.GlanceModifier
import androidx.glance.ImageProvider
import androidx.glance.LocalSize
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.size
import com.example.smartcalendar.MainActivity
import com.example.smartcalendar.R
import com.example.smartcalendar.data.Jam
import com.example.smartcalendar.data.Keadaan
import com.example.smartcalendar.engine.analisisMinggu
import com.example.smartcalendar.ui.komponen.label
import com.example.smartcalendar.ui.theme.status

/** Round widget: today's load score with its band word, the same number the app shows. */
class BebanWidget : WidgetKalaras() {
    @Composable
    override fun Isi(keadaan: Keadaan, jam: Jam) {
        val hari = jam.hariIni()
        val rincian = analisisMinggu(keadaan.kalender, hari, keadaan.profil).hari(hari) ?: return
        val ukuran = LocalSize.current
        val diameter = min(ukuran.width, ukuran.height)

        Box(GlanceModifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Box(
                GlanceModifier
                    .size(diameter)
                    .background(
                        ImageProvider(R.drawable.widget_bulat),
                        colorFilter = ColorFilter.tint(warna { surface }),
                    )
                    .clickable(actionStartActivity<MainActivity>()),
                contentAlignment = Alignment.Center,
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Teks("Hari ini", ukuran = 11.sp, baris = 1)
                    Teks(rincian.skor.toString(), ukuran = 32.sp, warna = warna { ink }, tebal = true)
                    Teks(
                        rincian.kategori.label,
                        warna = warna { status(rincian.kategori).aksen },
                        tebal = true,
                        baris = 1,
                    )
                }
            }
        }
    }
}

class BebanWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = BebanWidget()
}
