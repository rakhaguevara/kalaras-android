package com.example.smartcalendar.ui.kalender

import androidx.lifecycle.viewModelScope
import com.example.smartcalendar.data.Jam
import com.example.smartcalendar.data.KalenderRepository
import com.example.smartcalendar.data.Keadaan
import com.example.smartcalendar.engine.Acara
import com.example.smartcalendar.engine.Bentrok
import com.example.smartcalendar.engine.StatusAcara
import com.example.smartcalendar.engine.analisisMinggu
import com.example.smartcalendar.engine.awalMinggu
import com.example.smartcalendar.engine.ekspansi
import com.example.smartcalendar.mvvm.BaseViewModel
import com.example.smartcalendar.ui.komponen.tanggal
import java.time.LocalDate
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach

internal class KalenderViewModel(
    private val repo: KalenderRepository,
    private val jam: Jam,
    tanggal: LocalDate = jam.hariIni(),
) :
    BaseViewModel<KalenderUiState, KalenderEvent, KalenderEfek>(
        hitung(repo.keadaan.value, PilihanKalender(dipilih = tanggal), jam),
    ) {

    init {
        repo.keadaan.onEach { muat(it, state.value.pilihan) }.launchIn(viewModelScope)
    }

    override fun tangani(event: KalenderEvent) = when (event) {
        is KalenderEvent.PilihTanggal -> pilih { it.copy(dipilih = event.tanggal) }
        is KalenderEvent.GeserMinggu -> pilih { geserMinggu(it, event.arah) }
        is KalenderEvent.GeserBulan -> pilih { geserBulan(it, event.arah) }
        KalenderEvent.KeHariIni -> pilih { it.copy(dipilih = jam.hariIni()) }
        is KalenderEvent.UbahTampilan -> pilih { it.copy(tampilan = event.tampilan) }
        is KalenderEvent.UbahFilter -> pilih { it.copy(filter = event.filter) }
        is KalenderEvent.BukaDetail -> bukaDetail(event.kejadian)
        KalenderEvent.TutupDetail -> ubah { it.copy(detail = null) }
        KalenderEvent.MintaHapus -> ubahDetail { it.copy(konfirmasiHapus = true) }
        KalenderEvent.BatalHapus -> ubahDetail { it.copy(konfirmasiHapus = false) }
        KalenderEvent.Hapus -> denganDetail { repo.hapusAcara(it) }
        KalenderEvent.AktifkanDraf -> denganDetail { aktifkanDraf(it) }
        KalenderEvent.BukaImpor -> ubah { it.copy(impor = FormImpor()) }
        KalenderEvent.TutupImpor -> ubah { it.copy(impor = null) }
        is KalenderEvent.PilihTabImpor -> ubahImpor { it.copy(tabGambar = event.gambar) }
        is KalenderEvent.SetujuKirim -> ubahImpor { it.copy(setujuKirim = event.setuju) }
        KalenderEvent.PilihGambarKrs -> pilihGambarKrs()
    }

    private fun pilih(perubahan: (PilihanKalender) -> PilihanKalender) =
        muat(repo.keadaan.value, perubahan(state.value.pilihan))

    /** Recomputes the data for [pilihan] and keeps the open sheets. */
    private fun muat(keadaan: Keadaan, pilihan: PilihanKalender) {
        val baru = hitung(keadaan, pilihan, jam)
        ubah { baru.copy(detail = it.detail, impor = it.impor) }
    }

    private fun geserMinggu(pilihan: PilihanKalender, arah: Int): PilihanKalender {
        val baru = pilihan.dipilih.plusWeeks(arah.toLong())
        // Land on today when returning to the current week, else on Monday.
        val hari = if (awalMinggu(baru) == awalMinggu(jam.hariIni())) jam.hariIni() else awalMinggu(baru)
        return pilihan.copy(dipilih = hari)
    }

    private fun geserBulan(pilihan: PilihanKalender, arah: Int): PilihanKalender {
        val baru = pilihan.dipilih.plusMonths(arah.toLong())
        val hari = minOf(pilihan.dipilih.dayOfMonth, baru.lengthOfMonth())
        return pilihan.copy(dipilih = baru.withDayOfMonth(hari))
    }

    private fun bukaDetail(kejadian: Acara) {
        val induk = repo.keadaan.value.kalender.acara.firstOrNull { it.id == kejadian.idInduk }
        ubah { it.copy(detail = DetailAcara(kejadian, induk)) }
    }

    private fun ubahDetail(perubahan: (DetailAcara) -> DetailAcara) = ubah {
        it.copy(detail = it.detail?.let(perubahan))
    }

    private fun ubahImpor(perubahan: (FormImpor) -> FormImpor) = ubah { it.copy(impor = it.impor?.let(perubahan)) }

    /** Closes the sheet, then acts on the id of its stored acara. */
    private fun denganDetail(aksi: (String) -> Unit) {
        val id = state.value.detail?.kejadian?.idInduk ?: return
        ubah { it.copy(detail = null) }
        aksi(id)
    }

    private fun aktifkanDraf(idInduk: String) {
        val acara = repo.keadaan.value.kalender.acara.firstOrNull { it.id == idInduk } ?: return
        repo.simpanAcara(listOf(acara.copy(status = StatusAcara.AKTIF)))
    }

    private fun pilihGambarKrs() {
        // A KRS image goes to the AI service, so it needs consent first.
        if (state.value.impor?.setujuKirim != true) return
        ubah { it.copy(impor = null) }
        kirim(KalenderEfek.BukaPemilihGambar)
    }

    private companion object {
        fun hitung(keadaan: Keadaan, pilihan: PilihanKalender, jam: Jam): KalenderUiState {
            val zona = keadaan.profil.zona
            val analisis = analisisMinggu(keadaan.kalender, pilihan.dipilih, keadaan.profil)
            val awal = analisis.awal
            val akhir = awal.plusDays(6)
            val draf = ekspansi(keadaan.kalender.acara.filter { it.status == StatusAcara.DRAF }, awal, akhir, zona)
            val kejadian = (analisis.acara + draf).filter {
                val tanggal = it.mulai.tanggal(zona)
                !tanggal.isBefore(awal) && !tanggal.isAfter(akhir)
            }
            val bentrokPer = buildMap<String, MutableList<Bentrok>> {
                analisis.bentrok.forEach { masalah ->
                    masalah.acara.forEach { acara ->
                        getOrPut(acara.id) {
                            mutableListOf()
                        } += masalah
                    }
                }
            }
            val jamKosong = analisis.harian.sumOf { maxOf(0.0, keadaan.profil.kapasitasJam - it.totalJam) }
            val bulan: LocalDate = pilihan.dipilih.withDayOfMonth(1)
            val hariBerAcara = ekspansi(keadaan.kalender.acara, bulan, bulan.plusMonths(1).minusDays(1), zona)
                .map { it.mulai.tanggal(zona) }.toSet()
            return KalenderUiState(
                zona, jam.sekarang(), jam.hariIni(), pilihan, analisis, kejadian, bentrokPer, jamKosong,
                keadaan.profil.kapasitasJam, hariBerAcara,
            )
        }
    }
}
