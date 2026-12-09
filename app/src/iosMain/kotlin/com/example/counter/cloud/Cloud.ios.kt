package com.example.counter.cloud

import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import com.example.counter.tasks.DhikrTask

/**
 * iPhone'un ilk sürümünde gruplar, hesapla giriş ve duyurular yok.
 * Uygulama misafir olarak açılır; bu işlevlerin hiçbiri çağrılmaz.
 */
actual object Cloud {
    actual val available: Boolean = false

    actual val choiceDone: MutableState<Boolean> = mutableStateOf(true)
    actual val showLogin: MutableState<Boolean> = mutableStateOf(false)
    actual val isGuest: MutableState<Boolean> = mutableStateOf(true)
    actual val accountLabel: MutableState<String?> = mutableStateOf(null)
    actual suspend fun signOut() {}
    actual fun onAccountDeleted() {}

    actual fun userName(): String? = null
    actual fun userEmail(): String? = null
    actual suspend fun renameUser(name: String) {}
    actual suspend fun deleteAccount() {}

    actual fun groupName(groupId: String): String? = null
    actual fun onLocalProgress(groupId: String, groupTaskId: String?, delta: Int, completedPeriod: Int?) {}
    actual fun flushAll() {}

    actual suspend fun sendFeedback(
        type: String, text: String, name: String?, appVersion: String, email: String?
    ) {}

    actual val inboxOpen: MutableState<Boolean> = mutableStateOf(false)
    actual val unreadCount: Int = 0
}

@Composable
actual fun LoginGate(fromMenu: Boolean, onClose: () -> Unit) {}

@Composable
actual fun GroupsPage(
    modifier: Modifier,
    onOpenMenu: () -> Unit,
    incomingCode: String?,
    onIncomingHandled: () -> Unit,
    onStartTask: (DhikrTask) -> Unit
) {}

@Composable
actual fun InboxSheet(onClose: () -> Unit) {}
