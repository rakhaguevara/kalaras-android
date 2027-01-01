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
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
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
import com.example.smartcalendar.ui.theme.Bentuk
import com.example.smartcalendar.ui.theme.Warna
import com.example.smartcalendar.ui.theme.WarnaDiAtasTirai
import com.example.smartcalendar.ui.theme.WarnaTirai
import kotlinx.coroutines.delay

/** Below this width the unselected tabs give up 4 dp each, so the label of the selected one still fits. */
private const val LAYAR_SEMPIT = 400

@Composable
private fun layarSempit(): Boolean = LocalConfiguration.current.screenWidthDp < LAYAR_SEMPIT

/** Everything but the label takes 318 dp (338 dp with full-width tabs); the label needs 62 dp at normal text size. */
@Composable
private fun labelMuat(): Boolean {
    val bilah = if (layarSempit()) 318 else 338
    return LocalConfiguration.current.screenWidthDp >= bilah + 62 * LocalDensity.current.fontScale
}

/** One button that blooms out of the plus. */
internal data class AksiTambah(val label: String, val ikon: ImageVector, val onClick: () -> Unit)

/** Where each action lands, seen from the plus button: two by two, so four labels never touch. */
private val LETAK_AKSI = listOf(
    DpOffset((-104).dp, (-88).dp),
    DpOffset(0.dp, (-88).dp),
    DpOffset((-104).dp, (-180).dp),
    DpOffset(0.dp, (-180).dp),
)
private const val JEDA_AKSI_MS = 45L
private const val TUTUP_MS = 240

// PRD 7.11: a 0.5 s spring with 0.35 bounce.
private val PEGAS = spring<Float>(dampingRatio = 0.65f, stiffness = 158f)

/** Room every tab leaves at its end, so the last item can scroll clear of the floating bar. */
@Composable
fun RuangBilah() = Spacer(Modifier.navigationBarsPadding().height(108.dp))

/** Floating menu capsule and the plus button; while open, the page behind dims and back closes it. */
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
        Surface(
            modifier = Modifier.weight(1f, fill = false),
            shape = Bentuk.pil,
            color = Warna.surface,
            // A shadow alone does not show over cards in the dark theme.
            border = BorderStroke(1.dp, Warna.outline),
            shadowElevation = 8.dp,
        ) {
            Row(Modifier.padding(5.dp)) {
                tujuan.forEach { item ->
                    ItemMenu(
                        item,
                        dipilih = item == aktif,
                        onClick = {
                            terbuka = false
                            onPilih(item)
                        },
                        // Five 48 dp tabs do not fit in 320 dp: without a label they share the room equally.
                        modifier = if (labelMuat()) Modifier else Modifier.weight(1f, fill = false),
                    )
                }
            }
        }
        // Fixed size: the labels of the open actions must not squeeze the tabs.
        Box(Modifier.size(58.dp)) {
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
    val latar by animateColorAsState(if (dipilih) Warna.primaryContainer else Color.Transparent, label = "latar menu")
    val warna = if (dipilih) Warna.onPrimaryContainer else Warna.onSurfaceMuted
    Row(
        modifier
            .height(48.dp)
            .widthIn(min = if (layarSempit() && labelMuat()) 44.dp else 48.dp)
            .clip(CircleShape)
            .background(latar)
            .clickable(sentuhan, indication = null, role = Role.Tab, onClick = onClick)
            .semantics {
                selected = dipilih
                contentDescription = tujuan.label
            }
            .padding(horizontal = if (dipilih && labelMuat()) 13.dp else 11.dp),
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
            enter = expandHorizontally(tween(300)) + fadeIn(tween(300)),
            exit = shrinkHorizontally(tween(300)) + fadeOut(tween(150)),
        ) {
            Text(
                tujuan.label,
                style = MaterialTheme.typography.labelLarge,
                color = warna,
                maxLines = 1,
                modifier = Modifier.padding(start = 8.dp),
            )
        }
    }
}

@Composable
private fun TombolTambah(terbuka: Boolean, onClick: () -> Unit) {
    val putaran by animateFloatAsState(if (terbuka) 135f else 0f, PEGAS, label = "putaran tambah")
    Surface(onClick, shape = CircleShape, color = Warna.primary, shadowElevation = 8.dp) {
        Box(Modifier.size(58.dp), contentAlignment = Alignment.Center) {
            Icon(
                Ikon.Tambah,
                contentDescription = if (terbuka) "Tutup" else "Tambah",
                tint = Warna.onPrimary,
                modifier = Modifier.size(26.dp).rotate(putaran),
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
internal val JARAK_PESAN: Dp = 96.dp
