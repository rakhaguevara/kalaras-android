package com.example.smartcalendar.ui.profil

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.app.NotificationManagerCompat
import androidx.glance.appwidget.GlanceAppWidgetManager
import com.example.smartcalendar.BuildConfig
import com.example.smartcalendar.data.Jam
import com.example.smartcalendar.data.KalenderRepository
import com.example.smartcalendar.pengingat.tampilkanPengingat
import com.example.smartcalendar.ui.komponen.KartuPermukaan
import com.example.smartcalendar.ui.komponen.TombolSekunder
import com.example.smartcalendar.ui.theme.Warna
import com.example.smartcalendar.widget.BebanWidgetReceiver
import com.example.smartcalendar.widget.DeadlineWidgetReceiver
import com.example.smartcalendar.widget.KalenderWidgetReceiver
import com.example.smartcalendar.widget.TanggalWidgetReceiver
import kotlinx.coroutines.launch
import org.koin.compose.koinInject

private const val IZIN_DITOLAK = "Notifikasi masih mati. Nyalakan lewat Pengaturan HP, bagian Notifikasi."

private val WIDGET = listOf(
    "kalender" to KalenderWidgetReceiver::class.java,
    "tanggal" to TanggalWidgetReceiver::class.java,
    "beban" to BebanWidgetReceiver::class.java,
    "deadline" to DeadlineWidgetReceiver::class.java,
)

/** Deadline reminder switch and widget installer. */
@Composable
internal fun KartuPengingat(aktif: Boolean, onEvent: (ProfilEvent) -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var pesan by remember { mutableStateOf<String?>(null) }

    fun nyalakan() {
        val boleh = NotificationManagerCompat.from(context).areNotificationsEnabled()
        pesan = if (boleh) null else IZIN_DITOLAK
        if (boleh) onEvent(ProfilEvent.AturPengingat(true))
    }
    val mintaIzin = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { nyalakan() }

    KartuPermukaan(Modifier.fillMaxWidth()) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Pengingat dan widget", style = MaterialTheme.typography.titleLarge)
            Text(
                "Kamu diingatkan bila tenggat tinggal 2 hari dan belum ada slot kerja.",
                style = MaterialTheme.typography.bodySmall,
                color = Warna.onSurfaceMuted,
            )
            TombolSekunder(
                if (aktif) "Matikan pengingat" else "Aktifkan pengingat",
                {
                    when {
                        aktif -> onEvent(ProfilEvent.AturPengingat(false))

                        // Before Android 13 there is no runtime permission to ask for.
                        Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU ->
                            mintaIzin.launch(Manifest.permission.POST_NOTIFICATIONS)

                        else -> nyalakan()
                    }
                },
                Modifier.fillMaxWidth(),
            )
            WIDGET.forEach { (nama, penerima) ->
                TombolSekunder(
                    "Pasang widget $nama",
                    {
                        scope.launch {
                            val diminta = GlanceAppWidgetManager(context).requestPinGlanceAppWidget(penerima)
                            pesan = if (diminta) null else "Tekan lama layar utama, lalu pilih Widget."
                        }
                    },
                    Modifier.fillMaxWidth(),
                )
            }
            if (BuildConfig.DEBUG) TombolCobaNotifikasi()
            pesan?.let {
                Text(it, style = MaterialTheme.typography.bodySmall, color = Warna.caution)
            }
        }
    }
}

/** Debug builds only: the demo data rarely has a task due within 48 hours. */
@Composable
private fun TombolCobaNotifikasi() {
    val context = LocalContext.current
    val repo: KalenderRepository = koinInject()
    val jam: Jam = koinInject()
    TombolSekunder(
        "Coba notifikasi (debug)",
        {
            repo.keadaan.value.kalender.tugas.minByOrNull { it.deadline }
                ?.let { tampilkanPengingat(context, it, jam.zona) }
        },
        Modifier.fillMaxWidth(),
    )
}
