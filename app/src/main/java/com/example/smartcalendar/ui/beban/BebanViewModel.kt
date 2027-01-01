package com.example.smartcalendar.ui.beban

import androidx.lifecycle.viewModelScope
import com.example.smartcalendar.data.Jam
import com.example.smartcalendar.data.KalenderRepository
import com.example.smartcalendar.data.Keadaan
import com.example.smartcalendar.data.PreferensiRepository
import com.example.smartcalendar.engine.Bentrok
import com.example.smartcalendar.engine.KategoriBeban
import com.example.smartcalendar.engine.analisisMinggu
import com.example.smartcalendar.engine.angkaJam
import com.example.smartcalendar.engine.awalMinggu
import com.example.smartcalendar.engine.hitungPoin
import com.example.smartcalendar.engine.hitungRealisasi
import com.example.smartcalendar.engine.keadaanPet
import com.example.smartcalendar.engine.lebihBeratDariBiasanya
import com.example.smartcalendar.engine.nasihat
import com.example.smartcalendar.engine.perluSaranDukungan
import com.example.smartcalendar.engine.petaSemester
import com.example.smartcalendar.engine.saranRingankan
import com.example.smartcalendar.engine.tingkatPeringatan
import com.example.smartcalendar.engine.usulKapasitas
import com.example.smartcalendar.mvvm.BaseViewModel
import com.example.smartcalendar.ui.komponen.hariJamTeks
import com.example.smartcalendar.ui.komponen.tanggal
import java.time.LocalDate
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach

