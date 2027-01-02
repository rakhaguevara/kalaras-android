package com.example.smartcalendar.pengingat

import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.graphics.BitmapFactory
import androidx.core.app.NotificationChannelCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.example.smartcalendar.MainActivity
import com.example.smartcalendar.R
import com.example.smartcalendar.engine.Tugas
import com.example.smartcalendar.ui.komponen.jamTeks
import com.example.smartcalendar.ui.komponen.panjang
import com.example.smartcalendar.ui.komponen.tanggal
import java.time.ZoneId

private const val SALURAN = "pengingat_deadline"

/** "Jumat, 1 Januari pukul 07.00" */
fun Tugas.tenggatTeks(zona: ZoneId): String = "${deadline.tanggal(zona).panjang()} pukul ${deadline.jamTeks(zona)}"

/** Returns false when the user has notifications turned off, so the task can be reminded later. */
fun tampilkanPengingat(context: Context, tugas: Tugas, zona: ZoneId): Boolean {
    val pengelola = NotificationManagerCompat.from(context)
    if (!pengelola.areNotificationsEnabled()) return false
    pengelola.createNotificationChannel(
        NotificationChannelCompat.Builder(SALURAN, NotificationManagerCompat.IMPORTANCE_DEFAULT)
            .setName("Pengingat deadline")
            .build(),
    )
    val buka = PendingIntent.getActivity(
        context,
        0,
        Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP),
        PendingIntent.FLAG_IMMUTABLE,
    )
    val notifikasi = NotificationCompat.Builder(context, SALURAN)
        .setSmallIcon(R.drawable.ic_notifikasi)
        .setLargeIcon(BitmapFactory.decodeResource(context.resources, R.drawable.laras_dukung))
        .setContentTitle("${tugas.judul} belum punya jadwal")
        .setContentText("Tenggat ${tugas.tenggatTeks(zona)}.")
        .setContentIntent(buka)
        .setAutoCancel(true)
        .build()
    return try {
        pengelola.notify(tugas.id.hashCode(), notifikasi)
        true
    } catch (_: SecurityException) {
        // The permission was withdrawn between the check and the call.
        false
    }
}
