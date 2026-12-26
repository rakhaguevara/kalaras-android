package com.example.smartcalendar.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import com.example.smartcalendar.ui.komponen.angkaJam
import com.example.smartcalendar.data.RepositoriKalaras
import org.koin.compose.koinInject
import androidx.lifecycle.compose.collectAsStateWithLifecycle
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.smartcalendar.ui.beban.BebanScreen
import com.example.smartcalendar.ui.kalender.KalenderScreen
import com.example.smartcalendar.ui.komponen.Ikon
import com.example.smartcalendar.ui.komponen.LabelDemo
import com.example.smartcalendar.ui.profil.ProfilScreen
import com.example.smartcalendar.ui.tambah.TambahScreen
import com.example.smartcalendar.ui.tugas.BacaDokumenScreen
import com.example.smartcalendar.ui.tugas.PecahScreen
import com.example.smartcalendar.ui.tugas.TugasScreen
import com.example.smartcalendar.ui.theme.Warna
import kotlinx.serialization.Serializable
import kotlin.reflect.KClass

@Serializable object RuteKalender
@Serializable object RuteBeban
@Serializable object RuteTugas
@Serializable object RuteProfil
@Serializable data class RuteTambah(val drafId: String? = null)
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
fun KalarasApp() {
    val nav = rememberNavController()
    val snackbar = remember { SnackbarHostState() }
    var pesan by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(pesan) {
        pesan?.let { snackbar.showSnackbar(it); pesan = null }
    }
    // Only pop a flow screen: a double tap must not pop the tab underneath and leave a blank screen.
    val selesai: (String?) -> Unit = { p ->
        if (TUJUAN.none { nav.currentDestination?.hasRoute(it.kelas) == true }) nav.popBackStack()
        if (p != null) pesan = p
    }

    val entri by nav.currentBackStackEntryAsState()
    val tujuanAktif = TUJUAN.firstOrNull { t -> entri?.destination?.hasRoute(t.kelas) == true }

    Scaffold(
        containerColor = Warna.background,
        snackbarHost = { SnackbarHost(snackbar) },
        topBar = { if (tujuanAktif != null) BilahAtas() },
        bottomBar = {
            if (tujuanAktif != null) {
                BilahBawah(
                    nav = nav,
                    aktif = tujuanAktif,
                    onTambah = { nav.navigate(RuteTambah()) { launchSingleTop = true } },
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
                    contract = ActivityResultContracts.OpenDocument()
                ) { uri ->
                    if (uri != null) {
                        // File berhasil dipilih.
                    }
                }
                KalenderScreen(
                    onCekDraf = {
                        nav.navigate(RuteTambah(drafId = it))
                    },
                    onAnalisis = {
                        nav.bukaTab(RuteBeban)
                    },
                    onTambahKegiatan = {
                        nav.navigate(RuteTambah())
                    },
                    onImportDokumen = { tipeBerkas ->
                        pemilihDokumen.launch(tipeBerkas)
                    },
                )
            }
            composable<RuteBeban> { BebanScreen() }
            composable<RuteTugas> {
                TugasScreen(
                    onPecah = { nav.navigate(RutePecah(it)) },
                    onBacaPoster = { nav.navigate(RuteBacaDokumen) },
                )
            }
            composable<RuteProfil> { ProfilScreen() }
            composable<RuteTambah> { e ->
                TambahScreen(
                    drafId = e.toRoute<RuteTambah>().drafId,
                    onSelesai = selesai,
                )
            }
            composable<RutePecah> { e -> PecahScreen(tugasId = e.toRoute<RutePecah>().tugasId, onSelesai = selesai) }
            composable<RuteBacaDokumen> { BacaDokumenScreen(onSelesai = selesai) }
        }
    }
}

private fun NavHostController.bukaTab(rute: Any) = navigate(rute) {
    popUpTo(graph.findStartDestination().id) { saveState = true }
    launchSingleTop = true
    restoreState = true
}

@Composable
private fun BilahAtas(repo: RepositoriKalaras = koinInject()) {
    val keadaan by repo.keadaan.collectAsStateWithLifecycle()
    Row(
        Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .background(Warna.primaryContainer.copy(alpha = 0.45f))
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier
                .size(42.dp)
                .clip(androidx.compose.foundation.shape.RoundedCornerShape(12.dp))
                .background(Warna.primary),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Ikon.Kalender,
                contentDescription = null,
                tint = Warna.onPrimary,
                modifier = Modifier.size(25.dp),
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
            "${angkaJam(keadaan.profil.kapasitasJam)} jam/hari · WIB",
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
private fun BilahBawah(
    nav: NavHostController,
    aktif: Tujuan,
    onTambah: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 24.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            modifier = Modifier
                .weight(1f, fill = false)
                .clip(CircleShape)
                .background(Warna.surface.copy(alpha = 0.96f))
                .border(1.dp, Warna.outline, CircleShape)
                .padding(6.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TUJUAN.forEach { tujuan ->
                val dipilih = tujuan == aktif

                Row(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(
                            if (dipilih) Warna.primaryContainer
                            else Color.Transparent,
                        )
                        .clickable { nav.bukaTab(tujuan.rute) }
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
                            Warna.onSurfaceMuted
                        },
                    )

                    if (dipilih) {
                        Text(
                            text = tujuan.label,
                            style = MaterialTheme.typography.labelLarge,
                            color = Warna.onPrimaryContainer,
                        )
                    }
                }
            }
        }

        Spacer(Modifier.width(12.dp))

        Box(
            modifier = Modifier
                .size(62.dp)
                .clip(CircleShape)
                .background(Warna.primary)
                .clickable(onClick = onTambah),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Ikon.Tambah,
                contentDescription = "Tambah atau cek kegiatan",
                tint = Warna.onPrimary,
                modifier = Modifier.size(28.dp),
            )
        }
    }
}