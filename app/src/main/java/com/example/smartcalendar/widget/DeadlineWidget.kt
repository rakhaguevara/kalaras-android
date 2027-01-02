package com.example.smartcalendar.widget

import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.ColorFilter
import androidx.glance.GlanceModifier
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.LocalSize
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.cornerRadius
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.padding
import androidx.glance.layout.size
import com.example.smartcalendar.R
import com.example.smartcalendar.data.Jam
import com.example.smartcalendar.data.Keadaan
import com.example.smartcalendar.engine.Prioritas
import com.example.smartcalendar.engine.StatusTugas
import com.example.smartcalendar.pengingat.tenggatTeks
import com.example.smartcalendar.ui.komponen.label
import com.example.smartcalendar.ui.theme.catatan

/** Height from which the priority also fits above the title. */
private val TINGGI_PRIORITAS = 140.dp

/** The nearest unfinished deadline and whether it has a work slot, on a note colored by priority. */
class DeadlineWidget : WidgetKalaras() {
    @Composable
    override fun Isi(keadaan: Keadaan, jam: Jam) {
        val kalender = keadaan.kalender
        val tugas = kalender.tugas
            .filter { it.status == StatusTugas.BELUM && it.deadline.isAfter(jam.sekarang()) }
            .minByOrNull { it.deadline }

        val prioritas = tugas?.prioritas ?: Prioritas.RENDAH
        Box(kartu { catatan(prioritas).kertas }, contentAlignment = Alignment.TopCenter) {
            Image(
                ImageProvider(R.drawable.selotip),
                contentDescription = null,
                GlanceModifier.size(64.dp, 20.dp),
                colorFilter = ColorFilter.tint(warna { catatan(prioritas).selotip }),
            )
            Column(GlanceModifier.fillMaxSize().padding(start = 16.dp, end = 16.dp, top = 24.dp, bottom = 10.dp)) {
                if (tugas == null) {
                    Teks("Tidak ada tenggat yang menunggu.", warna = warna { ink })
                } else {
                    if (LocalSize.current.height >= TINGGI_PRIORITAS) LabelPrioritas(tugas.prioritas)
                    Teks(tugas.judul, ukuran = 16.sp, warna = warna { ink }, tebal = true)
                    Teks(tugas.tenggatTeks(jam.zona), warna = warna { ink }, baris = 1)
                    val berslot = kalender.acaraAktif.any { it.tugasId == tugas.id }
                    Teks(if (berslot) "Sudah dijadwalkan" else "Belum dijadwalkan", warna = warna { ink }, baris = 1)
                }
            }
        }
    }
}

@Composable
private fun LabelPrioritas(prioritas: Prioritas) {
    Box(GlanceModifier.padding(bottom = 6.dp)) {
        Teks(
            prioritas.label,
            ukuran = 12.sp,
            warna = warna { ink },
            modifier = GlanceModifier
                .background(warna { surface })
                .cornerRadius(6.dp)
                .padding(horizontal = 8.dp, vertical = 2.dp),
            baris = 1,
        )
    }
}

class DeadlineWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = DeadlineWidget()
}
