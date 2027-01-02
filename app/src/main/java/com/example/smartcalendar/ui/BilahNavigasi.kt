package com.example.smartcalendar.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.MotionDurationScale
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import com.example.smartcalendar.ui.komponen.Ikon
import com.example.smartcalendar.ui.komponen.alas
import com.example.smartcalendar.ui.komponen.timbulBulat
import com.example.smartcalendar.ui.theme.Bentuk
import com.example.smartcalendar.ui.theme.Warna
import com.example.smartcalendar.ui.theme.WarnaDiAtasTirai
import com.example.smartcalendar.ui.theme.WarnaTirai
import kotlinx.coroutines.delay

/** Height of the capsule and of the two circles beside it. */
private val TINGGI_BILAH = 60.dp

/** Wider than this the tabs only drift apart. */
private val LEBAR_KAPSUL_MAKS = 360.dp

/** Besides the label the bar takes 352 dp, with 46 dp for each unselected tab; the label needs 58 dp. */
@Composable
private fun labelMuat(): Boolean =
    LocalConfiguration.current.screenWidthDp >= 352 + 58 * LocalDensity.current.fontScale

/** One button that blooms out of the plus. */
internal data class AksiTambah(val label: String, val ikon: ImageVector, val onClick: () -> Unit)

/** Where each action lands, seen from the plus button: a quarter circle of 190 dp, from its left to straight up. */
private val LETAK_AKSI = listOf(
    DpOffset((-190).dp, 0.dp),
    DpOffset((-164.5).dp, (-95).dp),
    DpOffset((-95).dp, (-164.5).dp),
    DpOffset(0.dp, (-190).dp),
)
/** One duration for the width, the label, and the pill of a tab, so the label always has its room. */
private const val GESER_TAB_MS = 250

/** Share of the capsule a tab with its label takes, against 1 for each of the others. */
private const val BOBOT_BERLABEL = 2.25f
private const val JEDA_AKSI_MS = 45L
private const val TUTUP_MS = 240

// PRD 7.11: a 0.5 s spring with 0.35 bounce.
private val PEGAS = spring<Float>(dampingRatio = 0.65f, stiffness = 158f)

/** Room every tab leaves at its end, so the last item can scroll clear of the floating bar. */
@Composable
fun RuangBilah() = Spacer(Modifier.navigationBarsPadding().height(110.dp))

/**
 * Floating menu capsule, the last destination (Profil) in its own circle, and the plus button. While the add menu
 * is open the page behind dims and back closes it.
 */
@Composable
internal fun BoxScope.BilahNavigasi(
    tujuan: List<Tujuan>,
    aktif: Tujuan,
    onPilih: (Tujuan) -> Unit,
    aksi: List<AksiTambah>,
) {
    var terbuka by rememberSaveable { mutableStateOf(false) }
    BackHandler(enabled = terbuka) { terbuka = false }
    AnimatedVisibility(terbuka, enter = fadeIn(tween(220)), exit = fadeOut(tween(220))) {
        Box(
            Modifier
                .fillMaxSize()
                .background(WarnaTirai)
                .clickable(MutableInteractionSource(), indication = null, onClickLabel = "Tutup menu tambah") {
                    terbuka = false
                },
        )
    }
    Row(
        Modifier
            .align(Alignment.BottomCenter)
            .navigationBarsPadding()
            .fillMaxWidth()
            .padding(horizontal = 8.dp)
            .padding(bottom = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        fun pilih(item: Tujuan) {
            // A tap on a hidden destination only closes the menu.
            if (!terbuka) onPilih(item)
            terbuka = false
        }
        // The low end of the quarter circle lands on the tabs, so they step out of sight while it is open.
        val tampak by animateFloatAsState(if (terbuka) 0f else 1f, tween(TUTUP_MS), label = "bilah")
        val sembunyi = Modifier
            .graphicsLayer { alpha = tampak }
            .then(if (terbuka) Modifier.clearAndSetSemantics { } else Modifier)
        Surface(
            modifier = Modifier
                .weight(1f, fill = false)
                .widthIn(max = LEBAR_KAPSUL_MAKS)
                .then(sembunyi)
                .alas(Warna.outline, TINGGI_BILAH / 2, 4.dp),
            shape = Bentuk.pil,
            color = Warna.surface,
            border = BorderStroke(2.dp, Warna.outline),
        ) {
            Row(Modifier.fillMaxWidth().padding(6.dp)) {
                tujuan.dropLast(1).forEach { item ->
                    val dipilih = item == aktif
                    // Unselected tabs share the room equally, so each is as easy to hit as it can be.
                    val bobot by animateFloatAsState(
                        if (dipilih && labelMuat()) BOBOT_BERLABEL else 1f,
                        tween(GESER_TAB_MS),
                        label = "lebar tab",
                    )
                    ItemMenu(item, dipilih, onClick = { pilih(item) }, modifier = Modifier.weight(bobot))
                }
            }
        }
        val samping = tujuan.last()
        TombolSamping(samping, dipilih = samping == aktif, onClick = { pilih(samping) }, modifier = sembunyi)
        // Fixed size: the labels of the open actions must not squeeze the tabs.
        Box(Modifier.size(TINGGI_BILAH)) {
            aksi.forEachIndexed { urutan, item ->
                TombolAksi(item, urutan, terbuka, Modifier.align(Alignment.Center)) {
                    terbuka = false
                    item.onClick()
                }
            }
            TombolTambah(terbuka) { terbuka = !terbuka }
        }
    }
}

@Composable
private fun ItemMenu(tujuan: Tujuan, dipilih: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val sentuhan = remember { MutableInteractionSource() }
    val ditekan by sentuhan.collectIsPressedAsState()
    val skala by animateFloatAsState(if (ditekan) 0.7f else 1f, spring(dampingRatio = 0.45f), label = "ikon menu")
    // Fades from the same color: from Color.Transparent, which is clear black, the pill would flash grey.
    val pil = Warna.primaryContainer
    val tuju = if (dipilih) pil else pil.copy(alpha = 0f)
    val latar = animateColorAsState(tuju, tween(GESER_TAB_MS), label = "latar menu")
    val warna = if (dipilih) Warna.onPrimaryContainer else Warna.onSurfaceMuted
    Row(
        modifier
            .height(48.dp)
            .clip(CircleShape)
            .drawBehind { drawRect(latar.value) }
            .clickable(sentuhan, indication = null, role = Role.Tab, onClick = onClick)
            .semantics {
                selected = dipilih
                contentDescription = tujuan.label
            },
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            tujuan.ikon,
            contentDescription = null,
            tint = warna,
            modifier = Modifier.size(22.dp).graphicsLayer {
                scaleX = skala
                scaleY = skala
            },
        )
        // On a narrow screen with large text the icon stands alone instead of a label cut to "...".
        AnimatedVisibility(
            dipilih && labelMuat(),
            enter = expandHorizontally(tween(GESER_TAB_MS), expandFrom = Alignment.Start) + fadeIn(tween(GESER_TAB_MS)),
            exit = shrinkHorizontally(tween(GESER_TAB_MS), shrinkTowards = Alignment.Start) +
                fadeOut(tween(GESER_TAB_MS / 2)),
        ) {
            Text(
                tujuan.label,
                style = MaterialTheme.typography.labelLarge,
                color = warna,
                maxLines = 1,
                modifier = Modifier.padding(start = 6.dp),
            )
        }
    }
}

