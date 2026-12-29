package com.example.counter.platform

import androidx.compose.ui.graphics.asImageBitmap
import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import java.text.NumberFormat
import java.util.Locale

/** Uygulama açılışında bir kere doldurulur (MainActivity / Application). */
@SuppressLint("StaticFieldLeak")
object AppContext {
    lateinit var app: Context
        private set

    fun init(context: Context) {
        if (!::app.isInitialized) app = context.applicationContext
    }
}

actual object Prefs {
    private fun p(file: String) = AppContext.app.getSharedPreferences(file, Context.MODE_PRIVATE)
    actual fun getString(file: String, key: String): String? = p(file).getString(key, null)
    actual fun putString(file: String, key: String, value: String?) {
        p(file).edit().apply { if (value == null) remove(key) else putString(key, value) }.apply()
    }
    actual fun getInt(file: String, key: String, def: Int): Int = p(file).getInt(key, def)
    actual fun putInt(file: String, key: String, value: Int) { p(file).edit().putInt(key, value).apply() }
    actual fun getLong(file: String, key: String, def: Long): Long = p(file).getLong(key, def)
    actual fun putLong(file: String, key: String, value: Long) { p(file).edit().putLong(key, value).apply() }
    actual fun getBoolean(file: String, key: String, def: Boolean): Boolean = p(file).getBoolean(key, def)
    actual fun putBoolean(file: String, key: String, value: Boolean) { p(file).edit().putBoolean(key, value).apply() }
    actual fun remove(file: String, key: String) { p(file).edit().remove(key).apply() }
    actual fun keys(file: String): Set<String> = p(file).all.keys
    actual fun clear(file: String) { p(file).edit().clear().apply() }
    actual fun files(): List<String> =
        java.io.File(AppContext.app.applicationInfo.dataDir, "shared_prefs")
            .listFiles()?.map { it.name.removeSuffix(".xml") } ?: emptyList()
}

private val vibrator: Vibrator?
    get() = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        (AppContext.app.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager)?.defaultVibrator
    } else {
        @Suppress("DEPRECATION")
        AppContext.app.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
    }

actual fun vibrate(milliseconds: Long, strong: Boolean) {
    val v = vibrator ?: return
    if (!v.hasVibrator()) return
    val amplitude = if (strong) VibrationEffect.DEFAULT_AMPLITUDE else 60
    v.vibrate(VibrationEffect.createOneShot(milliseconds, amplitude))
}

actual fun shareText(text: String) {
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, text)
    }
    AppContext.app.startActivity(
        Intent.createChooser(intent, null).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    )
}

actual fun openUrl(url: String) {
    runCatching {
        AppContext.app.startActivity(
            Intent(Intent.ACTION_VIEW, Uri.parse(url)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        )
    }
}

actual fun currentLanguage(): String =
    AppContext.app.resources.configuration.locales[0].language

internal fun currentLocale(): Locale = AppContext.app.resources.configuration.locales[0]

actual fun formatNumber(value: Int): String = NumberFormat.getInstance(currentLocale()).format(value)

actual fun appVersionName(): String = runCatching {
    AppContext.app.packageManager.getPackageInfo(AppContext.app.packageName, 0).versionName ?: "?"
}.getOrDefault("?")

actual fun deviceInfo(): String = "${Build.MANUFACTURER} ${Build.MODEL} (Android ${Build.VERSION.RELEASE})"

private const val STORE_PACKAGE = "co.appvia.zikirmatik"

actual fun requestStoreReview() = openStoreReviewPage()

actual fun openStoreReviewPage() {
    val market = Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=$STORE_PACKAGE"))
        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    val web = Intent(
        Intent.ACTION_VIEW,
        Uri.parse("https://play.google.com/store/apps/details?id=$STORE_PACKAGE")
    ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    // Birden fazla mağaza uygulaması (GetApps vb.) varsa seçim ekranı çıkmasın: doğrudan Google Play
    val play = Intent(market).setPackage("com.android.vending")
    runCatching { AppContext.app.startActivity(play) }
        .recoverCatching { AppContext.app.startActivity(market) }
        .onFailure { runCatching { AppContext.app.startActivity(web) } }
}

actual val isIosPlatform: Boolean = false


private val imageCache = HashMap<String, androidx.compose.ui.graphics.ImageBitmap>()

actual suspend fun loadRemoteImage(url: String): androidx.compose.ui.graphics.ImageBitmap? {
    if (!url.startsWith("https://")) return null
    imageCache[url]?.let { return it }
    return kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
        runCatching {
            val conn = java.net.URL(url).openConnection() as java.net.HttpURLConnection
            conn.connectTimeout = 8000
            conn.readTimeout = 10000
            conn.inputStream.use { android.graphics.BitmapFactory.decodeStream(it) }?.asImageBitmap()
        }.getOrNull()?.also { imageCache[url] = it }
    }
}
