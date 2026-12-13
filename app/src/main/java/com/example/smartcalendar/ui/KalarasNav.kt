package com.example.smartcalendar.ui

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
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
import androidx.compose.ui.graphics.vector.ImageVector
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
    val selesai: (String?) -> Unit = { p -> nav.popBackStack(); if (p != null) pesan = p }

    val entri by nav.currentBackStackEntryAsState()
    val tujuanAktif = TUJUAN.firstOrNull { t -> entri?.destination?.hasRoute(t.kelas) == true }

    Scaffold(
        containerColor = Warna.background,
        snackbarHost = { SnackbarHost(snackbar) },
        topBar = { if (tujuanAktif != null) BilahAtas() },
        bottomBar = { if (tujuanAktif != null) BilahBawah(nav, tujuanAktif) },
        floatingActionButton = {
            if (tujuanAktif?.rute == RuteKalender || tujuanAktif?.rute == RuteBeban) {
                FloatingActionButton(
                    onClick = { nav.navigate(RuteTambah()) },
                    shape = CircleShape,
                    containerColor = Warna.ink,
                    contentColor = Warna.onInk,
                    elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 4.dp),
                ) { Icon(Ikon.Tambah, contentDescription = "Tambah atau cek kegiatan") }
            }
        },
    ) { padding ->
        NavHost(
            navController = nav,
            startDestination = RuteKalender,
            // Full-screen flows draw their own bars; only tabs take the scaffold's padding.
            modifier = if (tujuanAktif != null) Modifier.padding(padding) else Modifier,
        ) {
            composable<RuteKalender> { KalenderScreen(onCekDraf = { nav.navigate(RuteTambah(drafId = it)) }) }
            composable<RuteBeban> { BebanScreen() }
            composable<RuteTugas> {
                TugasScreen(
                    onPecah = { nav.navigate(RutePecah(it)) },
                    onBacaPoster = { nav.navigate(RuteBacaDokumen) },
                )
            }
            composable<RuteProfil> { ProfilScreen() }
            composable<RuteTambah> { e -> TambahScreen(drafId = e.toRoute<RuteTambah>().drafId, onSelesai = selesai) }
            composable<RutePecah> { e -> PecahScreen(tugasId = e.toRoute<RutePecah>().tugasId, onSelesai = selesai) }
            composable<RuteBacaDokumen> { BacaDokumenScreen(onSelesai = selesai) }
        }
    }
}

@Composable
private fun BilahAtas() {
    Row(
        Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text("Kalaras", style = MaterialTheme.typography.titleLarge, color = Warna.primary)
        Spacer(Modifier.weight(1f))
        LabelDemo()
    }
}

@Composable
private fun BilahBawah(nav: NavHostController, aktif: Tujuan) {
    NavigationBar(containerColor = Warna.surface, tonalElevation = 0.dp) {
        TUJUAN.forEach { t ->
            NavigationBarItem(
                selected = t == aktif,
                onClick = {
                    nav.navigate(t.rute) {
                        popUpTo(nav.graph.findStartDestination().id) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                },
                icon = { Icon(t.ikon, contentDescription = null, modifier = Modifier.size(24.dp)) },
                label = { Text(t.label, style = MaterialTheme.typography.labelSmall) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = Warna.onPrimaryContainer,
                    selectedTextColor = Warna.onPrimaryContainer,
                    indicatorColor = Warna.primaryContainer,
                    unselectedIconColor = Warna.onSurfaceMuted,
                    unselectedTextColor = Warna.onSurfaceMuted,
                ),
            )
        }
    }
}
