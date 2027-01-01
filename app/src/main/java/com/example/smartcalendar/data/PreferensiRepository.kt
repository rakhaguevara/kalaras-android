package com.example.smartcalendar.data

import android.content.Context
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import java.io.IOException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

/** [PERANGKAT] follows the dark mode setting of the phone. */
enum class Tema { PERANGKAT, TERANG, GELAP }

/** Where the user is in the entry flow, plus the settings kept on this phone. */
data class Sesi(
    val onboardingSelesai: Boolean,
    val sudahMasuk: Boolean,
    val pengingatAktif: Boolean = false,
    val petTampil: Boolean = true,
    val tema: Tema = Tema.PERANGKAT,
    /** Blank until the user fills them in. */
    val nama: String = "",
    val prodi: String = "",
)

/** Small app-level flags that survive a restart. */
interface PreferensiRepository {
    val sesi: Flow<Sesi>

    suspend fun selesaikanOnboarding()

    // shortcut: a flag set after an account or demo entry; read FirebaseAuth.currentUser once data is synced,
    // so a revoked account is signed out too.
    suspend fun masuk()

    suspend fun aturPengingat(aktif: Boolean)

    suspend fun aturPet(tampil: Boolean)

    suspend fun aturTema(tema: Tema)

    suspend fun simpanIdentitas(nama: String, prodi: String)

    /** Task ids already notified, so each task is reminded once. */
    suspend fun sudahDiingatkan(): Set<String>

    suspend fun tandaiDiingatkan(tugasId: Set<String>)

    /** Back to onboarding. */
    suspend fun keluar()
}

private val Context.preferensi by preferencesDataStore("preferensi")
private val ONBOARDING_SELESAI = booleanPreferencesKey("onboarding_selesai")
private val SUDAH_MASUK = booleanPreferencesKey("sudah_masuk")
private val PENGINGAT_AKTIF = booleanPreferencesKey("pengingat_aktif")
private val PET_TAMPIL = booleanPreferencesKey("pet_tampil")
private val TEMA = stringPreferencesKey("tema")
private val NAMA = stringPreferencesKey("nama")
private val PRODI = stringPreferencesKey("prodi")
private val SUDAH_DIINGATKAN = stringSetPreferencesKey("sudah_diingatkan")

class PreferensiDataStore(private val context: Context) : PreferensiRepository {
    // An unreadable file counts as a first launch instead of crashing the app.
    override val sesi: Flow<Sesi> = context.preferensi.data
        .catch { if (it is IOException) emit(emptyPreferences()) else throw it }
        .map {
            Sesi(
                onboardingSelesai = it[ONBOARDING_SELESAI] ?: false,
                sudahMasuk = it[SUDAH_MASUK] ?: false,
                pengingatAktif = it[PENGINGAT_AKTIF] ?: false,
                petTampil = it[PET_TAMPIL] ?: true,
                tema = Tema.entries.find { tema -> tema.name == it[TEMA] } ?: Tema.PERANGKAT,
                nama = it[NAMA].orEmpty(),
                prodi = it[PRODI].orEmpty(),
            )
        }

    override suspend fun selesaikanOnboarding() = simpan { it[ONBOARDING_SELESAI] = true }

    override suspend fun masuk() = simpan { it[SUDAH_MASUK] = true }

    override suspend fun aturPengingat(aktif: Boolean) = simpan { it[PENGINGAT_AKTIF] = aktif }

    override suspend fun aturPet(tampil: Boolean) = simpan { it[PET_TAMPIL] = tampil }

    override suspend fun aturTema(tema: Tema) = simpan { it[TEMA] = tema.name }

    override suspend fun simpanIdentitas(nama: String, prodi: String) = simpan {
        it[NAMA] = nama
        it[PRODI] = prodi
    }

    override suspend fun sudahDiingatkan(): Set<String> =
        context.preferensi.data.first()[SUDAH_DIINGATKAN].orEmpty()

    override suspend fun tandaiDiingatkan(tugasId: Set<String>) = simpan {
        it[SUDAH_DIINGATKAN] = it[SUDAH_DIINGATKAN].orEmpty() + tugasId
    }

    // Nothing of this user may stay behind for the next one on the same phone.
    override suspend fun keluar() = simpan { it.clear() }

    private suspend fun simpan(ubah: (MutablePreferences) -> Unit) {
        try {
            context.preferensi.edit { ubah(it) }
        } catch (_: IOException) {
            // Nothing changes on screen, so the button can simply be pressed again.
        }
    }
}
