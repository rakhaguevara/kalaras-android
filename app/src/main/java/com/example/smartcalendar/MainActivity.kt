package com.example.smartcalendar

import android.animation.ValueAnimator
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.os.Process
import android.os.SystemClock
import android.view.View
import android.view.ViewTreeObserver
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.toArgb
import androidx.core.graphics.drawable.toDrawable
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.smartcalendar.data.Tema
import com.example.smartcalendar.ui.KerangkaAplikasi
import com.example.smartcalendar.ui.KerangkaViewModel
import com.example.smartcalendar.ui.theme.KalarasTheme
import com.example.smartcalendar.ui.theme.PaletGelap
import com.example.smartcalendar.ui.theme.PaletTerang
import org.koin.androidx.viewmodel.ext.android.viewModel

/** Long enough for the logo animation (400 ms) to finish, counted from process start. */
private const val DURASI_LOGO_MS = 500L

class MainActivity : ComponentActivity() {
    private val kerangka: KerangkaViewModel by viewModel()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val state by kerangka.state.collectAsStateWithLifecycle()
            // shortcut: the splash itself follows the phone, not this choice; use setSplashScreenTheme if that matters.
            val gelap = when (state.sesi?.tema) {
                Tema.TERANG -> false
                Tema.GELAP -> true
                Tema.PERANGKAT, null -> isSystemInDarkTheme()
            }
            LaunchedEffect(gelap) { aturJendela(gelap) }
            KalarasTheme(gelap) { KerangkaAplikasi() }
        }
        tahanLayarPembuka()
    }

    /** System bar icons and the color behind the screens follow the theme chosen in the app. */
    private fun aturJendela(gelap: Boolean) {
        val bilah = if (gelap) {
            SystemBarStyle.dark(Color.TRANSPARENT)
        } else {
            SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
        }
        enableEdgeToEdge(bilah, bilah)
        // Also replaces the theme's logo, which belongs to the splash only.
        val palet = if (gelap) PaletGelap else PaletTerang
        window.setBackgroundDrawable(palet.background.toArgb().toDrawable())
    }

    /** Keeps the splash up until the session is read and, on a cold start, the logo animation is done. */
    private fun tahanLayarPembuka() {
        // Only Android 12+ animates the logo, and not when animations are turned off.
        val beranimasi = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && ValueAnimator.areAnimatorsEnabled()
        val minimal = if (beranimasi) DURASI_LOGO_MS else 0L
        val isi = findViewById<View>(android.R.id.content)
        isi.viewTreeObserver.addOnPreDrawListener(
            object : ViewTreeObserver.OnPreDrawListener {
                override fun onPreDraw(): Boolean {
                    val siap = kerangka.state.value.sesi != null &&
                        SystemClock.uptimeMillis() - Process.getStartUptimeMillis() >= minimal
                    if (siap) isi.viewTreeObserver.removeOnPreDrawListener(this)
                    return siap
                }
            },
        )
    }
}
