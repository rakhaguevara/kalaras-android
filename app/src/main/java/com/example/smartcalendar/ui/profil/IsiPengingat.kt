package com.example.smartcalendar.ui.profil

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.HorizontalDivider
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
import com.example.smartcalendar.R
import com.example.smartcalendar.data.Jam
import com.example.smartcalendar.data.KalenderRepository
import com.example.smartcalendar.pengingat.tampilkanPengingat
import com.example.smartcalendar.ui.komponen.BarisSaklar
import com.example.smartcalendar.ui.komponen.Laras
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
    "Kalender" to KalenderWidgetReceiver::class.java,
    "Tanggal" to TanggalWidgetReceiver::class.java,
    "Beban" to BebanWidgetReceiver::class.java,
    "Tenggat" to DeadlineWidgetReceiver::class.java,
)

/** Deadline reminder switch and widget installer, inside the settings panel. */
@Composable
internal fun IsiPengingat(aktif: Boolean, onEvent: (ProfilEvent) -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var pesan by remember { mutableStateOf<String?>(null) }

    fun nyalakan() {
        val boleh = NotificationManagerCompat.from(context).areNotificationsEnabled()
        pesan = if (boleh) null else IZIN_DITOLAK
        if (boleh) onEvent(ProfilEvent.AturPengingat(true))
    }
    val mintaIzin = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { nyalakan() }

    val gambar = if (aktif) R.drawable.laras_dukung else R.drawable.laras_memohon
    Laras(gambar, Modifier.fillMaxWidth().height(140.dp))
    BarisSaklar("Pengingat tenggat", "Saat tenggat tinggal 2 hari dan belum ada waktu kerja", aktif) { nyala ->
        when {
            !nyala -> onEvent(ProfilEvent.AturPengingat(false))

            // Before Android 13 there is no runtime permission to ask for.
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU ->
                mintaIzin.launch(Manifest.permission.POST_NOTIFICATIONS)

            else -> nyalakan()
        }
    }
    pesan?.let { Text(it, style = MaterialTheme.typography.bodyMedium, color = Warna.caution) }
    HorizontalDivider(color = Warna.outline)
    Text("Pasang widget di layar utama", style = MaterialTheme.typography.titleMedium)
    WIDGET.chunked(2).forEach { baris ->
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            baris.forEach { (nama, penerima) ->
                TombolSekunder(
                    nama,
                    {
                        scope.launch {
                            val diminta = GlanceAppWidgetManager(context).requestPinGlanceAppWidget(penerima)
                            pesan = if (diminta) null else "Tekan lama layar utama, lalu pilih Widget."
                        }
                    },
                    Modifier.weight(1f),
                )
            }
        }
    }
    if (BuildConfig.DEBUG) TombolCobaNotifikasi()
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
