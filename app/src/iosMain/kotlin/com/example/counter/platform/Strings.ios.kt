package com.example.counter.platform

import kotlinx.coroutines.runBlocking
import org.jetbrains.compose.resources.StringResource
import com.example.counter.platform.getString

/** Bildirim gibi Compose dışındaki yerlerde metni okur. */
fun str(res: StringResource): String = runBlocking { getString(res) }

fun str(res: StringResource, vararg args: Any): String = runBlocking { getString(res, *args) }
