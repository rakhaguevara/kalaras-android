package com.example.smartcalendar.data

import android.content.Context
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import java.io.IOException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

/** Where the user is in the entry flow. */
data class Sesi(val onboardingSelesai: Boolean, val sudahMasuk: Boolean, val pengingatAktif: Boolean = false)

/** Small app-level flags that survive a restart. */
interface PreferensiRepository {
    val sesi: Flow<Sesi>

    suspend fun selesaikanOnboarding()

    // shortcut: a flag set after an account or demo entry; read FirebaseAuth.currentUser once data is synced,
    // so a revoked account is signed out too.
    suspend fun masuk()

    suspend fun aturPengingat(aktif: Boolean)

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
private val SUDAH_DIINGATKAN = stringSetPreferencesKey("sudah_diingatkan")

class PreferensiDataStore(private val context: Context) : PreferensiRepository {
    // An unreadable file counts as a first launch instead of crashing the app.
    override val sesi: Flow<Sesi> = context.preferensi.data
        .catch { if (it is IOException) emit(emptyPreferences()) else throw it }
        .map {
            Sesi(it[ONBOARDING_SELESAI] ?: false, it[SUDAH_MASUK] ?: false, it[PENGINGAT_AKTIF] ?: false)
        }

    override suspend fun selesaikanOnboarding() = simpan { it[ONBOARDING_SELESAI] = true }

    override suspend fun masuk() = simpan { it[SUDAH_MASUK] = true }

    override suspend fun aturPengingat(aktif: Boolean) = simpan { it[PENGINGAT_AKTIF] = aktif }

    override suspend fun sudahDiingatkan(): Set<String> =
        context.preferensi.data.first()[SUDAH_DIINGATKAN].orEmpty()

    override suspend fun tandaiDiingatkan(tugasId: Set<String>) = simpan {
        it[SUDAH_DIINGATKAN] = it[SUDAH_DIINGATKAN].orEmpty() + tugasId
    }

    override suspend fun keluar() = simpan {
        it[ONBOARDING_SELESAI] = false
        it[SUDAH_MASUK] = false
        it[PENGINGAT_AKTIF] = false
        it.remove(SUDAH_DIINGATKAN)
    }

    private suspend fun simpan(ubah: (MutablePreferences) -> Unit) {
        try {
            context.preferensi.edit { ubah(it) }
        } catch (_: IOException) {
            // Nothing changes on screen, so the button can simply be pressed again.
        }
    }
}
