package com.example.smartcalendar.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.smartcalendar.ui.beban.BebanRoute
import com.example.smartcalendar.ui.kalender.KalenderRoute
import com.example.smartcalendar.ui.komponen.Ikon
import com.example.smartcalendar.ui.komponen.angkaJam
import com.example.smartcalendar.ui.masuk.MasukRoute
import com.example.smartcalendar.ui.onboarding.OnboardingScreen
import com.example.smartcalendar.ui.profil.ProfilRoute
import com.example.smartcalendar.ui.tambah.TambahRoute
import com.example.smartcalendar.ui.theme.Warna
import com.example.smartcalendar.ui.tugas.BacaDokumenRoute
import com.example.smartcalendar.ui.tugas.PecahRoute
import com.example.smartcalendar.ui.tugas.TugasRoute
import kotlin.reflect.KClass
import kotlinx.serialization.Serializable
import org.koin.compose.viewmodel.koinViewModel

@Serializable object RuteKalender

@Serializable object RuteBeban

@Serializable object RuteTugas

@Serializable object RuteProfil

@Serializable object RuteTambah

@Serializable data class RutePecah(val tugasId: String)

@Serializable object RuteBacaDokumen

private data class Tujuan(val rute: Any, val kelas: KClass<*>, val label: String, val ikon: ImageVector)

private val TUJUAN = listOf(
    Tujuan(RuteKalender, RuteKalender::class, "Kalender", Ikon.Kalender),
    Tujuan(RuteBeban, RuteBeban::class, "Beban", Ikon.Beban),
    Tujuan(RuteTugas, RuteTugas::class, "Tugas", Ikon.Tugas),
    Tujuan(RuteProfil, RuteProfil::class, "Profil", Ikon.Profil),
)

@Composable
fun KerangkaAplikasi(vm: KerangkaViewModel = koinViewModel()) {
    val state by vm.state.collectAsStateWithLifecycle()
    // Onboarding, then login; the tabs are not built until both are done.
    val sesi = state.sesi ?: return
    if (!sesi.onboardingSelesai) {
        OnboardingScreen(onSelesai = { vm.onEvent(KerangkaEvent.SelesaikanOnboarding) })
        return
    }
    if (!sesi.sudahMasuk) {
        MasukRoute()
        return
    }
    val nav = rememberNavController()
    val snackbar = remember { SnackbarHostState() }
    LaunchedEffect(state.pesan) {
        state.pesan?.let {
            snackbar.showSnackbar(it)
            vm.onEvent(KerangkaEvent.PesanDitampilkan)
        }
    }
    // Only pop a flow screen: a double tap must not pop the tab underneath and leave a blank screen.
    val selesai: (String?) -> Unit = { pesan ->
        if (TUJUAN.none { nav.currentDestination?.hasRoute(it.kelas) == true }) nav.popBackStack()
        if (pesan != null) vm.onEvent(KerangkaEvent.TampilkanPesan(pesan))
    }

    val entri by nav.currentBackStackEntryAsState()
    val tujuanAktif = TUJUAN.firstOrNull { tujuan -> entri?.destination?.hasRoute(tujuan.kelas) == true }

    Scaffold(
        containerColor = Warna.background,
        snackbarHost = { SnackbarHost(snackbar) },
        topBar = { if (tujuanAktif != null) BilahAtas(state.kapasitasJam) },
        bottomBar = {
            if (tujuanAktif != null) {
                BilahBawah(
                    nav = nav,
                    aktif = tujuanAktif,
                    onTambah = { nav.navigate(RuteTambah) { launchSingleTop = true } },
                )
            }
        },
    ) { padding ->
        NavHost(
            navController = nav,
            startDestination = RuteKalender,
            // Full-screen flows draw their own bars; only tabs take the scaffold's padding.
            modifier = if (tujuanAktif != null) Modifier.padding(padding) else Modifier,
        ) {
            composable<RuteKalender> {
                val pemilihDokumen = rememberLauncherForActivityResult(
                    contract = ActivityResultContracts.OpenDocument(),
                ) {
                    // Demo: the chosen file is ignored.
                }
                KalenderRoute(
                    onAnalisis = {
                        nav.bukaTab(RuteBeban)
                    },
                    onTambahKegiatan = {
                        nav.navigate(RuteTambah)
                    },
                    onImportDokumen = { tipeBerkas ->
                        pemilihDokumen.launch(tipeBerkas)
                    },
                )
            }
            composable<RuteBeban> { BebanRoute() }
            composable<RuteTugas> {
                TugasRoute(
                    onPecah = { nav.navigate(RutePecah(it)) },
                    onBacaPoster = { nav.navigate(RuteBacaDokumen) },
                )
            }
            composable<RuteProfil> { ProfilRoute() }
            composable<RuteTambah> { TambahRoute(onSelesai = selesai) }
            composable<RutePecah> { entriRute ->
                PecahRoute(tugasId = entriRute.toRoute<RutePecah>().tugasId, onSelesai = selesai)
            }
            composable<RuteBacaDokumen> { BacaDokumenRoute(onSelesai = selesai) }
        }
    }
}

