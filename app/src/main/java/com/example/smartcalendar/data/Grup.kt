package com.example.smartcalendar.data

import com.example.smartcalendar.engine.Acara
import com.example.smartcalendar.engine.KategoriAcara
import com.example.smartcalendar.engine.Rentang

/** A friend as the group shows them: a name and busy hours, never a title, a place, or a score. */
data class Anggota(
    val nama: String,
    val inisial: String,
    /** Null while this person does not share busy hours. */
    val sibuk: List<Rentang>?,
)

enum class JawabanAjakan { BISA, BENTROK }

data class Ajakan(
    val id: String,
    val judul: String,
    /** Name of the sender; null when the user sent it. */
    val pengirim: String?,
    val waktu: Rentang,
    /** Answers so far, the user's own included. */
    val bisa: Int,
    val bentrok: Int = 0,
    val jawabanku: JawabanAjakan? = null,
    /** Times the user offered after answering [JawabanAjakan.BENTROK]; only the matcher reads them. */
    val waktuKosongku: List<Rentang> = emptyList(),
    /** Someone cannot come, so another time is needed. */
    val mencariWaktu: Boolean = false,
) {
    val menungguJawabanku: Boolean get() = pengirim != null && jawabanku == null

    /** An answer, or a new time for the user's own invitation. */
    val perluAku: Boolean get() = menungguJawabanku || (pengirim == null && mencariWaktu)

    /** What the user's own calendar holds for this invitation; null while the user is not coming. */
    val acaraku: Acara?
        get() {
            val ikut = if (pengirim == null) !mencariWaktu else jawabanku == JawabanAjakan.BISA
            if (!ikut) return null
            return Acara(idAcara, judul, KategoriAcara.ORGANISASI, waktu.mulai, waktu.selesai)
        }

    val idAcara: String get() = "acara-$id"
}

data class Grup(
    val id: String,
    val nama: String,
    /** Two-way: while this is off the user does not see the others' busy hours either. */
    val berbagi: Boolean,
    /** Everyone except the user. */
    val anggota: List<Anggota>,
    val ajakan: List<Ajakan> = emptyList(),
) {
    val jumlahOrang: Int get() = anggota.size + 1
}
