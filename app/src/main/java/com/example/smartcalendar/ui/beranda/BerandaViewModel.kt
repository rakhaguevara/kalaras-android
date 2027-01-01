package com.example.smartcalendar.ui.beranda

import androidx.lifecycle.viewModelScope
import com.example.smartcalendar.data.Jam
import com.example.smartcalendar.data.KalenderRepository
import com.example.smartcalendar.data.Keadaan
import com.example.smartcalendar.data.PreferensiRepository
import com.example.smartcalendar.data.Sesi
import com.example.smartcalendar.engine.Acara
import com.example.smartcalendar.engine.StatusTugas
import com.example.smartcalendar.engine.TingkatCheckin
import com.example.smartcalendar.engine.analisisMinggu
import com.example.smartcalendar.engine.awalMinggu
import com.example.smartcalendar.engine.celahHari
import com.example.smartcalendar.engine.keadaanPet
import com.example.smartcalendar.engine.lebihBeratDariBiasanya
import com.example.smartcalendar.engine.perluSaranDukungan
import com.example.smartcalendar.engine.ringkasHari
import com.example.smartcalendar.engine.saranRingankan
import com.example.smartcalendar.engine.tingkatPeringatan
import com.example.smartcalendar.mvvm.BaseViewModel
import com.example.smartcalendar.ui.komponen.hariJamTeks
import com.example.smartcalendar.ui.komponen.tanggal
import java.time.LocalDate
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach

private const val CATATAN_MAKS = 4

/** Shorter gaps stay unnamed on the ruler. */
private const val CELAH_TAMPIL_JAM = 1.0

internal class BerandaViewModel(
    private val repo: KalenderRepository,
    preferensi: PreferensiRepository,
    private val jam: Jam,
) : BaseViewModel<BerandaUiState, BerandaEvent, BerandaEfek>(
    hitung(repo.keadaan.value, jam, dipilih = jam.hariIni(), bulan = false),
) {
    private var sesi: Sesi? = null
    private var sebelumDipindah: Acara? = null

    init {
        repo.keadaan.onEach { muat(it) }.launchIn(viewModelScope)
        preferensi.sesi.onEach(::muatSesi).launchIn(viewModelScope)
    }

    private fun muatSesi(baru: Sesi) {
        sesi = baru
        muat(repo.keadaan.value)
    }

    override fun tangani(event: BerandaEvent) = when (event) {
        // Picking a day in the month goes back to the landscape of its week.
        is BerandaEvent.PilihHari -> muat(repo.keadaan.value, dipilih = event.tanggal, bulan = false)

        BerandaEvent.GantiTampilan -> muat(repo.keadaan.value, bulan = !state.value.bulanTerbuka)
        BerandaEvent.BukaAlasanPet -> ubah { it.copy(alasanPetTerbuka = true) }
        BerandaEvent.TutupAlasanPet -> ubah { it.copy(alasanPetTerbuka = false) }
        is BerandaEvent.Checkin -> checkin(event.tingkat)
        BerandaEvent.TerimaSaran -> terimaSaran()
        BerandaEvent.LewatiSaran -> ubah { it.copy(saranDilewati = true) }
        BerandaEvent.Urungkan -> sebelumDipindah?.let { repo.simpanAcara(listOf(it)) } ?: Unit
    }

    private fun checkin(tingkat: TingkatCheckin) {
        ubah { it.copy(saranDilewati = false) }
        repo.checkin(jam.hariIni(), tingkat)
    }

    private fun terimaSaran() {
        val saran = state.value.balasan?.saran ?: return
        sebelumDipindah = saran.acara
        repo.simpanAcara(listOf(saran.sesudahDipindah))
        kirim(
            BerandaEfek.Dipindah("${saran.acara.judul} pindah ke ${saran.mulai.hariJamTeks(state.value.zona)}."),
        )
    }

    /** Recomputes the data and keeps what the user opened. */
    private fun muat(
        keadaan: Keadaan,
        dipilih: LocalDate = state.value.dipilih,
        bulan: Boolean = state.value.bulanTerbuka,
    ) {
        val baru = hitung(keadaan, jam, dipilih, bulan)
        ubah {
            baru.copy(
                petTampil = sesi?.petTampil ?: true,
                alasanPetTerbuka = it.alasanPetTerbuka,
                saranDilewati = it.saranDilewati,
            )
        }
    }

    private companion object {
        fun hitung(keadaan: Keadaan, jam: Jam, dipilih: LocalDate, bulan: Boolean): BerandaUiState {
            val (kalender, profil) = keadaan.kalender to keadaan.profil
            val hariIni = jam.hariIni()
            val sekarang = jam.sekarang()
            val awal = awalMinggu(if (bulan) dipilih.withDayOfMonth(1) else dipilih)
            val akhir = if (bulan) dipilih.withDayOfMonth(dipilih.lengthOfMonth()) else dipilih
            val pekan = generateSequence(awal) { it.plusWeeks(1) }
                .takeWhile { !it.isAfter(akhir) }
                .map { analisisMinggu(kalender, it, profil) }
                .toList()
            val acara = pekan.first { it.hari(dipilih) != null }.acara
                .filter { it.mulai.tanggal(profil.zona) == dipilih }
                .sortedBy { it.mulai }
            val berslot = kalender.acaraAktif.mapNotNull { it.tugasId }.toSet()
            val jawaban = keadaan.checkin[hariIni]
            val besok = keadaanPet(kalender, hariIni.plusDays(1), profil)
            return BerandaUiState(
                zona = profil.zona,
                sekarang = sekarang,
                hariIni = hariIni,
                petTampil = true,
                ringkas = ringkasHari(kalender, dipilih, profil, sekarang),
                pet = keadaanPet(kalender, dipilih, profil),
                dipilih = dipilih,
                bulanTerbuka = bulan,
                petak = pekan.flatMap { minggu -> minggu.harian.map { PetakHari(it.tanggal, it.totalJam) } },
                acara = acara,
                celah = celahHari(acara, dipilih, profil.zona).filter { it.jam >= CELAH_TAMPIL_JAM },
                catatan = kalender.tugas
                    .filter { it.status == StatusTugas.BELUM }
                    .sortedWith(compareBy({ it.deadline }, { it.prioritas }))
                    .take(CATATAN_MAKS)
                    .map { CatatanTugas(it, terjadwal = it.id in berslot) },
                undangan = keadaan.grup.flatMap { grup ->
                    grup.ajakan.filter { it.menungguJawabanku }.map { ajakan ->
                        val inisial = grup.anggota.firstOrNull { it.nama == ajakan.pengirim }?.inisial.orEmpty()
                        UndanganGrup(grup.id, inisial, ajakan)
                    }
                },
                balasan = jawaban?.let {
                    BalasanCheckin(
                        jawaban = it,
                        besok = besok,
                        peringatan = tingkatPeringatan(
                            besok.batasTerlewat,
                            lebihBeratDariBiasanya(keadaan.checkin, hariIni),
                        ),
                        saran = if (besok.batasTerlewat) {
                            saranRingankan(kalender, besok.tanggal, profil, sekarang)
                        } else {
                            null
                        },
                        perluDukungan = perluSaranDukungan(
                            (0L until 7L).map { mundur -> keadaan.checkin[hariIni.minusDays(mundur)] },
                        ),
                    )
                },
            )
        }
    }
}
