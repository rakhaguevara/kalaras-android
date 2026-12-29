package com.example.smartcalendar.widget

import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceModifier
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.padding
import com.example.smartcalendar.data.Jam
import com.example.smartcalendar.data.Keadaan
import com.example.smartcalendar.engine.ekspansi
import com.example.smartcalendar.ui.komponen.bulanTahun
import com.example.smartcalendar.ui.komponen.panjang
import com.example.smartcalendar.ui.theme.Warna

/** Shaped like a desk calendar page: colored binding on top, big date below. */
class TanggalWidget : WidgetKalaras() {
    @Composable
    override fun Isi(keadaan: Keadaan, jam: Jam) {
        val hari = jam.hariIni()
        val agenda = ekspansi(keadaan.kalender.acaraAktif, hari, hari, jam.zona).size

        Column(KARTU, horizontalAlignment = Alignment.CenterHorizontally) {
            Column(
                GlanceModifier.fillMaxWidth().background(Warna.primary).padding(vertical = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Teks(hari.bulanTahun(), warna = Warna.onPrimary, tebal = true, baris = 1)
            }
            Teks(hari.dayOfMonth.toString(), ukuran = 40.sp, warna = Warna.ink, tebal = true)
            // "Senin, 28 Desember" -> "Senin"
            Teks(hari.panjang().substringBefore(','), baris = 1)
            Teks(if (agenda == 0) "Kosong" else "$agenda agenda", ukuran = 12.sp, baris = 1)
        }
    }
}

class TanggalWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = TanggalWidget()
}
