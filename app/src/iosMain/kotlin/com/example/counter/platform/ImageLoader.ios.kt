@file:OptIn(kotlinx.cinterop.ExperimentalForeignApi::class)

package com.example.counter.platform

import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.toComposeImageBitmap
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.usePinned
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.jetbrains.skia.Image
import platform.Foundation.NSData
import platform.Foundation.NSURL
import platform.Foundation.dataWithContentsOfURL
import platform.posix.memcpy

private val imageCache = HashMap<String, ImageBitmap>()

/** Duyuru görseli: https adresinden indirir, bellekte tutar. */
actual suspend fun loadRemoteImage(url: String): ImageBitmap? {
    if (!url.startsWith("https://")) return null
    imageCache[url]?.let { return it }
    return withContext(Dispatchers.Default) {
        runCatching {
            val nsUrl = NSURL.URLWithString(url) ?: return@runCatching null
            val data = NSData.dataWithContentsOfURL(nsUrl) ?: return@runCatching null
            val bytes = ByteArray(data.length.toInt())
            if (bytes.isNotEmpty()) {
                bytes.usePinned { memcpy(it.addressOf(0), data.bytes, data.length) }
            }
            Image.makeFromEncoded(bytes).toComposeImageBitmap()
        }.getOrNull()?.also { imageCache[url] = it }
    }
}
