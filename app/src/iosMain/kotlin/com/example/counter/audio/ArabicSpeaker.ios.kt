@file:OptIn(kotlinx.cinterop.ExperimentalForeignApi::class, kotlin.experimental.ExperimentalObjCName::class)

package com.example.counter.audio

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import platform.AVFAudio.AVAudioPlayer
import platform.AVFAudio.AVAudioPlayerDelegateProtocol
import platform.AVFAudio.AVAudioSession
import platform.AVFAudio.AVAudioSessionCategoryPlayback
import platform.AVFAudio.AVSpeechBoundary
import platform.AVFAudio.AVSpeechSynthesizer
import platform.AVFAudio.AVSpeechSynthesizerDelegateProtocol
import platform.AVFAudio.AVSpeechUtterance
import platform.AVFAudio.AVSpeechSynthesisVoice
import platform.AVFAudio.setActive
import platform.Foundation.NSBundle
import platform.Foundation.NSURL
import platform.darwin.NSObject

/**
 * iPhone'da sesli okuma: hazır kayıtlar paketteki m4a dosyalarından, kaydı olmayan
 * metinler iOS'un kendi konuşma motoruyla (AVSpeechSynthesizer) okunur.
 */
actual class ArabicSpeaker {
    private val synthesizer = AVSpeechSynthesizer()
    private var player: AVAudioPlayer? = null
    private var queue: List<String> = emptyList()
    private var queueIndex = 0

    actual var isSpeaking by mutableStateOf(false)
        private set

    private val speechDelegate = object : NSObject(), AVSpeechSynthesizerDelegateProtocol {
        @kotlinx.cinterop.ObjCSignatureOverride
        override fun speechSynthesizer(
            synthesizer: AVSpeechSynthesizer,
            didFinishSpeechUtterance: AVSpeechUtterance
        ) { isSpeaking = false }

        @kotlinx.cinterop.ObjCSignatureOverride
        override fun speechSynthesizer(
            synthesizer: AVSpeechSynthesizer,
            didCancelSpeechUtterance: AVSpeechUtterance
        ) { isSpeaking = false }
    }

    private val playerDelegate = object : NSObject(), AVAudioPlayerDelegateProtocol {
        override fun audioPlayerDidFinishPlaying(player: AVAudioPlayer, successfully: Boolean) {
            queueIndex++
            if (queueIndex < queue.size) playAt(queueIndex) else {
                isSpeaking = false
                queue = emptyList()
            }
        }
    }

    init {
        synthesizer.delegate = speechDelegate
    }

    actual fun speak(arabicText: String) =
        speakInLanguage(applyWaqf(stripQuranMarks(arabicText)), "ar")

    actual fun speakInLanguage(text: String, language: String) {
        stop()
        activateSession()
        val utterance = AVSpeechUtterance(string = text)
        utterance.voice = AVSpeechSynthesisVoice.voiceWithLanguage(localeTag(language))
        utterance.rate = if (language == "ar") 0.42f else 0.48f
        isSpeaking = true
        synthesizer.speakUtterance(utterance)
    }

    /** iOS dil etiketleri bölge ister: ar -> ar-SA, tr -> tr-TR ... */
    private fun localeTag(language: String): String = when (language) {
        "ar" -> "ar-SA"
        "tr" -> "tr-TR"
        "en" -> "en-US"
        "in", "id" -> "id-ID"
        "ru" -> "ru-RU"
        "ur" -> "ur-PK"
        "ms" -> "ms-MY"
        "fa" -> "fa-IR"
        "fr" -> "fr-FR"
        "bn" -> "bn-IN"
        else -> language
    }

    actual fun playClips(clipIds: List<String>) {
        stop()
        queue = clipIds.filter { clipUrl(it) != null }
        queueIndex = 0
        if (queue.isNotEmpty()) {
            activateSession()
            playAt(0)
        }
    }

    private fun clipUrl(name: String): NSURL? =
        NSBundle.mainBundle.URLForResource(name, withExtension = "m4a")
            ?: NSBundle.mainBundle.URLForResource(name, withExtension = "m4a", subdirectory = "ses")

    private fun playAt(index: Int) {
        val url = clipUrl(queue[index]) ?: run { isSpeaking = false; return }
        val p = AVAudioPlayer(contentsOfURL = url, error = null)
        p.delegate = playerDelegate
        player = p
        isSpeaking = true
        p.prepareToPlay()
        p.play()
    }

    private fun activateSession() {
        runCatching {
            AVAudioSession.sharedInstance().setCategory(AVAudioSessionCategoryPlayback, null)
            AVAudioSession.sharedInstance().setActive(true, null)
        }
    }

    actual fun stop() {
        synthesizer.stopSpeakingAtBoundary(AVSpeechBoundary.AVSpeechBoundaryImmediate)
        player?.stop()
        player = null
        queue = emptyList()
        queueIndex = 0
        isSpeaking = false
    }

    actual fun shutdown() = stop()
}

@Composable
actual fun rememberArabicSpeaker(): ArabicSpeaker {
    val speaker = remember { ArabicSpeaker() }
    DisposableEffect(speaker) { onDispose { speaker.shutdown() } }
    return speaker
}
