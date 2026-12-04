package com.example.counter.platform

import com.example.counter.res.Res
import kotlinx.coroutines.runBlocking
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.getString

/**
 * Bildirim gibi Compose dışındaki yerlerde metni okur.
 * Metinler uygulamanın içinde durduğu için beklemesi çok kısadır.
 */
fun str(res: StringResource): String = runBlocking { getString(res) }

fun str(res: StringResource, vararg args: Any): String = runBlocking { getString(res, *args) }
