package com.example.smartcalendar.ui.tambah

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.smartcalendar.data.Jam
import com.example.smartcalendar.data.RepositoriKalaras
import com.example.smartcalendar.data.ai.DrafEkstraksi
import com.example.smartcalendar.data.ai.LayananAi
import com.example.smartcalendar.data.ai.pilihPenjelasan
import com.example.smartcalendar.data.ai.validasiExtractEvent
import com.example.smartcalendar.engine.Acara
import com.example.smartcalendar.engine.AturanUlang
import com.example.smartcalendar.engine.HasilSimulasi
import com.example.smartcalendar.engine.KategoriAcara
import com.example.smartcalendar.engine.Penjelasan
import com.example.smartcalendar.engine.SlotAlternatif
import com.example.smartcalendar.engine.StatusAcara
import com.example.smartcalendar.engine.simulasi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.DayOfWeek
import java.time.Duration
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId

enum class Tahap { TULIS, MEMBACA, PERIKSA, MENGHITUNG, KEPUTUSAN }

/** One extracted (or manual) event the user checks before simulation. */
data class FormDraf(
    val id: String,
    val judul: String = "",
    val kategori: KategoriAcara? = null,
    val hari: Set<DayOfWeek> = emptySet(),
    val ulang: Boolean = false,
    val jamMulai: LocalTime? = null,
    val jamSelesai: LocalTime? = null,
    val lokasi: String = "",
    /** Fields the AI marked unclear; cleared one by one as the user touches them. */
    val perluCek: Set<String> = emptySet(),
    val keyakinan: Double? = null,
    val catatan: String? = null,
) {
    val lengkap: Boolean
        get() = judul.isNotBlank() && kategori != null && hari.isNotEmpty() &&
            jamMulai != null && jamSelesai != null && jamMulai != jamSelesai
}

enum class Koreksi { TERLALU_KETAT, TERLALU_LONGGAR }

data class TambahUi(
    val tahap: Tahap = Tahap.TULIS,
    val teks: String = "",
    val contoh: List<String> = emptyList(),
    val modeDemo: Boolean = true,
    /** True when the forms came from the AI; false for the manual fallback. */
    val dariAi: Boolean = false,
    val pesanAi: String? = null,
    val form: List<FormDraf> = emptyList(),
    val draf: List<Acara> = emptyList(),
    val hasil: HasilSimulasi? = null,
    val penjelasan: Penjelasan? = null,
    /** Explanations in demo mode are template text, not AI text. */
    val penjelasanDariAi: Boolean = false,
    val slotDipakai: Boolean = false,
    val koreksi: Koreksi? = null,
    val selesai: String? = null,
    val zona: ZoneId,
    val hariIni: LocalDate,
)

