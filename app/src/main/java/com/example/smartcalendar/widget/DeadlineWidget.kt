package com.example.smartcalendar.widget

import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.layout.Column
import androidx.glance.layout.padding
import com.example.smartcalendar.data.Jam
import com.example.smartcalendar.data.Keadaan
import com.example.smartcalendar.engine.StatusTugas
import com.example.smartcalendar.pengingat.tenggatTeks
import com.example.smartcalendar.ui.theme.Warna

/** The nearest unfinished deadline and whether it has a work slot. */
class DeadlineWidget : WidgetKalaras() {
    @Composable
    override fun Isi(keadaan: Keadaan, jam: Jam) {
        val kalender = keadaan.kalender
        val tugas = kalender.tugas
            .filter { it.status == StatusTugas.BELUM && it.deadline.isAfter(jam.sekarang()) }
            .minByOrNull { it.deadline }

        Column(KARTU.padding(16.dp)) {
            if (tugas == null) {
                Teks("Tidak ada tenggat yang menunggu.")
            } else {
                Teks(tugas.judul, ukuran = 16.sp, warna = Warna.ink, tebal = true)
                Teks(tugas.tenggatTeks(jam.zona))
                val berslot = kalender.acaraAktif.any { it.tugasId == tugas.id }
                Teks(if (berslot) "Sudah ada slot kerja." else "Belum ada slot kerja.")
            }
        }
    }
}

class DeadlineWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = DeadlineWidget()
}
