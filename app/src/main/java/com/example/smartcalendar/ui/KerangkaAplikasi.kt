package com.example.smartcalendar.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsTopHeight
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.smartcalendar.ui.beban.BebanRoute
import com.example.smartcalendar.ui.beranda.ArahBeranda
import com.example.smartcalendar.ui.beranda.BerandaRoute
import com.example.smartcalendar.ui.grup.AcaraBarengRoute
import com.example.smartcalendar.ui.grup.GrupRoute
import com.example.smartcalendar.ui.grup.NotifikasiRoute
import com.example.smartcalendar.ui.kalender.KalenderRoute
import com.example.smartcalendar.ui.komponen.Ikon
import com.example.smartcalendar.ui.komponen.LocalLonceng
import com.example.smartcalendar.ui.komponen.Lonceng
import com.example.smartcalendar.ui.komponen.waktuLangit
import com.example.smartcalendar.ui.masuk.MasukRoute
import com.example.smartcalendar.ui.onboarding.OnboardingScreen
import com.example.smartcalendar.ui.profil.ProfilRoute
import com.example.smartcalendar.ui.tambah.TambahRoute
import com.example.smartcalendar.ui.theme.Warna
import com.example.smartcalendar.ui.tugas.BacaDokumenRoute
import com.example.smartcalendar.ui.tugas.PecahRoute
import com.example.smartcalendar.ui.tugas.PermintaanTugas
import com.example.smartcalendar.ui.tugas.TugasRoute
import java.time.LocalDate
import kotlin.reflect.KClass
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable
import org.koin.compose.viewmodel.koinViewModel

/** Shows a message above the floating bar; with an action it offers "Urungkan". */
internal typealias TampilkanPesan = (pesan: String, urungkan: (() -> Unit)?) -> Unit

@Serializable object RuteBeranda

@Serializable object RuteBeban

@Serializable object RuteTugas

@Serializable object RuteGrup

@Serializable object RuteProfil

/** [tanggal] is the ISO date the calendar opens on. */
@Serializable data class RuteKalender(val tanggal: String)

/** [tempel] opens the paste tab instead of the sentence tab. */
@Serializable data class RuteTambah(val tempel: Boolean = false)

@Serializable data class RutePecah(val tugasId: String)

@Serializable object RuteBacaDokumen

@Serializable object RuteAcaraBareng

@Serializable object RuteNotifikasi

/** What one tab asked another to show when it opens. */
private class TitipanTab {
    var tugas by mutableStateOf<PermintaanTugas?>(null)
    var grup by mutableStateOf<String?>(null)
}

internal data class Tujuan(val rute: Any, val kelas: KClass<*>, val label: String, val ikon: ImageVector)

private const val GANTI_TAB_MS = 240
private val GESER_TAB = 28.dp

private val TUJUAN = listOf(
    Tujuan(RuteBeranda, RuteBeranda::class, "Beranda", Ikon.Beranda),
    Tujuan(RuteBeban, RuteBeban::class, "Beban", Ikon.Beban),
    Tujuan(RuteTugas, RuteTugas::class, "Tugas", Ikon.Tugas),
    Tujuan(RuteGrup, RuteGrup::class, "Grup", Ikon.Grup),
    Tujuan(RuteProfil, RuteProfil::class, "Profil", Ikon.Profil),
)

@Composable
fun KerangkaAplikasi(vm: KerangkaViewModel = koinViewModel()) {
    val state by vm.state.collectAsStateWithLifecycle()
    // Onboarding, then login; the tabs are not built until both are done.
    val sesi = state.sesi ?: return
    when {
        !sesi.onboardingSelesai -> OnboardingScreen(onSelesai = { vm.onEvent(KerangkaEvent.SelesaikanOnboarding) })
        !sesi.sudahMasuk -> MasukRoute()
        else -> Halaman(state.jumlahNotifikasi)
    }
}

@Composable
private fun Halaman(jumlahNotifikasi: Int) {
    val nav = rememberNavController()
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val titipan = remember { TitipanTab() }

    val tampilkanPesan: TampilkanPesan = { pesan, urungkan ->
        scope.launch {
            // The newest message wins, so its undo is the one on screen.
            snackbar.currentSnackbarData?.dismiss()
            val hasil = snackbar.showSnackbar(
                pesan,
                actionLabel = urungkan?.let { "Urungkan" },
                // With an action the default is to stay until dismissed.
                duration = if (urungkan == null) SnackbarDuration.Short else SnackbarDuration.Long,
            )
            if (hasil == SnackbarResult.ActionPerformed) urungkan?.invoke()
        }
    }
    val bukaTugas: (PermintaanTugas?) -> Unit = {
        titipan.tugas = it
        nav.bukaTab(RuteTugas)
    }

    val entri by nav.currentBackStackEntryAsState()
    val tujuanAktif = TUJUAN.firstOrNull { tujuan -> entri?.destination?.hasRoute(tujuan.kelas) == true }

    Box(Modifier.fillMaxSize().background(Warna.background)) {
        CompositionLocalProvider(LocalLonceng provides Lonceng(jumlahNotifikasi) { nav.buka(RuteNotifikasi) }) {
            PetaLayar(nav, tampilkanPesan, titipan, bukaTugas)
        }
        if (tujuanAktif != null) {
            // The colour each tab starts with; scrolled content must not run under the clock.
            val langit = when (tujuanAktif.rute) {
                RuteGrup -> Warna.langit
                else -> waktuLangit().langit
            }
            Box(Modifier.fillMaxWidth().windowInsetsTopHeight(WindowInsets.statusBars).background(langit))
            BilahNavigasi(
                TUJUAN,
                tujuanAktif,
                onPilih = { nav.bukaTab(it.rute) },
                aksi = listOf(
                    AksiTambah("Undangan", Ikon.Undangan) { nav.buka(RuteTambah(tempel = true)) },
                    AksiTambah("Poster", Ikon.Poster) { nav.buka(RuteBacaDokumen) },
                    AksiTambah("Acara bareng", Ikon.Grup) { nav.buka(RuteAcaraBareng) },
                    AksiTambah("Tugas", Ikon.TugasBaru) { bukaTugas(PermintaanTugas.Baru) },
                ),
            )
        }
        SnackbarHost(
            snackbar,
            Modifier.align(Alignment.BottomCenter).navigationBarsPadding().padding(bottom = JARAK_PESAN),
        )
    }
}

