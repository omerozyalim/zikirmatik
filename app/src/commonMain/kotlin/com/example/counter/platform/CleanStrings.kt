package com.example.counter.platform

import androidx.compose.runtime.Composable
import org.jetbrains.compose.resources.PluralStringResource
import org.jetbrains.compose.resources.StringResource

/**
 * Metin kaynaklarını okurken kalmış kaçış işaretlerini (\' \" \n) temizler.
 * iPhone'da kaynak okuyucu bunları çözmeyip ekrana ters taksimle basabiliyordu.
 * Uygulamadaki tüm stringResource / getString / pluralStringResource çağrıları bunun üzerinden geçer.
 */
private fun String.clean(): String =
    if (indexOf('\\') < 0) this else replace("\\'", "'").replace("\\\"", "\"").replace("\\n", "\n")

@Composable
fun stringResource(resource: StringResource): String =
    org.jetbrains.compose.resources.stringResource(resource).clean()

@Composable
fun stringResource(resource: StringResource, vararg formatArgs: Any): String =
    org.jetbrains.compose.resources.stringResource(resource, *formatArgs).clean()

suspend fun getString(resource: StringResource): String =
    org.jetbrains.compose.resources.getString(resource).clean()

suspend fun getString(resource: StringResource, vararg formatArgs: Any): String =
    org.jetbrains.compose.resources.getString(resource, *formatArgs).clean()

@Composable
fun pluralStringResource(resource: PluralStringResource, quantity: Int): String =
    org.jetbrains.compose.resources.pluralStringResource(resource, quantity).clean()

@Composable
fun pluralStringResource(resource: PluralStringResource, quantity: Int, vararg formatArgs: Any): String =
    org.jetbrains.compose.resources.pluralStringResource(resource, quantity, *formatArgs).clean()
