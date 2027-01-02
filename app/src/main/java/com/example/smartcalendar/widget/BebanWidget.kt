package com.example.smartcalendar.widget

import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceModifier
import androidx.glance.LocalContext
import androidx.glance.LocalSize
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.padding
import com.example.smartcalendar.data.Jam
import com.example.smartcalendar.data.Keadaan
import com.example.smartcalendar.engine.analisisMinggu
import com.example.smartcalendar.engine.keadaanPet
import com.example.smartcalendar.ui.komponen.label

/** Height of the words at the top at normal text size, kept clear of the capybara. */
private val TINGGI_KEPALA = 72.dp

/** Today's load score with its band word, over the week as a small landscape. */
class BebanWidget : WidgetKalaras() {
    @Composable
    override fun Isi(keadaan: Keadaan, jam: Jam) {
        val hari = jam.hariIni()
        val minggu = analisisMinggu(keadaan.kalender, hari, keadaan.profil)
        val rincian = minggu.hari(hari) ?: return

        val besarHuruf = LocalContext.current.resources.configuration.fontScale
        Langit {
            TerasPekan(
                minggu.harian,
                hari,
                keadaanPet(keadaan.kalender, hari, keadaan.profil).suasana,
                ruang = LocalSize.current.height - TINGGI_KEPALA * besarHuruf,
            )
            Column(GlanceModifier.padding(start = 14.dp, top = 10.dp)) {
                Teks("Beban hari ini", ukuran = 12.sp, warna = warna { onLangitMuted }, baris = 1)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Judul(rincian.skor.toString(), ukuran = 32)
                    Teks(
                        rincian.kategori.label,
                        ukuran = 14.sp,
                        warna = warna { ink },
                        tebal = true,
                        modifier = GlanceModifier.padding(start = 8.dp),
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
