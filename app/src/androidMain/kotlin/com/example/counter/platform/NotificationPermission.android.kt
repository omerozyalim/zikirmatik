package com.example.counter.platform

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.counter.res.Res
import com.example.counter.res.cancel
import com.example.counter.res.notif_perm_open
import com.example.counter.res.notif_perm_text
import com.example.counter.res.notif_perm_title
import com.example.counter.settings.AppSettings
import com.example.counter.ui.theme.CardBackground
import com.example.counter.ui.theme.PrimaryNeon
import com.example.counter.ui.theme.TextPrimary
import com.example.counter.ui.theme.TextSecondary
import org.jetbrains.compose.resources.stringResource

@Composable
actual fun rememberNotificationPermissionRequest(): () -> Unit {
    val context = LocalContext.current
    var showSettings by remember { mutableStateOf(false) }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        AppSettings.setNotificationAsked()
        if (!granted) {
            val activity = context as? android.app.Activity
            val canAskAgain =
                activity?.shouldShowRequestPermissionRationale(Manifest.permission.POST_NOTIFICATIONS) ?: false
            if (!canAskAgain) showSettings = true
        }
    }

    if (showSettings) {
        AlertDialog(
            onDismissRequest = { showSettings = false },
            title = { Text(stringResource(Res.string.notif_perm_title), color = TextPrimary, fontWeight = FontWeight.Bold) },
            text = { Text(stringResource(Res.string.notif_perm_text), color = TextSecondary) },
            confirmButton = {
                TextButton(onClick = {
                    showSettings = false
                    val intent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                        .putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    runCatching { context.startActivity(intent) }
                }) { Text(stringResource(Res.string.notif_perm_open), color = PrimaryNeon, fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { showSettings = false }) {
                    Text(stringResource(Res.string.cancel), color = TextSecondary)
                }
            },
            containerColor = CardBackground
        )
    }

    return {
        val enabled = NotificationManagerCompat.from(context).areNotificationsEnabled()
        if (!enabled) {
            val permissionMissing = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) !=
                PackageManager.PERMISSION_GRANTED
            val activity = context as? android.app.Activity
            val canAsk = permissionMissing && (
                !AppSettings.notificationAsked() ||
                    activity?.shouldShowRequestPermissionRationale(Manifest.permission.POST_NOTIFICATIONS) == true
                )
            if (canAsk) launcher.launch(Manifest.permission.POST_NOTIFICATIONS) else showSettings = true
        }
    }
}
