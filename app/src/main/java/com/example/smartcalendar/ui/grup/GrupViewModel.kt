package com.example.smartcalendar.ui.grup

import androidx.lifecycle.viewModelScope
import com.example.smartcalendar.data.Ajakan
import com.example.smartcalendar.data.Grup
import com.example.smartcalendar.data.Jam
import com.example.smartcalendar.data.JawabanAjakan
import com.example.smartcalendar.data.KalenderRepository
import com.example.smartcalendar.data.Keadaan
import com.example.smartcalendar.engine.Acara
import com.example.smartcalendar.engine.Rentang
import com.example.smartcalendar.engine.analisisMinggu
import com.example.smartcalendar.engine.awalMinggu
import com.example.smartcalendar.engine.blokSibuk
import com.example.smartcalendar.engine.kosongBersama
import com.example.smartcalendar.engine.waktuLain
import com.example.smartcalendar.mvvm.BaseViewModel
import com.example.smartcalendar.ui.komponen.jamTeks
import com.example.smartcalendar.ui.komponen.rentangJam
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach

private const val WAKTU_BARU_MAKS = 3
private val LANGKAH: Duration = Duration.ofMinutes(30)
private const val LANGKAH_JAM = 0.5

internal class GrupViewModel(private val repo: KalenderRepository, private val jam: Jam) :
    BaseViewModel<GrupUiState, GrupEvent, GrupEfek>(hitung(repo.keadaan.value, jam, null, jam.hariIni())) {

    private var urung: (() -> Unit)? = null

    /** On the "Acara bareng" page the form follows the chosen day and group. */
    private var formIkutHari = false

    init {
        repo.keadaan.onEach { muat() }.launchIn(viewModelScope)
    }

    override fun tangani(event: GrupEvent) = when (event) {
        is GrupEvent.PilihGrup -> muat(grupId = event.id)
        is GrupEvent.PilihTampilan -> ubah { it.copy(tampilan = event.tampilan) }
        is GrupEvent.PilihHari -> ubah {
            pasangForm(it.copy(dipilih = event.tanggal, tampilan = TampilanGrup.HARI))
        }
        is GrupEvent.LihatMilikku -> lihatMilikku(event.blok)
        is GrupEvent.AturBerbagi -> aturBerbagi(event.aktif)
        GrupEvent.MulaiAcaraBareng -> mulaiAcaraBareng()
        is GrupEvent.BukaForm -> ubah { it.copy(form = formUntuk(event.kosong, it.form)) }
        is GrupEvent.UbahJudul -> ubahForm { it.copy(judul = event.judul) }
        is GrupEvent.GeserMulai -> ubahForm { it.geserMulai(event.arah) }
        is GrupEvent.GeserLama -> ubahForm { it.geserLama(event.arah) }
        GrupEvent.KirimAjakan -> kirimAjakan()
        is GrupEvent.Jawab -> jawab(event.id, event.jawaban)
        is GrupEvent.UbahJawaban -> ubahJawaban(event.id)
        is GrupEvent.CariWaktuBaru -> cariWaktuBaru(event.id)
        is GrupEvent.PilihWaktuLain -> pilihWaktuLain(event.waktu)
        GrupEvent.KirimWaktu -> kirimWaktu()
        GrupEvent.TutupLembar -> tutupLembar()
        GrupEvent.Urungkan -> {
            urung?.invoke()
            urung = null
        }
    }

    private fun tutupLembar() = ubah { it.copy(form = null, pilihWaktu = null) }

    private fun umumkan(teks: String, terkirim: Boolean = false, batalkan: () -> Unit) {
        urung = batalkan
        kirim(GrupEfek.Pesan(teks, terkirim = terkirim))
    }

    private fun lihatMilikku(blok: Rentang) {
        val zona = state.value.zona
        val isi = acaraPekan(repo.keadaan.value, jam.hariIni()).filter { it.bertabrakan(blok) }
        kirim(
            GrupEfek.Pesan(
                isi.joinToString { "${it.judul} ${rentangJam(it.mulai, it.selesai, zona)}" } + ".",
                bisaUrung = false,
            ),
        )
    }

    private fun aturBerbagi(aktif: Boolean) {
        val grup = state.value.grup ?: return
        repo.aturBerbagi(grup.id, aktif)
        umumkan(if (aktif) "Jam sibukmu terlihat di grup ini." else "Jam sibukmu ditutup.") {
            repo.aturBerbagi(grup.id, !aktif)
        }
    }

    // New invitation

    /** A rotated screen asks again; the form it already has stays. */
    private fun mulaiAcaraBareng() {
        if (formIkutHari) return
        formIkutHari = true
        ubah { ui ->
            pasangForm(ui.copy(dipilih = ui.pekan.firstOrNull { !ui.kosong[it].isNullOrEmpty() } ?: ui.dipilih))
        }
    }

    private fun pasangForm(ui: GrupUiState): GrupUiState {
        if (!formIkutHari || ui.formCocok != null) return ui
        val waktu = ui.kosongHariIni.firstOrNull() ?: return ui
        return ui.copy(form = formUntuk(waktu, ui.form))
    }

    /** What was typed survives a change of time. */
    private fun formUntuk(kosong: Rentang, lama: FormAjakan?) = FormAjakan(
        kosong,
        mulai = kosong.mulai.coerceAtLeast(jam.sekarang()),
        jam = (lama?.jam ?: 1.0).coerceAtMost(kosong.jam),
        judul = lama?.judul.orEmpty(),
    )

    private fun ubahForm(perubahan: (FormAjakan) -> FormAjakan) = ubah { ui ->
        ui.copy(form = ui.form?.let { perubahan(it).copy(galat = null) })
    }

    private fun FormAjakan.geserMulai(arah: Int): FormAjakan {
        val baru = mulai.plus(LANGKAH.multipliedBy(arah.toLong()))
        val sekarang = this@GrupViewModel.jam.sekarang()
        val boleh = !baru.isBefore(kosong.mulai) && !baru.isBefore(sekarang) && baru.isBefore(kosong.selesai)
        return if (boleh) copy(mulai = baru) else this
    }

    private fun FormAjakan.geserLama(arah: Int) =
        copy(jam = (jam + arah * LANGKAH_JAM).coerceIn(LANGKAH_JAM, kosong.jam.coerceAtLeast(LANGKAH_JAM)))

    private fun kirimAjakan() {
        val ui = state.value
        val (form, grup) = (ui.form ?: return) to (ui.grup ?: return)
        val selesai = form.mulai.plus(Duration.ofMinutes((form.jam * 60).toLong()))
        val galat = when {
            form.judul.isBlank() -> "Isi nama kegiatannya."

            // AC-36: past the band someone is busy, so the time is refused instead of sent.
            selesai.isAfter(form.kosong.selesai) ->
                "Selesainya lewat dari ${form.kosong.selesai.jamTeks(ui.zona)}. Mulai lebih awal atau persingkat."

            else -> null
        }
        if (galat != null) return ubah { it.copy(form = form.copy(galat = galat)) }
        val ajakan = Ajakan(
            id = repo.idBaru("ajakan"),
            judul = form.judul.trim(),
            pengirim = null,
            waktu = Rentang(form.mulai, selesai),
            bisa = 1,
        )
        repo.simpanAjakan(grup.id, ajakan)
        samakanKalender(ajakan)
        tutupLembar()
        umumkan("Ajakan terkirim dan masuk ke kalendermu.", terkirim = true) {
            repo.hapusAjakan(grup.id, ajakan.id)
            repo.hapusAcara(ajakan.idAcara)
        }
    }

    // Answers

    private fun grupDari(id: String): Grup? =
        repo.keadaan.value.grup.firstOrNull { grup -> grup.ajakan.any { it.id == id } }

    private fun ajakan(id: String): Ajakan? = grupDari(id)?.ajakan?.first { it.id == id }

    private fun simpan(baru: Ajakan) {
        val grup = grupDari(baru.id) ?: return
        repo.simpanAjakan(grup.id, baru)
        samakanKalender(baru)
    }

    /**
     * Every answer, new time, and undo passes here, so the calendar always agrees with the invitation.
     * shortcut: the event counts before everyone agreed (FR-30), wait for the lock once answers come from a server.
     */
    private fun samakanKalender(ajakan: Ajakan) {
        val acara = ajakan.acaraku
        if (acara == null) repo.hapusAcara(ajakan.idAcara) else repo.simpanAcara(listOf(acara))
    }

    private fun jawab(id: String, jawaban: JawabanAjakan) {
        val lama = ajakan(id) ?: return
        if (jawaban == JawabanAjakan.BENTROK) {
            val keadaan = repo.keadaan.value
            val pilihan = waktuLain(keadaan.kalender, lama.waktu, jam.sekarang(), state.value.zona)
            return ubah { it.copy(pilihWaktu = PilihWaktu(lama, pilihan, terpilih = pilihan.take(2).toSet())) }
        }
        simpan(lama.copy(jawabanku = JawabanAjakan.BISA, bisa = lama.bisa + 1))
        umumkan("${lama.judul} masuk ke kalendermu.") { simpan(lama) }
    }

    private fun ubahJawaban(id: String) {
        val lama = ajakan(id) ?: return
        val jawaban = lama.jawabanku ?: return
        simpan(
            lama.copy(
                jawabanku = null,
                waktuKosongku = emptyList(),
                bisa = lama.bisa - if (jawaban == JawabanAjakan.BISA) 1 else 0,
                bentrok = lama.bentrok - if (jawaban == JawabanAjakan.BENTROK) 1 else 0,
                mencariWaktu = false,
            ),
        )
    }

    /** One free time per day of this week, for an invitation the group could not make. */
    private fun cariWaktuBaru(id: String) {
        val lama = ajakan(id) ?: return
        // From the notifications the invitation can belong to a group that is not the open one.
        muat(grupId = grupDari(id)?.id)
        val durasi = Duration.between(lama.waktu.mulai, lama.waktu.selesai)
        val sekarang = jam.sekarang()
        val pilihan = state.value.pekan.mapNotNull { tanggal ->
            state.value.kosong[tanggal].orEmpty()
                .map { Rentang(it.mulai, it.mulai.plus(durasi)) to it.selesai }
                .firstOrNull { (calon, batas) ->
                    !calon.selesai.isAfter(batas) && !calon.mulai.isBefore(sekarang) && calon != lama.waktu
                }?.first
        }.take(WAKTU_BARU_MAKS)
        ubah { it.copy(pilihWaktu = PilihWaktu(lama, pilihan, terpilih = pilihan.take(1).toSet())) }
    }

    private fun pilihWaktuLain(waktu: Rentang) = ubah { ui ->
        val lama = ui.pilihWaktu ?: return@ubah ui
        val baru = when {
            lama.punyaku -> setOf(waktu)
            waktu in lama.terpilih -> lama.terpilih - waktu
            else -> lama.terpilih + waktu
        }
        ui.copy(pilihWaktu = lama.copy(terpilih = baru, galat = null))
    }

    private fun kirimWaktu() {
        val isian = state.value.pilihWaktu ?: return
        if (isian.terpilih.isEmpty() && isian.pilihan.isNotEmpty()) {
            return ubah { it.copy(pilihWaktu = isian.copy(galat = "Pilih minimal satu waktu.")) }
        }
        val lama = isian.ajakan
        val baru = if (isian.punyaku) {
            // A new time needs everyone's approval again (FR-31), so the old answers are gone.
            lama.copy(waktu = isian.terpilih.first(), bisa = 1, bentrok = 0, mencariWaktu = false)
        } else {
            lama.copy(
                jawabanku = JawabanAjakan.BENTROK,
                waktuKosongku = isian.pilihan.filter { it in isian.terpilih },
                bentrok = lama.bentrok + 1,
                mencariWaktu = true,
            )
        }
        simpan(baru)
        tutupLembar()
        val pesan = when {
            isian.punyaku -> "Waktu baru dikirim ke grup."
            isian.terpilih.isEmpty() -> "Kamu menjawab bentrok."
            else -> "Waktu kosongmu terkirim."
        }
        umumkan(pesan) { simpan(lama) }
    }

    /** Recomputes the data and keeps what the user opened. */
    private fun muat(grupId: String? = state.value.grup?.id) = ubah { lama ->
        pasangForm(
            hitung(repo.keadaan.value, jam, grupId, lama.dipilih).copy(
                tampilan = lama.tampilan,
                form = lama.form,
                pilihWaktu = lama.pilihWaktu,
            ),
        )
    }

    private companion object {
        fun Acara.bertabrakan(waktu: Rentang) = mulai.isBefore(waktu.selesai) && selesai.isAfter(waktu.mulai)

        fun acaraPekan(keadaan: Keadaan, hariIni: LocalDate): List<Acara> =
            analisisMinggu(keadaan.kalender, hariIni, keadaan.profil).acara

        fun hitung(keadaan: Keadaan, jam: Jam, grupId: String?, dipilih: LocalDate): GrupUiState {
            val zona = keadaan.profil.zona
            val hariIni = jam.hariIni()
            val awal = awalMinggu(hariIni)
            val pekan = (0L..6L).map { awal.plusDays(it) }
            val grup = keadaan.grup.firstOrNull { it.id == grupId } ?: keadaan.grup.firstOrNull()
            val kosong = GrupUiState(zona, hariIni, pekan, dipilih, keadaan.grup, grup)
            if (grup == null) return kosong

            val acara = acaraPekan(keadaan, hariIni)
            val orang = orang(grup, acara.map { Rentang(it.mulai, it.selesai) }, pekan, zona)
            return kosong.copy(
                orang = orang,
                kosong = pekan.associateWith { tanggal ->
                    kosongBersama(orang.mapNotNull { it.sibuk?.get(tanggal) }, tanggal, zona)
                        .filter { masihBisa(it, jam.sekarang()) }
                },
                ajakan = grup.ajakan.map { kartu(it, acara) },
                notifikasi = keadaan.grup.flatMap { asal ->
                    asal.ajakan.map { NotifikasiAjakan(asal.nama, asal.jumlahOrang, kartu(it, acara)) }
                },
            )
        }

        fun kartu(ajakan: Ajakan, acara: List<Acara>) = KartuAjakan(
            ajakan,
            bentrokDengan = if (ajakan.menungguJawabanku) {
                acara.firstOrNull { it.bertabrakan(ajakan.waktu) }?.judul
            } else {
                null
            },
        )

        fun masihBisa(waktu: Rentang, sekarang: Instant) = waktu.selesai.minus(LANGKAH).isAfter(sekarang)

        /** The user first. Sharing is two-way: without it the others' hours stay hidden. */
        fun orang(grup: Grup, sibukku: List<Rentang>, pekan: List<LocalDate>, zona: ZoneId): List<Orang> {
            fun perHari(terisi: List<Rentang>) = pekan.associateWith { blokSibuk(terisi, it, zona) }
            val aku = Orang("Kamu", "KM", aku = true, sibuk = perHari(sibukku))
            return listOf(aku) + grup.anggota.map { anggota ->
                val sibuk = anggota.sibuk?.takeIf { grup.berbagi }
                Orang(anggota.nama, anggota.inisial, aku = false, sibuk = sibuk?.let(::perHari))
            }
        }
    }
}
