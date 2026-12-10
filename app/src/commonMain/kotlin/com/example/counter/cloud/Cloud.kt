package com.example.counter.cloud


import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.ui.Modifier
import com.example.counter.tasks.DhikrTask

/**
 * Gruplar, hesap ve duyurular (Firebase). Android'de çalışır; iPhone'un ilk sürümünde
 * kapalıdır ([available] false) ve ekranları hiç gösterilmez.
 */
expect object Cloud {
    /** Bu platformda gruplar/hesap var mı. */
    val available: Boolean

    /** Gruplar sekmesi bu platformda hazır mı (giriş/duyuru hazır olsa bile gruplar sonra gelebilir). */
    val groupsAvailable: Boolean

    // Hesap
    val choiceDone: MutableState<Boolean>
    val showLogin: MutableState<Boolean>
    val isGuest: MutableState<Boolean>
    val accountLabel: MutableState<String?>
    suspend fun signOut()
    fun onAccountDeleted()

    // Kullanıcı
    fun userName(): String?
    fun userEmail(): String?
    suspend fun renameUser(name: String)
    suspend fun deleteAccount()

    /** Grup adı (görev kartında rozet olarak gösterilir). */
    fun groupName(groupId: String): String?

    /** Grup görevinde sayaç ilerlemesini gruba bildirir. */
    fun onLocalProgress(groupId: String, groupTaskId: String?, delta: Int, completedPeriod: Int?)

    /** Bekleyen sayıları hemen gönder (uygulama arka plana alınınca). */
    fun flushAll()

    // Geri bildirim
    suspend fun sendFeedback(type: String, text: String, name: String?, appVersion: String, email: String?)

    // Duyurular
    val inboxOpen: MutableState<Boolean>
    val unreadCount: Int
}

/** Giriş ekranı (sadece [Cloud.available] iken çağrılır). */
@Composable
expect fun LoginGate(fromMenu: Boolean, onClose: () -> Unit)

/** Gruplar sekmesi. */
@Composable
expect fun GroupsPage(
    modifier: Modifier,
    onOpenMenu: () -> Unit,
    incomingCode: String?,
    onIncomingHandled: () -> Unit,
    onStartTask: (DhikrTask) -> Unit
)

/** Duyurular penceresi. */
@Composable
expect fun InboxSheet(onClose: () -> Unit)
