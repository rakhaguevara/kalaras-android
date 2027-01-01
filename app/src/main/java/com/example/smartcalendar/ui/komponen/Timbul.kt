package com.example.smartcalendar.ui.komponen

import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

internal val TEBAL_BALOK = 5.dp

/** The same light as the rendered assets: from the top left, so the right side is in shade. */
private fun Color.sisiAtas() = lerp(this, Color.White, 0.28f)

private fun Color.sisiSamping() = lerp(this, Color.Black, 0.35f)

/** A block seen from slightly above and to the left: [muka] in front, [tebal] deep up and to the right. */
internal fun DrawScope.gambarBalok(muka: Rect, tebal: Float, warna: Color, warnaAtas: Color = warna) {
    drawRect(warna, muka.topLeft, muka.size)
    val atas = Path().apply {
        moveTo(muka.left, muka.top)
        lineTo(muka.left + tebal, muka.top - tebal)
        lineTo(muka.right + tebal, muka.top - tebal)
        lineTo(muka.right, muka.top)
        close()
    }
    drawPath(atas, warnaAtas.sisiAtas())
    val samping = Path().apply {
        moveTo(muka.right, muka.top)
        lineTo(muka.right + tebal, muka.top - tebal)
        lineTo(muka.right + tebal, muka.bottom - tebal)
        lineTo(muka.right, muka.bottom)
        close()
    }
    drawPath(samping, warna.sisiSamping())
}

/** The same depth for a rounded card: its own thickness shows below it. Place it before `clip`. */
fun Modifier.timbulBulat(warna: Color, lengkung: Dp, tebal: Dp = TEBAL_BALOK): Modifier = drawBehind {
    drawRoundRect(warna.sisiSamping(), Offset(0f, tebal.toPx()), size, CornerRadius(lengkung.toPx()))
}

/**
 * Turns a square data block into a 3D bar. The depth is drawn outside the bounds, above and to the right,
 * so the front keeps the exact size of the data and the layout does not move.
 */
fun Modifier.timbul(warna: Color, tebal: Dp = TEBAL_BALOK): Modifier = drawBehind {
    gambarBalok(Rect(Offset.Zero, size), tebal.toPx(), warna)
}
