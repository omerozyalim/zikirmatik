package com.example.counter.cloud

import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.ui.Modifier
import com.example.counter.group.GroupRepository
import com.example.counter.inbox.AnnouncementRepository
import com.example.counter.platform.currentLanguage
import com.example.counter.tasks.DhikrTask
import com.example.counter.ui.GroupsScreen
import com.example.counter.ui.InboxScreen
import platform.UIKit.UIDevice

/** iPhone: gruplar, hesapla giriş (Apple / e-posta / misafir) ve duyurular. */
actual object Cloud {
    actual val available: Boolean = true
    actual val groupsAvailable: Boolean = true

    actual val choiceDone: MutableState<Boolean> get() = IosAuth.choiceDone
    actual val showLogin: MutableState<Boolean> get() = IosAuth.showLogin
    actual val isGuest: MutableState<Boolean> get() = IosAuth.isGuest
    actual val accountLabel: MutableState<String?> get() = IosAuth.accountLabel
    actual suspend fun signOut() = IosAuth.signOut()
    actual fun onAccountDeleted() = IosAuth.onAccountDeleted()

    actual fun userName(): String? = GroupRepository.userName()
    actual fun userEmail(): String? = IosAuth.userEmail()
    actual suspend fun renameUser(name: String) = GroupRepository.renameUser(name)
    actual suspend fun deleteAccount() {
        if (!IosAuth.prepareDelete()) error("Apple dogrulamasi tamamlanmadi")
        GroupRepository.deleteAccount()
    }

    actual fun groupName(groupId: String): String? = GroupRepository.groups[groupId]?.name

    actual fun onLocalProgress(groupId: String, groupTaskId: String?, delta: Int, completedPeriod: Int?) =
        GroupRepository.onLocalProgress(groupId, groupTaskId, delta, completedPeriod)

    actual fun flushAll() = GroupRepository.flushAll()

    actual suspend fun sendFeedback(
        type: String, text: String, name: String?, appVersion: String, email: String?
    ) {
        val uid = FbAuth.ensureSignedIn()
        val mail = (email?.trim()?.takeIf { it.contains("@") } ?: IosAuth.userEmail())?.take(254)
        val id = (1..20).map { "abcdefghijklmnopqrstuvwxyz0123456789".random() }.joinToString("")
        val device = UIDevice.currentDevice
        Fs.set(
            "feedback/$id",
            mapOf(
                "email" to (mail ?: ""),
                "type" to type,
                "text" to text.trim().take(2000),
                "uid" to uid,
                "name" to (name ?: ""),
                "appVersion" to appVersion,
                "lang" to currentLanguage(),
                "device" to "${device.model} (iOS ${device.systemVersion})",
                "createdAt" to FsValue.serverTimestamp()
            )
        )
    }

    actual val inboxOpen: MutableState<Boolean> get() = AnnouncementRepository.inboxOpen
    actual val unreadCount: Int get() = AnnouncementRepository.unread.value
}

@Composable
actual fun LoginGate(fromMenu: Boolean, onClose: () -> Unit) = IosLoginScreen(fromMenu = fromMenu, onClose = onClose)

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
