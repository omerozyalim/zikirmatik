package com.example.counter.cloud

import androidx.compose.runtime.mutableStateOf
import com.example.counter.group.GroupRepository
import com.example.counter.platform.Prefs
import com.example.counter.res.Res
import com.example.counter.res.login_email_in_use
import com.example.counter.res.login_error
import com.example.counter.res.login_weak_password
import com.example.counter.res.login_wrong_password
import com.example.counter.res.network_error
import kotlinx.coroutines.suspendCancellableCoroutine
import org.jetbrains.compose.resources.StringResource
import kotlin.coroutines.resume

/**
 * iPhone için hesap: misafir (anonim), Apple ya da e-posta (işi Swift köprüsü yapar).
 * Misafir sonradan hesap eklerse aynı kullanıcıya bağlanır (link): grupları, sayıları kaybolmaz.
 */
object IosAuth {
    private const val PREFS = "auth_prefs"
    private const val KEY_CHOICE_DONE = "choice_done"

    val choiceDone = mutableStateOf(Prefs.getBoolean(PREFS, KEY_CHOICE_DONE, false))
    val showLogin = mutableStateOf(false)
    val isGuest = mutableStateOf(true)
    val accountLabel = mutableStateOf<String?>(null)

    sealed interface Result {
        data object Success : Result
        data object Cancelled : Result
        /** Bu hesap başka bir kullanıcıya ait: onay alınıp o hesaba geçilir. */
        data object Collision : Result
        class Error(val message: StringResource) : Result
    }

    /** Hesap silerken Apple ile yeniden doğrulamadan gelen bilgi (FbAuth.deleteUser kullanır). */
    var pendingApple: AppleIdentity? = null

    /** Hesap silmeden önce: Apple hesabıysa Apple ile yeniden doğrulat. false = vazgeçildi/başarısız. */
    suspend fun prepareDelete(): Boolean {
        if (IosBridge.impl?.authIsApple() != true) return true
        return when (val o = appleSignIn()) {
            is AppleOutcome.Ok -> { pendingApple = o.identity; true }
            else -> false
        }
    }

    fun refresh() {
        val b = IosBridge.impl
        val anon = b?.authIsAnonymous() ?: true
        val signedIn = b?.authUid() != null
        isGuest.value = !signedIn || anon
        accountLabel.value = if (signedIn && !anon) (b?.authEmail() ?: b?.authDisplayName()) else null
    }

    fun userEmail(): String? = IosBridge.impl?.takeIf { it.authUid() != null && !it.authIsAnonymous() }?.authEmail()

    private fun setChoiceDone(done: Boolean) {
        Prefs.putBoolean(PREFS, KEY_CHOICE_DONE, done)
        choiceDone.value = done
        if (done) showLogin.value = false
    }

    /** Hiç bilgi vermeden devam: anonim hesap (zaten varsa o kalır). */
    suspend fun continueAsGuest() {
        runCatching { FbAuth.ensureSignedIn() }
        setChoiceDone(true)
        refresh()
    }

    private suspend fun call(block: (completion: (String?) -> Unit) -> Unit): String? =
        suspendCancellableCoroutine { cont -> block { err -> if (cont.isActive) cont.resume(err) } }

    // ---- Apple ----
    /** [forceSwitch]: misafir hesabı bağlamak yerine Apple hesabına geç (çakışma onayından sonra). */
    suspend fun signInWithApple(forceSwitch: Boolean = false): Result {
        val id = when (val o = appleSignIn()) {
            is AppleOutcome.Ok -> o.identity
            AppleOutcome.Cancelled -> return Result.Cancelled
            is AppleOutcome.Failed -> return Result.Error(Res.string.login_error)
        }
        val link = FbAuth.uid != null && FbAuth.isAnonymous && !forceSwitch
        val err = call { bridge().authApple(id.idToken, id.rawNonce, link, it) }
        if (err != null) return if (codeOf(err) == "17025") Result.Collision else mapError(err)
        afterSignIn(id.givenName)
        return Result.Success
    }

    // ---- E-posta ----
    /** Yeni hesap: misafir hesabı bu e-postaya bağlanır. */
    suspend fun registerWithEmail(email: String, password: String): Result {
        val link = FbAuth.uid != null && FbAuth.isAnonymous
        val err = call { bridge().authEmailRegister(email.trim(), password, link, it) }
        if (err != null) return if (codeOf(err) == "17007") Result.Error(Res.string.login_email_in_use) else mapError(err)
        afterSignIn(null)
        return Result.Success
    }

    suspend fun signInWithEmail(email: String, password: String): Result {
        val err = call { bridge().authEmailSignIn(email.trim(), password, it) }
        if (err != null) return mapError(err)
        GroupRepository.clearLocalGroups()
        afterSignIn(null)
        return Result.Success
    }

    suspend fun sendPasswordReset(email: String): Result {
        val err = call { bridge().authPasswordReset(email.trim(), it) }
        return if (err == null) Result.Success else mapError(err)
    }

    // ---- Ortak ----
    private suspend fun afterSignIn(givenName: String?) {
        refresh()
        if (GroupRepository.userName().isNullOrBlank()) {
            val n = givenName?.trim()?.takeIf { it.isNotBlank() }
                ?: IosBridge.impl?.authDisplayName()?.trim()?.split(" ")?.firstOrNull()?.takeIf { it.isNotBlank() }
            if (n != null) GroupRepository.setUserName(n.take(30))
        }
        runCatching { GroupRepository.onAccountReady() }
        setChoiceDone(true)
    }

    /** Çıkış: bu telefondaki grup bilgileri kaldırılır; tekrar giriş yapınca geri gelir. */
    suspend fun signOut() {
        GroupRepository.clearLocalGroups()
        runCatching { IosBridge.impl?.authSignOut() }
        refresh()
        setChoiceDone(false)
    }

    fun onAccountDeleted() {
        refresh()
        setChoiceDone(false)
    }

    private fun codeOf(err: String) = err.substringBefore('|')

    private fun mapError(err: String): Result.Error = Result.Error(
        when (codeOf(err)) {
            "17020" -> Res.string.network_error
            "17026" -> Res.string.login_weak_password
            "17009", "17011", "17004", "17008" -> Res.string.login_wrong_password
            else -> Res.string.login_error
        }
    )
}