/** A destination on its own, round and as tall as the capsule. */
@Composable
private fun TombolSamping(tujuan: Tujuan, dipilih: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val latar by animateColorAsState(if (dipilih) Warna.primaryContainer else Warna.surface, label = "latar samping")
    Box(
        modifier
            .size(TINGGI_BILAH)
            .alas(Warna.outline, TINGGI_BILAH / 2, 4.dp)
            .clip(CircleShape)
            .background(latar)
            .border(2.dp, Warna.outline, CircleShape)
            .clickable(role = Role.Tab, onClick = onClick)
            .semantics {
                selected = dipilih
                contentDescription = tujuan.label
            },
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            tujuan.ikon,
            contentDescription = null,
            tint = if (dipilih) Warna.onPrimaryContainer else Warna.onSurfaceMuted,
            modifier = Modifier.size(24.dp),
        )
    }
}

@Composable
private fun TombolTambah(terbuka: Boolean, onClick: () -> Unit) {
    val putaran by animateFloatAsState(if (terbuka) 135f else 0f, PEGAS, label = "putaran tambah")
    val alas = Modifier.timbulBulat(Warna.jeruk, TINGGI_BILAH / 2, 4.dp)
    Surface(onClick, alas, shape = CircleShape, color = Warna.jeruk) {
        Box(Modifier.size(TINGGI_BILAH), contentAlignment = Alignment.Center) {
            Icon(
                Ikon.Tambah,
                contentDescription = if (terbuka) "Tutup" else "Tambah",
                tint = Warna.onJeruk,
                modifier = Modifier.size(28.dp).rotate(putaran),
            )
        }
    }
}

@Composable
private fun TombolAksi(
    aksi: AksiTambah,
    urutan: Int,
    terbuka: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val mekar = remember { Animatable(0f) }
    LaunchedEffect(terbuka) {
        if (terbuka) {
            // delay() ignores the system animation scale by itself.
            delay((JEDA_AKSI_MS * urutan * (coroutineContext[MotionDurationScale]?.scaleFactor ?: 1f)).toLong())
            mekar.animateTo(1f, PEGAS)
        } else {
            mekar.animateTo(0f, tween(TUTUP_MS))
        }
    }
    if (!terbuka && mekar.value == 0f) return
    val letak = LETAK_AKSI[urutan]
    Box(modifier.mekar(letak) { mekar.value }) {
        Surface(
            onClick,
            enabled = terbuka,
            shape = CircleShape,
            color = Warna.primaryContainer,
            modifier = Modifier.semantics { contentDescription = aksi.label },
        ) {
            Box(Modifier.size(54.dp), contentAlignment = Alignment.Center) {
                Icon(
                    aksi.ikon,
                    contentDescription = null,
                    tint = Warna.onPrimaryContainer,
                    modifier = Modifier.size(22.dp),
                )
            }
        }
        // The button already says it; drawn outside the button's own bounds, so a long label does not move the button.
        Text(
            aksi.label,
            style = MaterialTheme.typography.labelLarge,
            color = WarnaDiAtasTirai,
            maxLines = 1,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .offset(y = 22.dp)
                .wrapContentSize(unbounded = true)
                .clearAndSetSemantics { },
        )
    }
}

/** From under the plus (0) to [letak] (1). A layer moves the touch area together with the drawing. */
private fun Modifier.mekar(letak: DpOffset, maju: () -> Float): Modifier = graphicsLayer {
    val nilai = maju()
    alpha = nilai.coerceIn(0f, 1f)
    scaleX = 0.4f + 0.6f * nilai
    scaleY = scaleX
    translationX = letak.x.toPx() * nilai
    translationY = letak.y.toPx() * nilai
}

/** Lifts a message above the floating bar. */
internal val JARAK_PESAN: Dp = 100.dp
