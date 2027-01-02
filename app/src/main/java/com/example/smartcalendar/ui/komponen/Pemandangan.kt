package com.example.smartcalendar.ui.komponen

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.smartcalendar.R
import com.example.smartcalendar.engine.EngineConfig
import com.example.smartcalendar.ui.theme.LangitHangat
import com.example.smartcalendar.ui.theme.LangitMalam
import com.example.smartcalendar.ui.theme.LangitSiang
import com.example.smartcalendar.ui.theme.PaletGelap
import com.example.smartcalendar.ui.theme.Warna
import java.time.LocalTime

/** The time of day in a picture; [langit] continues the top edge of the picture upward. */
internal enum class WaktuLangit(val langit: Color) {
    PAGI(LangitHangat),
    SIANG(LangitSiang),
    SORE(LangitHangat),
    MALAM(LangitMalam),
}

/** The dark theme is always night and the light one never, so the text colours stay readable on the sky. */
internal fun waktuLangit(jam: Int, gelap: Boolean): WaktuLangit = when {
    gelap -> WaktuLangit.MALAM
    jam < 10 -> WaktuLangit.PAGI
    jam < 15 -> WaktuLangit.SIANG
    else -> WaktuLangit.SORE
}

/** The real clock, not the frozen demo one: the picture is scenery, not data. */
@Composable
internal fun waktuLangit(): WaktuLangit =
    waktuLangit(LocalTime.now(EngineConfig.ZONA_BAKU).hour, gelap = Warna === PaletGelap)

/** The five landscapes of the owner's Kalaras-Kebun package, one picture per time of day. */
internal enum class Pemandangan(
    @DrawableRes private val pagi: Int,
    @DrawableRes private val siang: Int,
    @DrawableRes private val sore: Int,
    @DrawableRes private val malam: Int,
) {
    BROMO(
        R.drawable.pemandangan_bromo_pagi,
        R.drawable.pemandangan_bromo_siang,
        R.drawable.pemandangan_bromo_sore,
        R.drawable.pemandangan_bromo_malam,
    ),
    RINJANI(
        R.drawable.pemandangan_rinjani_pagi,
        R.drawable.pemandangan_rinjani_siang,
        R.drawable.pemandangan_rinjani_sore,
        R.drawable.pemandangan_rinjani_malam,
    ),
    JAWA(
        R.drawable.pemandangan_jawa_pagi,
        R.drawable.pemandangan_jawa_siang,
        R.drawable.pemandangan_jawa_sore,
        R.drawable.pemandangan_jawa_malam,
    ),
    PAPUA(
        R.drawable.pemandangan_papua_pagi,
        R.drawable.pemandangan_papua_siang,
        R.drawable.pemandangan_papua_sore,
        R.drawable.pemandangan_papua_malam,
    ),
    BUNGA(
        R.drawable.pemandangan_bunga_pagi,
        R.drawable.pemandangan_bunga_siang,
        R.drawable.pemandangan_bunga_sore,
        R.drawable.pemandangan_bunga_malam,
    ),
    ;

    @DrawableRes
    fun gambar(waktu: WaktuLangit): Int = when (waktu) {
        WaktuLangit.PAGI -> pagi
        WaktuLangit.SIANG -> siang
        WaktuLangit.SORE -> sore
        WaktuLangit.MALAM -> malam
    }
}

/** Room under the words of a page without terraces, so the meadow stays in sight. */
internal val RUANG_PEMANDANGAN = 190.dp

/** A landscape as wide as the page, standing [dasar] above the lower edge, with plain sky above it. */
@Composable
internal fun LatarLanskap(
    pemandangan: Pemandangan,
    modifier: Modifier = Modifier,
    dasar: Dp = 0.dp,
    isi: @Composable BoxScope.() -> Unit,
) {
    val waktu = waktuLangit()
    Box(modifier.background(waktu.langit)) {
        Image(
            painterResource(pemandangan.gambar(waktu)),
            contentDescription = null,
            modifier = Modifier.matchParentSize().padding(bottom = dasar),
            alignment = Alignment.BottomCenter,
            contentScale = ContentScale.FillWidth,
        )
        isi()
    }
}
