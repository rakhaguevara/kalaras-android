package com.example.smartcalendar.pengingat

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.example.smartcalendar.data.Jam
import com.example.smartcalendar.data.KalenderRepository
import com.example.smartcalendar.data.PreferensiRepository
import com.example.smartcalendar.engine.tugasPerluDiingatkan
import com.example.smartcalendar.widget.perbaruiSemuaWidget
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.flow.first
import org.koin.core.component.KoinComponent
import org.koin.core.component.get

private const val NAMA_KERJA = "pengingat_deadline"
private const val SELANG_JAM = 6L

/** Turns the periodic deadline check on or off. */
fun aturJadwalPengingat(context: Context, aktif: Boolean) {
    val pengelola = WorkManager.getInstance(context)
    if (!aktif) {
        pengelola.cancelUniqueWork(NAMA_KERJA)
        return
    }
    val permintaan = PeriodicWorkRequestBuilder<PekerjaPengingat>(SELANG_JAM, TimeUnit.HOURS).build()
    pengelola.enqueueUniquePeriodicWork(NAMA_KERJA, ExistingPeriodicWorkPolicy.KEEP, permintaan)
}

/** Android runs this in the background, even when the app is closed. */
class PekerjaPengingat(context: Context, parameter: WorkerParameters) :
    CoroutineWorker(context, parameter),
    KoinComponent {

    override suspend fun doWork(): Result {
        val preferensi = get<PreferensiRepository>()
        val sesi = preferensi.sesi.first()
        if (sesi.sudahMasuk && sesi.pengingatAktif) {
            val jam = get<Jam>()
            val sudah = preferensi.sudahDiingatkan()
            val terkirim = tugasPerluDiingatkan(get<KalenderRepository>().keadaan.value.kalender, jam.sekarang())
                .filter { it.id !in sudah && tampilkanPengingat(applicationContext, it, jam.zona) }
                .map { it.id }
            if (terkirim.isNotEmpty()) preferensi.tandaiDiingatkan(terkirim.toSet())
        }
        perbaruiSemuaWidget(applicationContext)
        return Result.success()
    }
}
