package com.example.smartcalendar.widget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.LocalSize
import androidx.glance.action.ActionParameters
import androidx.glance.action.actionParametersOf
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.lazy.LazyColumn
import androidx.glance.appwidget.lazy.items
import androidx.glance.appwidget.state.updateAppWidgetState
import androidx.glance.background
import androidx.glance.currentState
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.size
import com.example.smartcalendar.data.Jam
import com.example.smartcalendar.data.Keadaan
import com.example.smartcalendar.engine.StatusTugas
import com.example.smartcalendar.engine.ekspansi
import com.example.smartcalendar.pengingat.tenggatTeks
import com.example.smartcalendar.ui.komponen.bulanTahun
import com.example.smartcalendar.ui.komponen.jamTeks
import com.example.smartcalendar.ui.komponen.tanggal
import com.example.smartcalendar.ui.theme.Warna
import java.time.LocalDate

private val TAMPIL_TUGAS = booleanPreferencesKey("tampil_tugas")
private val KUNCI_TUGAS = ActionParameters.Key<Boolean>("tugas")

/** Height from which today's agenda also fits under the month grid. */
private val TINGGI_AGENDA = 330.dp

/**
 * The big widget: a month calendar as the main page and the to-do list as the second one.
 * Android widgets cannot be swiped sideways (the launcher owns that gesture), so two tabs switch pages.
 */
class KalenderWidget : WidgetKalaras() {
    @Composable
    override fun Isi(keadaan: Keadaan, jam: Jam) {
        val tampilTugas = currentState<Preferences>()[TAMPIL_TUGAS] ?: false
        Column(KARTU.padding(12.dp)) {
            Row(GlanceModifier.fillMaxWidth()) {
                Tab("Kalender", dipilih = !tampilTugas, tugas = false, GlanceModifier.defaultWeight())
                Tab("Tugas", dipilih = tampilTugas, tugas = true, GlanceModifier.defaultWeight())
            }
            if (tampilTugas) DaftarTugas(keadaan, jam) else Bulan(keadaan, jam)
        }
    }
}

@Composable
private fun Tab(teks: String, dipilih: Boolean, tugas: Boolean, modifier: GlanceModifier) {
    Box(
        modifier
            .height(36.dp)
            .cornerRadius(18.dp)
            .background(if (dipilih) Warna.primaryContainer else Warna.surface)
            .clickable(actionRunCallback<GantiHalaman>(actionParametersOf(KUNCI_TUGAS to tugas))),
        contentAlignment = Alignment.Center,
    ) {
        Teks(teks, warna = if (dipilih) Warna.onPrimaryContainer else Warna.onSurfaceMuted, tebal = true, baris = 1)
    }
}

// Halaman kalender
@Composable
private fun Bulan(keadaan: Keadaan, jam: Jam) {
    val hariIni = jam.hariIni()
    val awal = hariIni.withDayOfMonth(1)
    val akhir = awal.plusMonths(1).minusDays(1)
    val berAcara = ekspansi(keadaan.kalender.acaraAktif, awal, akhir, jam.zona)
        .map { it.mulai.tanggal(jam.zona) }
        .toSet()
    // Monday first; null fills the days before the 1st and after the last day.
    val sel: List<LocalDate?> = List(awal.dayOfWeek.value - 1) { null } +
        (1..akhir.dayOfMonth).map { awal.withDayOfMonth(it) }

    Teks(
        hariIni.bulanTahun(),
        ukuran = 15.sp,
        warna = Warna.ink,
        tebal = true,
        modifier = GlanceModifier.padding(top = 8.dp, bottom = 4.dp),
    )
    Row(GlanceModifier.fillMaxWidth()) {
        listOf("Sn", "Sl", "Rb", "Km", "Jm", "Sb", "Mg").forEach {
            Teks(it, ukuran = 11.sp, tengah = true, modifier = GlanceModifier.defaultWeight(), baris = 1)
        }
    }
    // A Glance column holds at most 10 children, so the weeks sit in their own column.
    Column(GlanceModifier.fillMaxWidth()) {
        sel.chunked(7).forEach { minggu ->
            Row(GlanceModifier.fillMaxWidth()) {
                (0..6).forEach { indeks ->
                    val tanggal = minggu.getOrNull(indeks)
                    SelTanggal(tanggal, tanggal == hariIni, tanggal in berAcara, GlanceModifier.defaultWeight())
                }
            }
        }
    }
    if (LocalSize.current.height >= TINGGI_AGENDA) AgendaHariIni(keadaan, jam)
}

@Composable
private fun SelTanggal(tanggal: LocalDate?, hariIni: Boolean, adaAcara: Boolean, modifier: GlanceModifier) {
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        if (tanggal == null) return@Column
        Box(
            GlanceModifier.size(22.dp).cornerRadius(11.dp).background(if (hariIni) Warna.primary else Warna.surface),
            contentAlignment = Alignment.Center,
        ) {
            Teks(
                tanggal.dayOfMonth.toString(),
                ukuran = 12.sp,
                warna = if (hariIni) Warna.onPrimary else Warna.ink,
                tengah = true,
                baris = 1,
            )
        }
        // Dot under days that have something scheduled.
        Box(GlanceModifier.size(4.dp).cornerRadius(2.dp).background(if (adaAcara) Warna.primary else Warna.surface)) {}
    }
}

@Composable
private fun AgendaHariIni(keadaan: Keadaan, jam: Jam) {
    val hari = jam.hariIni()
    val agenda = ekspansi(keadaan.kalender.acaraAktif, hari, hari, jam.zona).sortedBy { it.mulai }.take(3)
    Column(GlanceModifier.fillMaxWidth().padding(top = 8.dp)) {
        if (agenda.isEmpty()) Teks("Hari ini kosong.")
        agenda.forEach { Teks("${it.mulai.jamTeks(jam.zona)}  ${it.judul}", warna = Warna.ink, baris = 1) }
    }
}

// Halaman tugas
@Composable
private fun DaftarTugas(keadaan: Keadaan, jam: Jam) {
    val tugas = keadaan.kalender.tugas.filter { it.status == StatusTugas.BELUM }.sortedBy { it.deadline }
    if (tugas.isEmpty()) {
        Teks("Tidak ada tugas yang menunggu.", modifier = GlanceModifier.padding(top = 12.dp))
        return
    }
    LazyColumn(GlanceModifier.fillMaxWidth().padding(top = 8.dp)) {
        items(tugas) {
            Column(GlanceModifier.fillMaxWidth().padding(vertical = 6.dp)) {
                Teks(it.judul, ukuran = 14.sp, warna = Warna.ink, tebal = true, baris = 1)
                Teks(it.tenggatTeks(jam.zona), ukuran = 12.sp, baris = 1)
            }
        }
    }
}

/** Remembers which page this widget instance shows. */
class GantiHalaman : ActionCallback {
    override suspend fun onAction(context: Context, glanceId: GlanceId, parameters: ActionParameters) {
        updateAppWidgetState(context, glanceId) { it[TAMPIL_TUGAS] = parameters[KUNCI_TUGAS] == true }
        KalenderWidget().update(context, glanceId)
    }
}

class KalenderWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = KalenderWidget()
}
