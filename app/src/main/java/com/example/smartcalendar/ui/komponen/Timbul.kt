package com.example.smartcalendar.ui.komponen

import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

internal val TEBAL_BALOK = 5.dp

/** The mascot is shaded with one flat darker band, so depth here is the same. */
internal fun Color.sisiGelap() = lerp(this, Color.Black, 0.28f)

/**
 * A band of [tepi] showing [tebal] below a rounded block. It is drawn outside the bounds, so the block keeps
 * its size and the layout does not move. Place it before `clip`.
 */
fun Modifier.alas(tepi: Color, lengkung: Dp, tebal: Dp = TEBAL_BALOK): Modifier = drawBehind {
    drawRoundRect(tepi, Offset(0f, tebal.toPx()), size, CornerRadius(lengkung.toPx()))
}

/** [alas] in a darker shade of the block's own color [warna]. */
fun Modifier.timbulBulat(warna: Color, lengkung: Dp, tebal: Dp = TEBAL_BALOK): Modifier =
    alas(warna.sisiGelap(), lengkung, tebal)