@Composable
private fun PetaLayar(
    nav: NavHostController,
    tampilkanPesan: TampilkanPesan,
    titipan: TitipanTab,
    bukaTugas: (PermintaanTugas?) -> Unit,
) {
    // Only pop a flow screen: a double tap must not pop the tab underneath and leave a blank screen.
    val selesai: (String?) -> Unit = { pesan ->
        if (TUJUAN.none { nav.currentDestination?.hasRoute(it.kelas) == true }) nav.popBackStack()
        if (pesan != null) tampilkanPesan(pesan, null)
    }
    val geser = LocalDensity.current.run { GESER_TAB.roundToPx() }
    NavHost(
        nav,
        startDestination = RuteBeranda,
        enterTransition = {
            fadeIn(tween(GANTI_TAB_MS)) + slideInHorizontally(tween(GANTI_TAB_MS)) { geser * arahTab() }
        },
        exitTransition = { fadeOut(tween(GANTI_TAB_MS / 2)) },
        popEnterTransition = { fadeIn(tween(GANTI_TAB_MS)) },
        popExitTransition = { fadeOut(tween(GANTI_TAB_MS / 2)) },
    ) {
        composable<RuteBeranda> {
            BerandaRoute(
                ArahBeranda(
                    kalender = { nav.buka(RuteKalender(it.toString())) },
                    beban = { nav.bukaTab(RuteBeban) },
                    tugas = { id -> bukaTugas(id?.let { PermintaanTugas.Buka(it) }) },
                    grup = {
                        titipan.grup = it
                        nav.bukaTab(RuteGrup)
                    },
                    tambahKegiatan = { nav.buka(RuteTambah()) },
                ),
                tampilkanPesan,
            )
        }
        composable<RuteBeban> { BebanRoute(onKapasitas = { nav.bukaTab(RuteProfil) }, tampilkanPesan) }
        composable<RuteTugas> {
            TugasRoute(
                titipan.tugas,
                onPermintaanSelesai = { titipan.tugas = null },
                onPecah = { nav.buka(RutePecah(it)) },
                tampilkanPesan,
            )
        }
        composable<RuteGrup> {
            GrupRoute(titipan.grup, onPermintaanSelesai = { titipan.grup = null }, tampilkanPesan)
        }
        composable<RuteProfil> { ProfilRoute(tampilkanPesan) }
        composable<RuteKalender> { entri ->
            val pemilihBerkas = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { berkas ->
                // shortcut: no KRS reader yet, add it together with the server function.
                if (berkas != null) tampilkanPesan("Mode demo belum bisa membaca KRS.", null)
            }
            KalenderRoute(
                tanggal = LocalDate.parse(entri.toRoute<RuteKalender>().tanggal),
                onKembali = { selesai(null) },
                onAnalisis = { nav.bukaTab(RuteBeban) },
                onTambahKegiatan = { tempel -> nav.buka(RuteTambah(tempel)) },
                onImportDokumen = { pemilihBerkas.launch(it) },
            )
        }
        composable<RuteTambah> { TambahRoute(it.toRoute<RuteTambah>().tempel, onSelesai = selesai) }
        composable<RutePecah> { PecahRoute(it.toRoute<RutePecah>().tugasId, onSelesai = selesai) }
        composable<RuteAcaraBareng> { AcaraBarengRoute(onSelesai = { selesai(null) }, tampilkanPesan) }
        composable<RuteNotifikasi> { NotifikasiRoute(onKembali = { selesai(null) }, tampilkanPesan) }
        composable<RuteBacaDokumen> { BacaDokumenRoute(onSelesai = selesai) }
    }
}

/** 1 when the new tab is to the right of the old one, -1 to the left; any other screen comes from the right. */
private fun AnimatedContentTransitionScope<NavBackStackEntry>.arahTab(): Int {
    fun urutan(entri: NavBackStackEntry) = TUJUAN.indexOfFirst { entri.destination.hasRoute(it.kelas) }
    val (dari, ke) = urutan(initialState) to urutan(targetState)
    return if (ke in 0..<dari) -1 else 1
}

/** Opens a screen above the tab; a double tap opens it once. */
private fun NavHostController.buka(rute: Any) = navigate(rute) { launchSingleTop = true }

private fun NavHostController.bukaTab(rute: Any) = navigate(rute) {
    popUpTo(graph.findStartDestination().id) { saveState = true }
    launchSingleTop = true
    restoreState = true
}
