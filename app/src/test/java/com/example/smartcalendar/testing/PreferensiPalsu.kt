package com.example.smartcalendar.testing

import com.example.smartcalendar.data.PreferensiRepository
import com.example.smartcalendar.data.Sesi
import com.example.smartcalendar.data.Tema
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update

/** In-memory session for tests. */
class PreferensiPalsu : PreferensiRepository {
    override val sesi = MutableStateFlow(Sesi(onboardingSelesai = false, sudahMasuk = false))

    override suspend fun selesaikanOnboarding() = sesi.update { it.copy(onboardingSelesai = true) }

    override suspend fun masuk() = sesi.update { it.copy(sudahMasuk = true) }

    private var diingatkan = emptySet<String>()

    override suspend fun aturPengingat(aktif: Boolean) = sesi.update { it.copy(pengingatAktif = aktif) }

    override suspend fun aturPet(tampil: Boolean) = sesi.update { it.copy(petTampil = tampil) }

    override suspend fun aturTema(tema: Tema) = sesi.update { it.copy(tema = tema) }

    override suspend fun simpanIdentitas(nama: String, prodi: String) =
        sesi.update { it.copy(nama = nama, prodi = prodi) }

    override suspend fun sudahDiingatkan() = diingatkan

    override suspend fun tandaiDiingatkan(tugasId: Set<String>) {
        diingatkan = diingatkan + tugasId
    }

    override suspend fun keluar() = sesi.update { Sesi(onboardingSelesai = false, sudahMasuk = false) }
}
