package com.example.smartcalendar.ui.profil

import androidx.lifecycle.viewModelScope
import com.example.smartcalendar.data.AkunRepository
import com.example.smartcalendar.data.Jam
import com.example.smartcalendar.data.KalenderRepository
import com.example.smartcalendar.data.Keadaan
import com.example.smartcalendar.data.PreferensiRepository
import com.example.smartcalendar.data.Sesi
import com.example.smartcalendar.engine.ProfilKapasitas
import com.example.smartcalendar.engine.analisisMinggu
import com.example.smartcalendar.engine.keadaanPet
import com.example.smartcalendar.mvvm.BaseViewModel
import java.time.Duration
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch

internal class ProfilViewModel(
    private val repo: KalenderRepository,
    private val preferensi: PreferensiRepository,
    private val akun: AkunRepository,
    private val jam: Jam,
) :
    BaseViewModel<ProfilUiState, ProfilEvent, ProfilEfek>(
        hitung(repo.keadaan.value, jam, Sesi(onboardingSelesai = true, sudahMasuk = true)),
    ) {
    private var profilLama: ProfilKapasitas? = null

    init {
        repo.keadaan.onEach { keadaan ->
            val baru = hitung(keadaan, jam, state.value.sesi)
            ubah { it.copy(persona = baru.persona, profil = baru.profil, harian = baru.harian, pet = baru.pet) }
        }.launchIn(viewModelScope)
        preferensi.sesi.onEach { sesi -> ubah { it.copy(sesi = sesi) } }.launchIn(viewModelScope)
    }

    override fun tangani(event: ProfilEvent) = when (event) {
        is ProfilEvent.BukaPanel -> bukaPanel(event.panel)

        ProfilEvent.TutupPanel -> ubah { it.copy(panel = null) }

        is ProfilEvent.UbahNama -> ubah { it.copy(isianNama = event.nama) }

        is ProfilEvent.UbahProdi -> ubah { it.copy(isianProdi = event.prodi) }

        ProfilEvent.SimpanIdentitas -> simpanIdentitas()

        is ProfilEvent.Geser -> geserKapasitas(event.pengaturan, event.arah)

        is ProfilEvent.AturPengingat -> jalankan { preferensi.aturPengingat(event.aktif) }

        is ProfilEvent.AturTema -> jalankan { preferensi.aturTema(event.tema) }

        is ProfilEvent.AturPet -> jalankan { preferensi.aturPet(event.tampil) }

        is ProfilEvent.PilihPersona -> repo.pilihPersona(event.persona)

        ProfilEvent.Ulang -> {
            repo.ulangDemo()
            tutupDengan("Data contoh kembali seperti semula.")
        }

        is ProfilEvent.UbahIsianHapus -> ubah { it.copy(isianHapus = event.teks) }

        ProfilEvent.HapusData -> if (state.value.bolehHapus) {
            repo.hapusData()
            tutupDengan("Data jadwal sudah dihapus.")
        } else {
            Unit
        }

        ProfilEvent.HapusAkun -> hapusAkun()

        ProfilEvent.Keluar -> {
            akun.keluar()
            bersihkan()
        }

        ProfilEvent.Urungkan -> {
            profilLama?.let(repo::ubahProfil)
            profilLama = null
        }
    }

    private fun bukaPanel(panel: Panel) = ubah {
        it.copy(
            panel = panel,
            isianNama = it.nama,
            isianProdi = it.sesi.prodi,
            isianHapus = "",
            galat = null,
        )
    }

    private fun tutupDengan(pesan: String) {
        ubah { it.copy(panel = null) }
        kirim(ProfilEfek.Pesan(pesan))
    }

    private fun jalankan(aksi: suspend () -> Unit) {
        viewModelScope.launch { aksi() }
    }

    private fun simpanIdentitas() {
        val ui = state.value
        if (ui.isianNama.isBlank()) return
        jalankan { preferensi.simpanIdentitas(ui.isianNama.trim(), ui.isianProdi.trim()) }
        tutupDengan("Profil disimpan.")
    }

    private fun geserKapasitas(pengaturan: Pengaturan, arah: Int) {
        val lama = repo.keadaan.value.profil
        val baru = geser(lama, pengaturan, arah)
        if (baru == lama) return
        profilLama = lama
        repo.ubahProfil(baru)
        kirim(ProfilEfek.Pesan("Kapasitas disimpan.", bisaUrung = true))
    }

    private fun hapusAkun() {
        if (!state.value.bolehHapus) return
        ubah { it.copy(menghapus = true, galat = null) }
        jalankan {
            val galat = akun.hapusAkun()
            ubah { it.copy(menghapus = false, galat = galat) }
            // A failed deletion keeps everything, so the user can try again.
            if (galat == null) bersihkan()
        }
    }

    /** The next person on this phone must not see this calendar. */
    private fun bersihkan() {
        repo.ulangDemo()
        jalankan { preferensi.keluar() }
    }

    private fun geser(profil: ProfilKapasitas, pengaturan: Pengaturan, arah: Int): ProfilKapasitas = when (pengaturan) {
        Pengaturan.KAPASITAS -> profil.copy(kapasitasJam = (profil.kapasitasJam + arah * 0.5).coerceIn(2.0, 16.0))

        Pengaturan.TIDUR -> profil.copy(
            tidurMin = profil.tidurMin.geser(arah, 30).coerceIn(Duration.ofHours(4), Duration.ofHours(10)),
        )

        Pengaturan.JEDA -> profil.copy(
            jedaMin = profil.jedaMin.geser(arah, 5).coerceIn(Duration.ZERO, Duration.ofMinutes(120)),
        )

        Pengaturan.TRANSIT -> profil.copy(
            transit = profil.transit.geser(arah, 5).coerceIn(Duration.ZERO, Duration.ofMinutes(120)),
        )
    }

    private fun Duration.geser(arah: Int, menit: Long): Duration = plusMinutes(arah * menit)

    private companion object {
        fun hitung(keadaan: Keadaan, jam: Jam, sesi: Sesi): ProfilUiState {
            val hariIni = jam.hariIni()
            return ProfilUiState(
                persona = keadaan.persona,
                profil = keadaan.profil,
                sesi = sesi,
                hariIni = hariIni,
                harian = analisisMinggu(keadaan.kalender, hariIni, keadaan.profil).harian,
                pet = keadaanPet(keadaan.kalender, hariIni, keadaan.profil),
            )
        }
    }
}
