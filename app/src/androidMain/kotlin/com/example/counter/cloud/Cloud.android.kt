package com.example.counter.cloud

import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.ui.Modifier
import com.example.counter.group.AuthRepository
import com.example.counter.platform.AppContext
import com.example.counter.group.FeedbackRepository
import com.example.counter.group.GroupRepository
import com.example.counter.inbox.AnnouncementRepository
import com.example.counter.tasks.DhikrTask
import com.example.counter.ui.GroupsScreen
import com.example.counter.ui.InboxScreen
import com.example.counter.ui.LoginScreen

actual object Cloud {
    actual val available: Boolean = true
    actual val groupsAvailable: Boolean = true

    actual val choiceDone: MutableState<Boolean> get() = AuthRepository.choiceDone
    actual val showLogin: MutableState<Boolean> get() = AuthRepository.showLogin
    actual val isGuest: MutableState<Boolean> get() = AuthRepository.isGuest
    actual val accountLabel: MutableState<String?> get() = AuthRepository.accountLabel
    actual suspend fun signOut() = AuthRepository.signOut()
    actual fun onAccountDeleted() = AuthRepository.onAccountDeleted()

    actual fun userName(): String? = GroupRepository.userName()
    actual fun userEmail(): String? = com.google.firebase.auth.FirebaseAuth.getInstance().currentUser?.email
    actual suspend fun renameUser(name: String) = GroupRepository.renameUser(name)
    actual suspend fun deleteAccount() = GroupRepository.deleteAccount()

    actual fun groupName(groupId: String): String? = GroupRepository.groups[groupId]?.name

    actual fun onLocalProgress(groupId: String, groupTaskId: String?, delta: Int, completedPeriod: Int?) =
        GroupRepository.onLocalProgress(groupId, groupTaskId, delta, completedPeriod)

    actual fun flushAll() = GroupRepository.flushAll()

    actual suspend fun sendFeedback(
        type: String, text: String, name: String?, appVersion: String, email: String?
    ) = FeedbackRepository.send(type, text, name, appVersion, email)

    actual val inboxOpen: MutableState<Boolean> get() = AnnouncementRepository.inboxOpen
    actual val unreadCount: Int get() = AnnouncementRepository.unread.value
}

@Composable
actual fun LoginGate(fromMenu: Boolean, onClose: () -> Unit) = LoginScreen(fromMenu = fromMenu, onClose = onClose)

@Composable
actual fun GroupsPage(
    modifier: Modifier,
    onOpenMenu: () -> Unit,
    incomingCode: String?,
    onIncomingHandled: () -> Unit,
    onStartTask: (DhikrTask) -> Unit
) = GroupsScreen(
    modifier = modifier,
    onOpenMenu = onOpenMenu,
    incomingCode = incomingCode,
    onIncomingHandled = onIncomingHandled,
    onStartTask = onStartTask
)

@Composable
actual fun InboxSheet(onClose: () -> Unit) = InboxScreen(onClose = onClose)