class TambahViewModel(
    private val drafId: String?,
    private val repo: RepositoriKalaras,
    private val ai: LayananAi,
    private val jam: Jam,
) : ViewModel() {
    private val _ui = MutableStateFlow(
        TambahUi(
            contoh = repo.keadaan.value.contohKalimat,
            modeDemo = ai.modeDemo,
            zona = jam.zona,
            hariIni = jam.hariIni(),
        ),
    )
    val ui: StateFlow<TambahUi> = _ui.asStateFlow()

    init {
        // Opened from a draft on the calendar: go straight to its impact.
        drafId?.let { id ->
            repo.keadaan.value.kalender.acara.firstOrNull { it.id == id }?.let { hitung(listOf(it)) }
        }
    }

    fun ubahTeks(teks: String) = _ui.update { it.copy(teks = teks) }

    fun ekstrak() {
        val teks = _ui.value.teks.trim()
        if (teks.isEmpty()) return
        _ui.update { it.copy(tahap = Tahap.MEMBACA) }
        viewModelScope.launch {
            val respons = ai.ekstrakAcara(teks)
            val hasil = respons?.let(::validasiExtractEvent).orEmpty()
            _ui.update { u ->
                if (hasil.isEmpty()) {
                    u.copy(
                        tahap = Tahap.PERIKSA,
                        dariAi = false,
                        pesanAi = if (u.modeDemo) {
                            "Di mode demo, AI hanya mengenali contoh kalimat. Isi kegiatannya di bawah."
                        } else {
                            "AI belum bisa membaca kalimat itu. Isi kegiatannya di bawah."
                        },
                        form = listOf(FormDraf(id = repo.idBaru("draf"), judul = teks.take(60))),
                    )
                } else {
                    u.copy(
                        tahap = Tahap.PERIKSA,
                        dariAi = true,
                        pesanAi = null,
                        form = hasil.map { keForm(it) },
                    )
                }
            }
        }
    }

    fun isiManual() = _ui.update {
        it.copy(tahap = Tahap.PERIKSA, dariAi = false, pesanAi = null, form = listOf(FormDraf(id = repo.idBaru("draf"))))
    }

    fun ubahForm(id: String, bidang: String, ubah: (FormDraf) -> FormDraf) = _ui.update { u ->
        u.copy(form = u.form.map { if (it.id == id) ubah(it).copy(perluCek = it.perluCek - bidang) else it })
    }

    fun kembaliKeTulis() = _ui.update { it.copy(tahap = Tahap.TULIS, form = emptyList(), hasil = null) }

    fun kembaliKePeriksa() = _ui.update {
        it.copy(tahap = if (it.form.isEmpty()) Tahap.TULIS else Tahap.PERIKSA, hasil = null, slotDipakai = false, koreksi = null)
    }

    fun hitungDampak() {
        val u = _ui.value
        if (u.form.isEmpty() || !u.form.all { it.lengkap }) return
        hitung(u.form.flatMap { keAcara(it) })
    }

    private fun hitung(draf: List<Acara>) {
        _ui.update { it.copy(tahap = Tahap.MENGHITUNG, draf = draf) }
        viewModelScope.launch {
            val k = repo.keadaan.value
            val hasil = withContext(Dispatchers.Default) { simulasi(k.kalender, draf, k.profil, jam.sekarang()) }
            // explain-result is not called in demo mode; pilihPenjelasan falls back to the template.
            val penjelasan = pilihPenjelasan(null, hasil, k.profil.zona)
            _ui.update {
                it.copy(tahap = Tahap.KEPUTUSAN, draf = draf, hasil = hasil, penjelasan = penjelasan, penjelasanDariAi = false)
            }
        }
    }

    /** Moves the problematic occurrence to [slot] and recomputes, so the user sees the new decision. */
    fun pakaiSlot(slot: SlotAlternatif) {
        val baru = geserKeSlot(_ui.value.draf, slot, jam.zona)
        _ui.update { it.copy(slotDipakai = true) }
        hitung(baru)
    }

    fun koreksi(k: Koreksi) = _ui.update { it.copy(koreksi = k) }

    fun simpan(aktif: Boolean) {
        val status = if (aktif) StatusAcara.AKTIF else StatusAcara.DRAF
        repo.simpanAcara(_ui.value.draf.map { it.copy(status = status) })
        _ui.update { it.copy(selesai = if (aktif) "Kegiatan masuk kalender." else "Draf disimpan. Belum dihitung di kalender.") }
    }

    private fun keForm(d: DrafEkstraksi): FormDraf {
        val z = jam.zona
        val mulai = d.mulai?.atZone(z)
        val hari = d.aturanUlang?.hari ?: setOfNotNull(mulai?.dayOfWeek)
        return FormDraf(
            id = repo.idBaru("draf"),
            judul = d.judul.orEmpty(),
            kategori = d.kategori,
            hari = hari,
            ulang = d.aturanUlang != null,
            jamMulai = mulai?.toLocalTime(),
            jamSelesai = d.selesai?.atZone(z)?.toLocalTime(),
            lokasi = d.lokasi.orEmpty(),
            perluCek = d.perluKonfirmasi.map { if (it == "mulai" || it == "selesai") "jam" else it }.toSet() +
                (if (hari.isEmpty()) setOf("hari") else emptySet()),
            keyakinan = d.keyakinan,
            catatan = d.catatan,
        )
    }

    /**
     * Each chosen weekday lands on its next date from today. A weekly event is one acara starting on
     * the earliest of those dates; otherwise every day becomes its own one-off acara. Always drafts.
     */
    private fun keAcara(f: FormDraf): List<Acara> {
        val z = jam.zona
        val hariIni = jam.hariIni()
        val tanggal = f.hari.associateWith { d -> (0L..6L).map { hariIni.plusDays(it) }.first { it.dayOfWeek == d } }
        fun buat(id: String, tgl: LocalDate, ulang: AturanUlang?): Acara {
            val mulai = tgl.atTime(f.jamMulai!!).atZone(z).toInstant()
            var selesai = tgl.atTime(f.jamSelesai!!).atZone(z).toInstant()
            if (!selesai.isAfter(mulai)) selesai = selesai.plus(Duration.ofDays(1))
            return Acara(id, f.judul.trim(), f.kategori!!, mulai, selesai, f.lokasi.trim().ifEmpty { null }, StatusAcara.DRAF, ulang)
        }
        return if (f.ulang) {
            listOf(buat(f.id, tanggal.values.min(), AturanUlang(f.hari)))
        } else {
            tanggal.entries.sortedBy { it.value }.mapIndexed { i, (_, tgl) -> buat(if (i == 0) f.id else "${f.id}-$i", tgl, null) }
        }
    }
}

/**
 * Applies an alternative slot to the drafts. For a weekly draft only the problematic weekday moves:
 * that day leaves the original rule and becomes its own weekly acara at the slot's day and time.
 */
internal fun geserKeSlot(draf: List<Acara>, slot: SlotAlternatif, zona: ZoneId): List<Acara> {
    val idInduk = slot.idKejadian.substringBefore(Acara.PEMISAH_KEJADIAN)
    val asli = draf.firstOrNull { it.id == idInduk } ?: return draf
    val aturan = asli.aturanUlang
        ?: return draf.map { if (it.id == idInduk) it.copy(mulai = slot.mulai, selesai = slot.selesai) else it }

    val hariLama = LocalDate.parse(slot.idKejadian.substringAfter(Acara.PEMISAH_KEJADIAN)).dayOfWeek
    val hariBaru = slot.mulai.atZone(zona).dayOfWeek
    val sisa = aturan.hari - hariLama
    val pindahan = asli.copy(
        id = if (sisa.isEmpty()) asli.id else "${asli.id}-${hariBaru.name.lowercase()}",
        mulai = slot.mulai,
        selesai = slot.selesai,
        aturanUlang = AturanUlang(setOf(hariBaru), aturan.sampai),
    )
    if (sisa.isEmpty()) return draf.map { if (it.id == idInduk) pindahan else it }
    return draf.map { if (it.id == idInduk) it.copy(aturanUlang = aturan.copy(hari = sisa)) else it } + pindahan
}
