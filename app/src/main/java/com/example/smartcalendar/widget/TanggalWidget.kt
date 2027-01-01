package com.example.smartcalendar.widget

import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceModifier
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.padding
import com.example.smartcalendar.data.Jam
import com.example.smartcalendar.data.Keadaan
import com.example.smartcalendar.engine.ekspansi
import com.example.smartcalendar.engine.keadaanPet
import com.example.smartcalendar.engine.namaHari
import com.example.smartcalendar.ui.komponen.bulan

/** The date on the sky, with the number of events written in the ground. */
class TanggalWidget : WidgetKalaras() {
    @Composable
    override fun Isi(keadaan: Keadaan, jam: Jam) {
        val hari = jam.hariIni()
        val agenda = ekspansi(keadaan.kalender.acaraAktif, hari, hari, jam.zona).size

        Langit {
            Column(GlanceModifier.padding(start = 14.dp, top = 10.dp)) {
                Teks("${namaHari(hari)}, ${hari.bulan()}", ukuran = 12.sp, warna = warna { onBiruMuted }, baris = 1)
                Judul(hari.dayOfMonth.toString(), ukuran = 46)
            }
            Column(GlanceModifier.fillMaxSize(), verticalAlignment = Alignment.Bottom) {
                Box(GlanceModifier.fillMaxWidth().padding(end = 8.dp), contentAlignment = Alignment.BottomEnd) {
                    KapibaraWidget(keadaanPet(keadaan.kalender, hari, keadaan.profil).suasana)
                }
                Tanah(30.dp) {
                    Teks(
                        if (agenda == 0) "Kosong" else "$agenda agenda",
                        warna = warna { onTanah },
                        tebal = true,
                        baris = 1,
                    )
                }
            }
        }
    }
}

class TanggalWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = TanggalWidget()
}
