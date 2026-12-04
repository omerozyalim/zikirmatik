package com.example.counter.group

import android.content.Context
import androidx.compose.runtime.mutableStateOf
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import com.example.counter.R
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.AuthCredential
import com.google.firebase.auth.EmailAuthProvider
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import com.google.firebase.auth.GoogleAuthProvider
import kotlinx.coroutines.tasks.await

/**
 * Hesap: misafir (anonim), Google ya da e-posta.
 * Misafir sonradan hesap eklerse aynı kullanıcıya bağlanır (linkWithCredential): grupları, sayıları kaybolmaz.
 * Hesaplı kullanıcının grup listesi users/{uid} belgesinde de tutulur; telefon değişince geri gelir.
 */
object AuthRepository {
    private const val PREFS = "auth_prefs"
    private const val KEY_CHOICE_DONE = "choice_done"

    private val auth by lazy { FirebaseAuth.getInstance() }

    /** Giriş ekranı geçildi mi (misafir ya da hesapla). */
    val choiceDone = mutableStateOf(true)
    /** Menüden "Hesap ekle" ile giriş ekranı açıldı. */
    val showLogin = mutableStateOf(false)
    val isGuest = mutableStateOf(true)
    val accountLabel = mutableStateOf<String?>(null)

    sealed interface Result {
        data object Success : Result
        data object Cancelled : Result
        /** Bu hesap başka bir kullanıcıya ait: onay alınıp o hesaba geçilir. */
        data class Collision(val credential: AuthCredential) : Result
        data class Error(val message: Int) : Result
    }

    fun init(context: Context) {
        choiceDone.value = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getBoolean(KEY_CHOICE_DONE, false)
        refresh()
    }

    fun refresh() {
        val u = auth.currentUser
        isGuest.value = u == null || u.isAnonymous
        accountLabel.value = u?.takeIf { !it.isAnonymous }?.let { it.email ?: it.displayName }
    }

    private fun setChoiceDone(context: Context, done: Boolean) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putBoolean(KEY_CHOICE_DONE, done).apply()
        choiceDone.value = done
        if (done) showLogin.value = false
    }

    /** Hiç bilgi vermeden devam: anonim hesap (zaten varsa o kalır). */
    suspend fun continueAsGuest(context: Context) {
        runCatching { GroupRepository.ensureSignedIn() }
        setChoiceDone(context, true)
        refresh()
    }

    // ---- Google ----
    suspend fun signInWithGoogle(activityContext: Context): Result {
        val credential = try {
            val option = GetSignInWithGoogleOption.Builder(activityContext.getString(R.string.google_web_client_id)).build()
            val request = GetCredentialRequest.Builder().addCredentialOption(option).build()
            val response = CredentialManager.create(activityContext).getCredential(activityContext, request)
            val c = response.credential
            if (c is CustomCredential && c.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                GoogleAuthProvider.getCredential(GoogleIdTokenCredential.createFrom(c.data).idToken, null)
            } else return Result.Error(R.string.login_error)
        } catch (e: GetCredentialCancellationException) {
            return Result.Cancelled
        } catch (e: Exception) {
            return mapError(e)
        }
        return linkOrSignIn(activityContext, credential)
    }

    // ---- E-posta ----
    /** Yeni hesap: misafir hesabı bu e-postaya bağlanır. */
    suspend fun registerWithEmail(context: Context, email: String, password: String): Result =
        linkOrSignIn(context, EmailAuthProvider.getCredential(email.trim(), password))

    /** Var olan hesaba giriş. Misafirken gruba katıldıysa önce onay istenir. */
    suspend fun signInWithEmail(context: Context, email: String, password: String): Result {
        val cred = EmailAuthProvider.getCredential(email.trim(), password)
        val u = auth.currentUser
        if (u != null && u.isAnonymous && GroupRepository.joinedIds.isNotEmpty()) return Result.Collision(cred)
        return switchTo(context, cred)
    }

    suspend fun sendPasswordReset(email: String): Result = try {
        auth.sendPasswordResetEmail(email.trim()).await()
        Result.Success
    } catch (e: Exception) {
        mapError(e)
    }

    // ---- Ortak ----
    private suspend fun linkOrSignIn(context: Context, cred: AuthCredential): Result {
        val u = auth.currentUser
        return try {
            if (u != null && u.isAnonymous) u.linkWithCredential(cred).await()
            else auth.signInWithCredential(cred).await()
            afterSignIn(context)
            Result.Success
        } catch (e: FirebaseAuthUserCollisionException) {
            if (e.errorCode == "ERROR_EMAIL_ALREADY_IN_USE" && cred.provider == EmailAuthProvider.PROVIDER_ID) {
                Result.Error(R.string.login_email_in_use)
            } else {
                Result.Collision(e.updatedCredential ?: cred)
            }
        } catch (e: Exception) {
            mapError(e)
        }
    }

    /** Başka bir hesaba geçer: bu telefondaki misafir grupları kaldırılır, hesabın grupları gelir. */
    suspend fun switchTo(context: Context, cred: AuthCredential): Result = try {
        auth.signInWithCredential(cred).await()
        GroupRepository.clearLocalGroups()
        afterSignIn(context)
        Result.Success
    } catch (e: Exception) {
        mapError(e)
    }

    private suspend fun afterSignIn(context: Context) {
        refresh()
        // Google'daki ilk adı, isim boşsa kullan (sadece ad, soyad değil)
        if (GroupRepository.userName(context).isNullOrBlank()) {
            auth.currentUser?.displayName?.trim()?.split(" ")?.firstOrNull()?.takeIf { it.isNotBlank() }
                ?.let { GroupRepository.setUserName(context, it.take(30)) }
        }
        runCatching { GroupRepository.onAccountReady(context) }
        setChoiceDone(context, true)
    }

    /** Çıkış: bu telefondaki grup bilgileri kaldırılır; tekrar giriş yapınca geri gelir. */
    suspend fun signOut(context: Context) {
        GroupRepository.clearLocalGroups()
        auth.signOut()
        runCatching { CredentialManager.create(context).clearCredentialState(ClearCredentialStateRequest()) }
        refresh()
        setChoiceDone(context, false)
    }

    /** Hesap silinince giriş ekranı tekrar gelir. */
    fun onAccountDeleted(context: Context) {
        refresh()
        setChoiceDone(context, false)
    }

    private fun mapError(e: Exception): Result = Result.Error(
        when (e) {
            is FirebaseNetworkException -> R.string.network_error
            is FirebaseAuthWeakPasswordException -> R.string.login_weak_password
            is FirebaseAuthInvalidCredentialsException, is FirebaseAuthInvalidUserException -> R.string.login_wrong_password
            else -> R.string.login_error
        }
    )
}
