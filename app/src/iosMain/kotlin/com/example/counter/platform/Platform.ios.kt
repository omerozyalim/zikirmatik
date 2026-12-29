package com.example.counter.platform

import platform.Foundation.NSBundle
import platform.Foundation.NSLocale
import platform.Foundation.NSNumber
import platform.Foundation.NSNumberFormatter
import platform.Foundation.NSNumberFormatterDecimalStyle
import platform.Foundation.NSUserDefaults
import platform.Foundation.NSURL
import platform.Foundation.currentLocale
import platform.Foundation.preferredLanguages
import platform.StoreKit.SKStoreReviewController
import platform.UIKit.UIActivityViewController
import platform.UIKit.UIApplication
import platform.UIKit.UIDevice
import platform.UIKit.UIImpactFeedbackGenerator
import platform.UIKit.UIImpactFeedbackStyle
import platform.UIKit.UIWindowScene

/** iPhone'da her "dosya" için anahtarların başına ön ek konur (NSUserDefaults tek havuzdur). */
actual object Prefs {
    private val d get() = NSUserDefaults.standardUserDefaults
    private fun k(file: String, key: String) = "$file::$key"

    actual fun getString(file: String, key: String): String? = d.stringForKey(k(file, key))
    actual fun putString(file: String, key: String, value: String?) {
        if (value == null) d.removeObjectForKey(k(file, key)) else d.setObject(value, k(file, key))
    }
    actual fun getInt(file: String, key: String, def: Int): Int =
        if (d.objectForKey(k(file, key)) == null) def else d.integerForKey(k(file, key)).toInt()
    actual fun putInt(file: String, key: String, value: Int) { d.setInteger(value.toLong(), k(file, key)) }
    actual fun getLong(file: String, key: String, def: Long): Long =
        if (d.objectForKey(k(file, key)) == null) def else d.integerForKey(k(file, key))
    actual fun putLong(file: String, key: String, value: Long) { d.setInteger(value, k(file, key)) }
    actual fun getBoolean(file: String, key: String, def: Boolean): Boolean =
        if (d.objectForKey(k(file, key)) == null) def else d.boolForKey(k(file, key))
    actual fun putBoolean(file: String, key: String, value: Boolean) { d.setBool(value, k(file, key)) }
    actual fun remove(file: String, key: String) { d.removeObjectForKey(k(file, key)) }
    actual fun keys(file: String): Set<String> {
        val prefix = "$file::"
        return d.dictionaryRepresentation().keys
            .mapNotNull { it as? String }
            .filter { it.startsWith(prefix) }
            .map { it.removePrefix(prefix) }
            .toSet()
    }
    actual fun clear(file: String) { keys(file).forEach { remove(file, it) } }
    actual fun files(): List<String> =
        d.dictionaryRepresentation().keys.mapNotNull { it as? String }
            .filter { it.contains("::") }.map { it.substringBefore("::") }.distinct()
}

actual fun vibrate(milliseconds: Long, strong: Boolean) {
    val style = if (strong) UIImpactFeedbackStyle.UIImpactFeedbackStyleHeavy
    else UIImpactFeedbackStyle.UIImpactFeedbackStyleLight
    val generator = UIImpactFeedbackGenerator(style)
    generator.prepare()
    generator.impactOccurred()
}

private fun topController() =
    UIApplication.sharedApplication.keyWindow?.rootViewController

actual fun shareText(text: String) {
    val vc = UIActivityViewController(listOf(text), null)
    topController()?.presentViewController(vc, animated = true, completion = null)
}

actual fun openUrl(url: String) {
    // Eski openURL(_:) iOS 18+ ta sessizce hicbir sey yapmiyor; yeni surumu kullaniyoruz.
    NSURL.URLWithString(url)?.let {
        UIApplication.sharedApplication.openURL(it, options = emptyMap<Any?, Any>(), completionHandler = null)
    }
}

actual fun currentLanguage(): String {
    val tag = (NSLocale.preferredLanguages.firstOrNull() as? String) ?: "en"
    return tag.substringBefore('-')
}

actual fun formatNumber(value: Int): String {
    val f = NSNumberFormatter()
    f.numberStyle = NSNumberFormatterDecimalStyle
    f.locale = NSLocale.currentLocale
    return f.stringFromNumber(NSNumber(int = value)) ?: value.toString()
}

actual fun requestStoreReview() {
    // Apple'in kendi puan penceresi yilda 3 kez ile sinirli ve sessizce hic acilmayabiliyor;
    // bu yuzden dogrudan App Store yorum sayfasini aciyoruz.
    openStoreReviewPage()
}

actual fun openStoreReviewPage() {
    openUrl("https://apps.apple.com/app/id6844951498?action=write-review")
}

actual fun appVersionName(): String =
    (NSBundle.mainBundle.objectForInfoDictionaryKey("CFBundleShortVersionString") as? String) ?: "?"

actual fun deviceInfo(): String {
    val d = UIDevice.currentDevice
    return "Apple ${d.model} (iOS ${d.systemVersion})"
}

actual val isIosPlatform: Boolean = true
