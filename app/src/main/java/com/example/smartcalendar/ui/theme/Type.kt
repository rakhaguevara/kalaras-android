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

/** Plus Jakarta Sans (OFL, see assets/lisensi.txt): one variable file, one entry per weight in use. */
@OptIn(ExperimentalTextApi::class)
private val Huruf = FontFamily(
    listOf(FontWeight.Medium, FontWeight.SemiBold, FontWeight.Bold).map { tebal ->
        Font(
            R.font.plus_jakarta_sans,
            tebal,
            variationSettings = FontVariation.Settings(FontVariation.weight(tebal.weight)),
        )
    },
)

/** Sofia Sans Extra Condensed (same licence file): page titles and numbers only. */
@OptIn(ExperimentalTextApi::class)
private val HurufJudul = FontFamily(
    listOf(FontWeight.Bold, FontWeight.ExtraBold).map { tebal ->
        Font(
            R.font.sofia_sans_extra_condensed,
            tebal,
            variationSettings = FontVariation.Settings(FontVariation.weight(tebal.weight)),
        )
    },
)

private fun judul(ukuran: Int, tinggi: Int, tebal: FontWeight = FontWeight.ExtraBold) = TextStyle(
    fontFamily = HurufJudul,
    fontWeight = tebal,
    fontSize = ukuran.sp,
    lineHeight = tinggi.sp,
    fontFeatureSettings = "tnum",
)

val Typography = Typography(
    displayLarge = judul(88, 84),
    displayMedium = judul(56, 56),
    displaySmall = judul(40, 42),
    headlineLarge = judul(40, 42),
    headlineMedium = judul(28, 32),
    headlineSmall = judul(24, 28, FontWeight.Bold),
    titleLarge = judul(24, 28, FontWeight.Bold),
    titleMedium = TextStyle(fontFamily = Huruf, fontWeight = FontWeight.SemiBold, fontSize = 16.sp, lineHeight = 22.sp),
    bodyLarge = TextStyle(fontFamily = Huruf, fontWeight = FontWeight.Medium, fontSize = 16.sp, lineHeight = 24.sp),
    bodyMedium = TextStyle(fontFamily = Huruf, fontWeight = FontWeight.Medium, fontSize = 14.sp, lineHeight = 20.sp),
    bodySmall = TextStyle(fontFamily = Huruf, fontWeight = FontWeight.Medium, fontSize = 12.sp, lineHeight = 17.sp),
    labelLarge = TextStyle(
        fontFamily = Huruf,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 18.sp,
        letterSpacing = 0.01.em,
    ),
    labelMedium = TextStyle(
        fontFamily = Huruf,
        fontWeight = FontWeight.SemiBold,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.02.em,
    ),
    labelSmall = TextStyle(
        fontFamily = Huruf,
        fontWeight = FontWeight.SemiBold,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.02.em,
    ),
)
