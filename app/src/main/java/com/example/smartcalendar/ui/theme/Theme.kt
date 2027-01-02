package com.example.smartcalendar.ui.theme

import androidx.compose.foundation.shape.CornerSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.unit.dp

private fun skema(palet: Palet, gelap: Boolean) = (if (gelap) darkColorScheme() else lightColorScheme()).copy(
    primary = palet.primary,
    onPrimary = palet.onPrimary,
    primaryContainer = palet.primaryContainer,
    onPrimaryContainer = palet.onPrimaryContainer,
    secondary = palet.ink,
    onSecondary = palet.onInk,
    secondaryContainer = palet.primaryContainer,
    onSecondaryContainer = palet.onPrimaryContainer,
    tertiary = palet.ai,
    onTertiary = palet.onAi,
    tertiaryContainer = palet.aiContainer,
    onTertiaryContainer = palet.onAiContainer,
    background = palet.background,
    onBackground = palet.onSurface,
    surface = palet.surface,
    onSurface = palet.onSurface,
    surfaceVariant = palet.surfaceAlt,
    onSurfaceVariant = palet.onSurfaceMuted,
    surfaceContainerLowest = palet.surface,
    surfaceContainerLow = palet.surface,
    surfaceContainer = palet.surface,
    surfaceContainerHigh = palet.surface,
    surfaceContainerHighest = palet.surfaceAlt,
    outline = palet.outlineStrong,
    outlineVariant = palet.outline,
    error = palet.alert,
    onError = palet.onPrimary,
    errorContainer = palet.alertContainer,
    onErrorContainer = palet.onAlertContainer,
    inverseSurface = palet.ink,
    inverseOnSurface = palet.onInk,
    inversePrimary = (if (gelap) PaletTerang else PaletGelap).primary,
)

/** Radii, soft like the mascot: labels xs, blocks and bars sm, buttons and fields md, cards lg, sheets xl. */
object Bentuk {
    /** Small text labels: at their height a larger radius reads as a squashed pill. */
    val xs = RoundedCornerShape(6.dp)
    val sm = RoundedCornerShape(8.dp)
    val md = RoundedCornerShape(16.dp)
    val lg = RoundedCornerShape(20.dp)
    val xl = RoundedCornerShape(28.dp)

    /** Only the floating bar and its buttons. */
    val pil = RoundedCornerShape(percent = 50)

    /** Bottom sheet: rounded on top only. */
    val lembar = xl.copy(bottomStart = CornerSize(0), bottomEnd = CornerSize(0))
}

@Composable
fun KalarasTheme(gelap: Boolean, content: @Composable () -> Unit) {
    val palet = if (gelap) PaletGelap else PaletTerang
    val warna = remember(gelap) { skema(palet, gelap) }
    MaterialTheme(
        colorScheme = warna,
        typography = Typography,
        shapes = Shapes(
            extraSmall = Bentuk.xs,
            small = Bentuk.sm,
            medium = Bentuk.md,
            large = Bentuk.lg,
            extraLarge = Bentuk.xl,
        ),
    ) {
        // Text outside a Surface would otherwise stay black in the dark theme.
        CompositionLocalProvider(
            LocalPalet provides palet,
            LocalContentColor provides palet.onSurface,
            content = content,
        )
    }
}
