package com.example.smartcalendar.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.example.smartcalendar.R

/** Nunito (OFL, see assets/lisensi.txt), round-ended like the mascot: one variable file, one entry per weight. */
@OptIn(ExperimentalTextApi::class)
private val Huruf = FontFamily(
    listOf(FontWeight.SemiBold, FontWeight.Bold, FontWeight.ExtraBold).map { tebal ->
        Font(
            R.font.nunito,
            tebal,
            variationSettings = FontVariation.Settings(FontVariation.weight(tebal.weight)),
        )
    },
)

private fun gaya(ukuran: Int, tinggi: Int, tebal: FontWeight, jarak: Float = 0f) = TextStyle(
    fontFamily = Huruf,
    fontWeight = tebal,
    fontSize = ukuran.sp,
    lineHeight = tinggi.sp,
    letterSpacing = jarak.em,
)

/** Page titles and numbers. */
private fun judul(ukuran: Int, tinggi: Int) =
    gaya(ukuran, tinggi, FontWeight.ExtraBold).copy(fontFeatureSettings = "tnum")

val Typography = Typography(
    displayLarge = judul(68, 72),
    displayMedium = judul(46, 50),
    displaySmall = judul(34, 40),
    headlineLarge = judul(30, 36),
    headlineMedium = judul(24, 30),
    headlineSmall = judul(20, 26),
    titleLarge = judul(20, 26),
    titleMedium = gaya(16, 22, FontWeight.ExtraBold),
    bodyLarge = gaya(16, 24, FontWeight.SemiBold),
    bodyMedium = gaya(14, 20, FontWeight.SemiBold),
    bodySmall = gaya(12, 17, FontWeight.SemiBold),
    labelLarge = gaya(14, 18, FontWeight.ExtraBold, 0.01f),
    labelMedium = gaya(12, 16, FontWeight.Bold, 0.01f),
    labelSmall = gaya(12, 16, FontWeight.Bold, 0.01f),
)
