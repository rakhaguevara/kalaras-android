package com.example.smartcalendar.data

import android.util.Log
import com.google.firebase.FirebaseException
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.FirebaseTooManyRequestsException
import com.google.firebase.auth.AuthCredential
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthRecentLoginRequiredException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import com.google.firebase.auth.PhoneAuthProvider
import kotlinx.coroutines.tasks.await

/** Firebase accounts. Every suspending call returns null on success, else a message for the user. */
interface AkunRepository {
    suspend fun masuk(email: String, sandi: String): String?

    suspend fun daftar(email: String, sandi: String): String?

    suspend fun kirimAturUlang(email: String): String?

    /** Google, or a phone number Android verified by itself. */
    suspend fun masukKredensial(kredensial: AuthCredential): String?

    /** The six digits typed from the SMS. */
    suspend fun masukKode(idVerifikasi: String, kode: String): String?

    fun keluar()

    /** Deletes the Firebase account. Demo mode has none, which counts as success. */
    suspend fun hapusAkun(): String?
}

class AkunFirebase(private val auth: FirebaseAuth) : AkunRepository {
    override suspend fun masuk(email: String, sandi: String) = coba {
        auth.signInWithEmailAndPassword(email, sandi).await()
    }

    override suspend fun daftar(email: String, sandi: String) = coba {
        auth.createUserWithEmailAndPassword(email, sandi).await()
    }

    override suspend fun kirimAturUlang(email: String) = coba { auth.sendPasswordResetEmail(email).await() }

    override suspend fun masukKredensial(kredensial: AuthCredential) = coba(salah = "Akun itu belum bisa dipakai.") {
        auth.signInWithCredential(kredensial).await()
    }

    override suspend fun masukKode(idVerifikasi: String, kode: String) =
        coba(salah = "Kode salah atau sudah kedaluwarsa.") {
            auth.signInWithCredential(PhoneAuthProvider.getCredential(idVerifikasi, kode)).await()
        }

    override fun keluar() = auth.signOut()

    override suspend fun hapusAkun() = coba { auth.currentUser?.delete()?.await() }

    private suspend fun coba(
        salah: String = "Email atau kata sandi salah.",
        aksi: suspend () -> Unit,
    ): String? = try {
        aksi()
        null
    } catch (galat: FirebaseException) {
        // The class name is enough to debug, and it carries no email or password.
        Log.w("Akun", galat.javaClass.simpleName)
        pesan(galat, salah)
    }

    private fun pesan(galat: FirebaseException, salah: String): String = when (galat) {
        // Firebase refuses to delete an account whose last login is too old.
        is FirebaseAuthRecentLoginRequiredException -> "Keluar dulu, masuk lagi, lalu ulangi hapus akun."

        // Checked first: it is a subclass of the invalid credentials exception.
        is FirebaseAuthWeakPasswordException -> "Kata sandi terlalu lemah."

        is FirebaseAuthInvalidCredentialsException, is FirebaseAuthInvalidUserException -> salah

        is FirebaseAuthUserCollisionException -> "Email ini sudah terdaftar. Coba masuk."
        is FirebaseNetworkException -> "Tidak ada koneksi internet."
        is FirebaseTooManyRequestsException -> "Terlalu banyak percobaan. Coba lagi nanti."
        else -> "Belum berhasil. Coba lagi."
    }
}
