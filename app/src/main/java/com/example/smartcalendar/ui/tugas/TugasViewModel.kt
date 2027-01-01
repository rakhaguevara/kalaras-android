package com.example.smartcalendar.ui.tugas

import androidx.lifecycle.viewModelScope
import com.example.smartcalendar.data.Jam
import com.example.smartcalendar.data.KalenderRepository
import com.example.smartcalendar.data.Keadaan
import com.example.smartcalendar.engine.Acara
import com.example.smartcalendar.engine.HasilPenyusunan
import com.example.smartcalendar.engine.Kalender
import com.example.smartcalendar.engine.Langkah
import com.example.smartcalendar.engine.LangkahTugas
import com.example.smartcalendar.engine.StatusAcara
import com.example.smartcalendar.engine.StatusTugas
import com.example.smartcalendar.engine.Tugas
import com.example.smartcalendar.engine.blokTerlewat
import com.example.smartcalendar.engine.centang
import com.example.smartcalendar.engine.selesaikan
import com.example.smartcalendar.engine.susunJadwal
import com.example.smartcalendar.mvvm.BaseViewModel
import com.example.smartcalendar.ui.komponen.hariJamTeks
import com.example.smartcalendar.ui.komponen.tanggal
import java.time.LocalDate
import java.time.LocalTime
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach

internal const val LANGKAH_JAM = 0.5
private const val MAKS_JAM = 20.0

/** The engine never places a block shorter than 45 minutes, so half an hour would be a false promise. */
private const val MIN_JAM = 1.0

