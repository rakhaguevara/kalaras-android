package com.example.smartcalendar.ui.theme

import androidx.compose.foundation.shape.CornerSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val SkemaTerang = lightColorScheme(
    primary = Warna.primary,
    onPrimary = Warna.onPrimary,
    primaryContainer = Warna.primaryContainer,
    onPrimaryContainer = Warna.onPrimaryContainer,
    secondary = Warna.ink,
    onSecondary = Warna.onInk,
    secondaryContainer = Warna.primaryContainer,
    onSecondaryContainer = Warna.onPrimaryContainer,
    tertiary = Warna.ai,
    onTertiary = Warna.onAi,
    tertiaryContainer = Warna.aiContainer,
    onTertiaryContainer = Warna.onAiContainer,
    background = Warna.background,
    onBackground = Warna.onSurface,
    surface = Warna.surface,
    onSurface = Warna.onSurface,
    surfaceVariant = Warna.surfaceAlt,
    onSurfaceVariant = Warna.onSurfaceMuted,
    surfaceContainerLowest = Warna.surface,
    surfaceContainerLow = Warna.surface,
    surfaceContainer = Warna.surface,
    surfaceContainerHigh = Warna.surface,
    surfaceContainerHighest = Warna.surfaceAlt,
    outline = Warna.outlineStrong,
    outlineVariant = Warna.outline,
    error = Warna.alert,
    onError = Warna.onPrimary,
    errorContainer = Warna.alertContainer,
    onErrorContainer = Warna.onAlertContainer,
)

/** Radii from DESIGN-PWA.md: sm 8, md 12, lg 20, xl 28. */
object Bentuk {
    val sm = RoundedCornerShape(8.dp)
    val md = RoundedCornerShape(12.dp)
    val lg = RoundedCornerShape(20.dp)
    val xl = RoundedCornerShape(28.dp)
    val pil = RoundedCornerShape(percent = 50)

    /** Bottom sheet: rounded on top only. */
    val lembar = xl.copy(bottomStart = CornerSize(0), bottomEnd = CornerSize(0))
}

@Composable
fun KalarasTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = SkemaTerang,
        typography = Typography,
        shapes = Shapes(
            extraSmall = Bentuk.sm,
            small = Bentuk.sm,
            medium = Bentuk.md,
            large = Bentuk.lg,
            extraLarge = Bentuk.xl,
        ),
        content = content,
    )
}
