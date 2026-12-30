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
import com.example.smartcalendar.ui.KerangkaAplikasi
import com.example.smartcalendar.ui.KerangkaViewModel
import com.example.smartcalendar.ui.theme.KalarasTheme
import org.koin.androidx.viewmodel.ext.android.viewModel

/** Long enough for the logo animation (400 ms) to finish, counted from process start. */
private const val DURASI_LOGO_MS = 500L

class MainActivity : ComponentActivity() {
    private val kerangka: KerangkaViewModel by viewModel()

    override fun onCreate(savedInstanceState: Bundle?) {
        // Light only (DESIGN-PWA: dark mode is not part of the demo), so system bar icons stay dark.
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
        )
        super.onCreate(savedInstanceState)
        // The theme's logo belongs to the splash only, not behind the screens.
        window.setBackgroundDrawableResource(R.color.latar)
        setContent {
            KalarasTheme { KerangkaAplikasi() }
        }
        tahanLayarPembuka()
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