internal class BebanViewModel(
    private val repo: KalenderRepository,
    preferensi: PreferensiRepository,
    private val jam: Jam,
) :
    BaseViewModel<BebanUiState, BebanEvent, BebanEfek>(hitung(repo.keadaan.value, jam, jam.hariIni())) {

    private var urung: (() -> Unit)? = null
    private var petTampil = true

    init {
        preferensi.sesi.onEach {
            petTampil = it.petTampil
            muat()
        }.launchIn(viewModelScope)
        repo.keadaan.onEach { muat() }.launchIn(viewModelScope)
    }

    override fun tangani(event: BebanEvent) = when (event) {
        is BebanEvent.PilihTab -> {
            ubah { it.copy(tab = event.tab) }
            muat()
        }

        is BebanEvent.PilihHari -> {
            ubah { it.copy(tanggalDipilih = event.tanggal) }
            muat()
        }

        is BebanEvent.GeserMinggu -> muat(minggu = state.value.minggu.plusWeeks(event.arah.toLong()))

        is BebanEvent.PilihMinggu -> ubah { it.copy(mingguSemester = event.awal) }

        is BebanEvent.BukaMinggu -> {
            ubah { it.copy(tab = TabBeban.MINGGU) }
            muat(minggu = event.awal)
        }

        is BebanEvent.BukaRincian -> ubah { it.copy(tanggalRincian = event.tanggal) }

        BebanEvent.TutupRincian -> ubah { it.copy(tanggalRincian = null) }

        is BebanEvent.Checkin -> repo.checkin(jam.hariIni(), event.tingkat)

        BebanEvent.TerimaSaran -> terimaSaran()

        is BebanEvent.GeserReview -> geserReview(event.arah)

        is BebanEvent.TandaiTerlaksana -> repo.tandaiTerlaksana(event.idKejadian, event.terlaksana)

        is BebanEvent.JawabUsulan -> jawabUsulan(event.terima)

        BebanEvent.Urungkan -> {
            urung?.invoke()
            urung = null
        }
    }

    private fun terimaSaran() {
        val saran = state.value.saran ?: return
        repo.simpanAcara(listOf(saran.sesudahDipindah))
        umumkan("${saran.acara.judul} pindah ke ${saran.mulai.hariJamTeks(state.value.profil.zona)}.") {
            repo.simpanAcara(listOf(saran.acara))
        }
    }

    /** Only weeks that are over can be reviewed. */
    private fun geserReview(arah: Int) {
        val awal = state.value.review.analisis.awal.plusWeeks(arah.toLong())
        if (awal.isBefore(awalMinggu(jam.hariIni()))) muat(review = awal)
    }

    private fun jawabUsulan(terima: Boolean) {
        val review = state.value.review
        val usul = review.usulKapasitas ?: return
        val lama = repo.keadaan.value.profil
        repo.jawabUsulan(review.analisis.awal)
        if (!terima) return
        repo.ubahProfil(lama.copy(kapasitasJam = usul))
        umumkan("Kapasitas jadi ${angkaJam(usul)} jam.") { repo.ubahProfil(lama) }
    }

    private fun umumkan(teks: String, batalkan: () -> Unit) {
        urung = batalkan
        kirim(BebanEfek.Pesan(teks))
    }

    /** Recomputes the data for [minggu] and [review], and keeps the user's tab and selection. */
    private fun muat(
        minggu: LocalDate = state.value.minggu,
        review: LocalDate = state.value.review.analisis.awal,
    ) {
        val keadaan = repo.keadaan.value
        val lama = state.value
        val baru = hitung(keadaan, jam, minggu, review)
        // A new week starts on today when it contains today, otherwise on its Monday.
        val dipilih = if (baru.minggu == lama.minggu) lama.tanggalDipilih else baru.tanggalDipilih
        val lengkap = baru.copy(
            tab = lama.tab,
            tanggalRincian = lama.tanggalRincian,
            tanggalDipilih = dipilih,
            mingguSemester = lama.mingguSemester,
            pet = if (petTampil) keadaanPet(keadaan.kalender, dipilih, keadaan.profil) else null,
        )
        ubah {
            lengkap.copy(
                saran = if (lengkap.perluDiringankan) {
                    saranRingankan(keadaan.kalender, dipilih, keadaan.profil, jam.sekarang())
                } else {
                    null
                },
                semester = if (lengkap.tab == TabBeban.SEMESTER) semester(keadaan) else emptyList(),
            )
        }
    }

    /** shortcut: the semester starts with the first acara; ask for its dates once the profile stores them. */
    private fun semester(keadaan: Keadaan) =
        keadaan.kalender.acaraAktif.minOfOrNull { it.mulai }
            ?.let { petaSemester(keadaan.kalender, it.tanggal(keadaan.profil.zona), keadaan.profil) }
            .orEmpty()

    private companion object {
        fun hitung(
            keadaan: Keadaan,
            jam: Jam,
            minggu: LocalDate,
            review: LocalDate = jam.hariIni().minusWeeks(1),
        ): BebanUiState {
            val hariIni = jam.hariIni()
            val analisis = analisisMinggu(keadaan.kalender, minggu, keadaan.profil)
            // Today's points need today's score even when another week is on screen.
            val mingguIni =
                if (analisis.hari(hariIni) != null) {
                    analisis
                } else {
                    analisisMinggu(keadaan.kalender, hariIni, keadaan.profil)
                }
            val poin = mingguIni.hari(hariIni)?.let { hitungPoin(it.skor, keadaan.checkin[hariIni]) }
            val riwayat = (0L until 7L).map { keadaan.checkin[hariIni.minusDays(it)] }
            val lebihBerat = lebihBeratDariBiasanya(keadaan.checkin, hariIni)
            return BebanUiState(
                hariIni = hariIni,
                minggu = analisis.awal,
                analisis = analisis,
                profil = keadaan.profil,
                checkin = keadaan.checkin,
                poinHariIni = poin,
                nasihat = poin?.let { nasihat(it.kategori, perluSaranDukungan(riwayat)) },
                peringatan = tingkatPeringatan(
                    keadaanPet(keadaan.kalender, hariIni, keadaan.profil).batasTerlewat,
                    lebihBerat,
                ),
                lebihBerat = lebihBerat,
                review = reviewMinggu(keadaan, review, hariIni),
                tanggalDipilih = if (analisis.hari(hariIni) != null) hariIni else analisis.awal,
                mingguSemester = awalMinggu(hariIni),
            )
        }

        fun reviewMinggu(keadaan: Keadaan, minggu: LocalDate, hariIni: LocalDate): ReviewMinggu {
            val profil = keadaan.profil
            val analisis = analisisMinggu(keadaan.kalender, minggu, profil)
            // The analysis also carries the neighbouring days, which belong to other reviews.
            val acara = analisis.acara
                .filter { analisis.hari(it.mulai.tanggal(profil.zona)) != null }
                .sortedBy { it.mulai }
            val realisasi = hitungRealisasi(acara, keadaan.batal)
            return ReviewMinggu(
                analisis = analisis,
                acara = acara,
                batal = keadaan.batal,
                realisasi = realisasi,
                malamTerpotong = analisis.bentrok.count { it is Bentrok.IstirahatTerpotong },
                hariBeratBerikutnya = analisisMinggu(keadaan.kalender, hariIni, profil).harian
                    .filter { it.kategori != KategoriBeban.RINGAN },
                usulKapasitas = usulKapasitas(realisasi, profil.kapasitasJam)
                    .takeIf { analisis.awal !in keadaan.usulanDijawab },
            )
        }
    }
}