internal class TugasViewModel(private val repo: KalenderRepository, private val jam: Jam) :
    BaseViewModel<TugasUiState, TugasEvent, TugasEfek>(
        TugasUiState(jam.zona, jam.sekarang(), jam.hariIni(), dipilih = jam.hariIni()),
    ) {
    /** Puts back what the last message said was changed. */
    private var urung: (() -> Unit)? = null

    init {
        repo.keadaan.onEach(::muat).launchIn(viewModelScope)
    }

    private fun muat(keadaan: Keadaan) {
        val kalender = keadaan.kalender
        val zona = keadaan.profil.zona
        val sekarang = jam.sekarang()
        val tugasPer = kalender.tugas.associateBy { it.id }
        val terlewat = blokTerlewat(kalender, sekarang).map { it.id }.toSet()
        val berwaktu = kalender.acaraAktif.filter { it.selesai.isAfter(sekarang) }.mapNotNull { it.tugasId }.toSet()
        val tugasTerlewat = kalender.acara.filter { it.id in terlewat }.mapNotNull { it.tugasId }.toSet()
        ubah { ui ->
            ui.copy(
                zona = zona,
                blok = kalender.acaraAktif
                    .filter { it.mulai.tanggal(zona) == ui.dipilih }
                    .sortedBy { it.mulai }
                    .mapNotNull { acara ->
                        tugasPer[acara.tugasId]?.let { BlokTugas(acara, it, terlewat = acara.id in terlewat) }
                    },
                menunggu = kalender.tugas
                    .filter { it.status == StatusTugas.BELUM && it.id !in berwaktu }
                    .sortedWith(compareBy({ it.deadline }, { it.prioritas }))
                    .map { TugasMenunggu(it, terlewat = it.id in tugasTerlewat) },
                adaTugas = kalender.tugas.isNotEmpty(),
                selesai = kalender.tugas.filter { it.status == StatusTugas.SELESAI },
            )
        }
    }

    override fun tangani(event: TugasEvent) = when (event) {
        is TugasEvent.PilihHari -> pilihHari(event.tanggal)

        is TugasEvent.GeserMinggu -> pilihHari(state.value.dipilih.plusWeeks(event.arah.toLong()))

        is TugasEvent.BukaKartu -> ubah { it.copy(terbuka = if (it.terbuka == event.id) null else event.id) }

        is TugasEvent.TujuTugas -> tujuTugas(event.id)

        is TugasEvent.Centang -> denganTugas(event.tugasId) { simpanTugas(it, it.centang(event.langkahId)) }

        is TugasEvent.TandaiSelesai -> denganTugas(event.id) {
            simpanTugas(it, if (event.selesai) it.selesaikan() else it.copy(status = StatusTugas.BELUM))
        }

        is TugasEvent.Hapus -> denganTugas(event.id, ::hapus)

        is TugasEvent.BukaForm -> bukaForm(event.id)

        TugasEvent.TutupForm -> ubah { it.copy(form = null) }

        is TugasEvent.UbahForm -> ubah { it.copy(form = it.form?.let(event.perubahan)) }

        TugasEvent.TambahLangkah -> tambahLangkah()

        TugasEvent.Simpan -> simpan()

        is TugasEvent.BukaCari -> denganTugas(event.id, ::bukaCari)

        is TugasEvent.UbahJamCari -> ubahJamCari(event.selisih)

        TugasEvent.PakaiWaktu -> pakaiWaktu()

        TugasEvent.TutupCari -> ubah { it.copy(cari = null) }

        TugasEvent.Urungkan -> {
            urung?.invoke()
            urung = null
        }
    }

    private fun denganTugas(id: String, aksi: (Tugas) -> Unit) {
        repo.keadaan.value.kalender.tugas.firstOrNull { it.id == id }?.let(aksi)
    }

    private fun pilihHari(tanggal: LocalDate) {
        ubah { it.copy(dipilih = tanggal) }
        muat(repo.keadaan.value)
    }

    private fun tujuTugas(id: String) {
        val blok = repo.keadaan.value.kalender.acaraAktif
            .filter { it.tugasId == id && it.selesai.isAfter(jam.sekarang()) }
            .minByOrNull { it.mulai }
        ubah { it.copy(terbuka = id) }
        if (blok != null) pilihHari(blok.mulai.tanggal(state.value.zona))
    }

    /** Only finishing a task is announced: a single tick is already visible and can be unticked. */
    private fun simpanTugas(lama: Tugas, baru: Tugas) {
        repo.simpanTugas(listOf(baru))
        if (lama.status == StatusTugas.BELUM && baru.status == StatusTugas.SELESAI) {
            umumkan("${baru.judul} selesai.") { repo.simpanTugas(listOf(lama)) }
        }
    }

    private fun hapus(tugas: Tugas) {
        val blok = repo.keadaan.value.kalender.acara.filter { it.tugasId == tugas.id }
        repo.hapusTugas(tugas.id, jam.sekarang())
        umumkan("${tugas.judul} dihapus.") {
            repo.simpanTugas(listOf(tugas))
            repo.simpanAcara(blok)
        }
    }

    private fun umumkan(teks: String, batalkan: () -> Unit) {
        urung = batalkan
        kirim(TugasEfek.Pesan(teks))
    }

    // Form

    private fun bukaForm(id: String?) {
        val zona = state.value.zona
        val tugas = repo.keadaan.value.kalender.tugas.firstOrNull { it.id == id }
        val form = if (tugas == null) {
            FormTugas(tanggal = jam.hariIni().plusDays(3), jam = LocalTime.of(23, 59))
        } else {
            FormTugas(
                id = tugas.id,
                tanggal = tugas.deadline.tanggal(zona),
                jam = tugas.deadline.atZone(zona).toLocalTime(),
                judul = tugas.judul,
                mataKuliah = tugas.mataKuliah.orEmpty(),
                prioritas = tugas.prioritas,
                estimasiJam = tugas.perkiraanJam() ?: 0.0,
                langkah = tugas.langkah,
            )
        }
        ubah { it.copy(form = form) }
    }

    private fun tambahLangkah() {
        val id = repo.idBaru("langkah")
        ubah { ui ->
            val form = ui.form?.takeIf { it.langkahBaru.isNotBlank() } ?: return@ubah ui
            val baru = LangkahTugas(id, form.langkahBaru.trim())
            ui.copy(form = form.copy(langkah = form.langkah + baru, langkahBaru = ""))
        }
    }

    private fun simpan() {
        // A step still in the text field counts, so it is not lost on save.
        tambahLangkah()
        val form = state.value.form ?: return
        if (form.judul.isBlank()) return
        val lama = repo.keadaan.value.kalender.tugas.firstOrNull { it.id == form.id }
        val tenggat = form.tanggal.atTime(form.jam).atZone(state.value.zona).toInstant()
        val dasar = lama ?: Tugas(repo.idBaru("tugas"), "", tenggat)
        // An untouched estimate keeps its original range.
        val perkiraan = form.estimasiJam.takeIf { it > 0 }
        val rentangLama = lama != null && lama.perkiraanJam() == perkiraan
        val tugas = dasar.copy(
            judul = form.judul.trim(),
            deadline = tenggat,
            estimasiJamMin = if (rentangLama) lama.estimasiJamMin else perkiraan,
            estimasiJamMaks = if (rentangLama) lama.estimasiJamMaks else perkiraan,
            prioritas = form.prioritas,
            mataKuliah = form.mataKuliah.trim().ifEmpty { null },
            langkah = form.langkah,
            status = when {
                form.langkah.isEmpty() -> dasar.status
                form.langkah.all { it.selesai } -> StatusTugas.SELESAI
                else -> StatusTugas.BELUM
            },
        )
        repo.simpanTugas(listOf(tugas))
        // A new task goes straight to "Belum dijadwalkan", so open it there.
        ubah { it.copy(form = null, terbuka = if (lama == null) tugas.id else it.terbuka) }
    }

    // Finding time

    private fun bukaCari(tugas: Tugas) {
        ubah { it.copy(cari = susun(tugas, tugas.perkiraanJam() ?: 0.0)) }
    }

    private fun ubahJamCari(selisih: Double) = ubah { ui ->
        ui.copy(cari = ui.cari?.let { susun(it.tugas, (it.jam + selisih).coerceIn(MIN_JAM, MAKS_JAM)) })
    }

    /** Without hours there is no proposal: the user is asked instead of guessed for. */
    private fun susun(tugas: Tugas, jamKerja: Double): CariWaktu {
        if (jamKerja <= 0) return CariWaktu(tugas, 0.0, hasil = null)
        val keadaan = repo.keadaan.value
        val sekarang = jam.sekarang()
        val tanpaBlokTugas: Kalender =
            keadaan.kalender.copy(acara = keadaan.kalender.acara.filter { it.tugasId != tugas.id })
        val langkah = listOf(Langkah(tugas.id, 1, tugas.judul, jamKerja))
        return CariWaktu(
            tugas,
            jamKerja,
            susunJadwal(tanpaBlokTugas, langkah, tugas.deadline, keadaan.profil, sekarang, tugas.id),
        )
    }

    private fun pakaiWaktu() {
        val cari = state.value.cari ?: return
        val rencana = cari.hasil as? HasilPenyusunan.Rencana ?: return
        val id = cari.tugas.id
        val blokLama = repo.keadaan.value.kalender.acara.filter { it.tugasId == id }
        val lewat = blokLama.filter { !it.selesai.isAfter(jam.sekarang()) }
        val baru: List<Acara> = rencana.blok.map {
            it.keAcaraDraf(repo.idBaru("blok"), id).copy(status = StatusAcara.AKTIF)
        }
        repo.gantiBlokTugas(id, lewat + baru)
        val pertama = baru.minBy { it.mulai }
        ubah { it.copy(cari = null, terbuka = id) }
        pilihHari(pertama.mulai.tanggal(state.value.zona))
        val jumlah = if (baru.size == 1) "" else "${baru.size} waktu, mulai "
        umumkan("Dijadwalkan $jumlah${pertama.mulai.hariJamTeks(state.value.zona)}.") {
            repo.gantiBlokTugas(id, blokLama)
        }
    }

    private fun Tugas.perkiraanJam(): Double? {
        val paling = estimasiJamMaks ?: return estimasiJamMin
        return ((estimasiJamMin ?: paling) + paling) / 2
    }
}