private fun NavHostController.bukaTab(rute: Any) = navigate(rute) {
    popUpTo(graph.findStartDestination().id) { saveState = true }
    launchSingleTop = true
    restoreState = true
}

@Composable
private fun BilahAtas(kapasitasJam: Double) {
    Row(
        Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier
                .size(42.dp)
                .clip(CircleShape)
                .background(Warna.primaryContainer),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Ikon.Kalender,
                contentDescription = null,
                tint = Warna.onPrimaryContainer,
                modifier = Modifier.size(24.dp),
            )
        }

        Spacer(Modifier.width(10.dp))

        Text(
            "Penjadwal Cerdas",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Medium,
            color = Warna.ink,
            modifier = Modifier.weight(1f),
        )

        Text(
            "${angkaJam(kapasitasJam)} jam/hari · WIB",
            modifier = Modifier
                .clip(CircleShape)
                .background(Warna.surface)
                .border(1.dp, Warna.outline, CircleShape)
                .padding(horizontal = 12.dp, vertical = 8.dp),
            style = MaterialTheme.typography.labelLarge,
            color = Warna.onSurfaceMuted,
        )
    }
}

@Composable
private fun BilahBawah(nav: NavHostController, aktif: Tujuan, onTambah: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            // Tabs clip 8 dp above this bar and pad their content 24 dp more: the last item ends 32 dp clear.
            .padding(start = 24.dp, end = 24.dp, top = 8.dp, bottom = 10.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            modifier = Modifier
                .weight(1f, fill = false)
                .clip(CircleShape)
                .background(Warna.primary)
                .padding(6.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TUJUAN.forEach { tujuan ->
                val dipilih = tujuan == aktif

                ItemTab(
                    tujuan,
                    dipilih,
                    onClick = { nav.bukaTab(tujuan.rute) },
                    // Measured last: with a large font its label shortens instead of pushing a tab out.
                    modifier = if (dipilih) Modifier.weight(1f, fill = false) else Modifier,
                )
            }
        }

        Spacer(Modifier.width(12.dp))

        TombolTambahBulat(onTambah)
    }
}

@Composable
private fun ItemTab(tujuan: Tujuan, dipilih: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .clip(CircleShape)
            .background(
                if (dipilih) {
                    Warna.primaryContainer
                } else {
                    Color.Transparent
                },
            )
            .clickable(onClick = onClick)
            .padding(
                horizontal = if (dipilih) 16.dp else 13.dp,
                vertical = 12.dp,
            ),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = tujuan.ikon,
            contentDescription = tujuan.label,
            modifier = Modifier.size(22.dp),
            tint = if (dipilih) {
                Warna.onPrimaryContainer
            } else {
                Warna.onPrimaryMuted
            },
        )

        if (dipilih) {
            Text(
                text = tujuan.label,
                style = MaterialTheme.typography.labelLarge,
                color = Warna.onPrimaryContainer,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun TombolTambahBulat(onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(62.dp)
            .clip(CircleShape)
            .background(Warna.primaryContainer)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = Ikon.Tambah,
            contentDescription = "Tambah atau cek kegiatan",
            tint = Warna.onPrimaryContainer,
            modifier = Modifier.size(28.dp),
        )
    }
}
