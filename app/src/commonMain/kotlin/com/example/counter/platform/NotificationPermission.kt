package com.example.counter.platform

import androidx.compose.runtime.Composable

/**
 * Hatırlatma kurulunca bildirim izni ister. Kapalıysa sistemden izin istenir;
 * sistem artık sormuyorsa kullanıcı ayarlara yönlendirilir. iPhone'da iOS'un kendi izni istenir.
 * Döndürülen işlev çağrıldığında izin akışı başlar.
 */
@Composable
expect fun rememberNotificationPermissionRequest(): () -> Unit
