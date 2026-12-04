package com.example.counter.audio

import android.content.Context
import android.content.Intent
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.speech.tts.Voice
import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import com.example.counter.R
import java.util.Locale

/**
 * Zikirlerin Arapça metnini telefonun metin okuma (Text-to-Speech) motoruyla sesli okur.
 * Ses dosyası gerektirmez; cihazda Arapça ses paketi yüklü değilse kullanıcı ayarlara yönlendirilir.
 */
class ArabicSpeaker(context: Context) : TextToSpeech.OnInitListener {
    private val appContext = context.applicationContext
    // Ses motoru açılışı yavaşlatmasın: ilk 🔊 dokunuşunda başlatılır
    private var ttsInstance: TextToSpeech? = null
    private val tts: TextToSpeech
        get() = ttsInstance ?: TextToSpeech(appContext, this).also { ttsInstance = it }

    private var initialized = false
    private var arabicAvailable = false
    private var arabicVoice: Voice? = null
    private var pending: Pair<String, Locale>? = null

    /** Şu an okuma yapılıyor mu (Dinle / Durdur ikonunu değiştirmek için). */
    var isSpeaking by mutableStateOf(false)
        private set

    override fun onInit(status: Int) {
        // Motor oluşturulduktan sonra çalışsın (ttsInstance atanmış olsun)
        android.os.Handler(android.os.Looper.getMainLooper()).post { handleInit(status) }
    }

    private fun handleInit(status: Int) {
        initialized = true
        if (status != TextToSpeech.SUCCESS) return

        val result = tts.setLanguage(ARABIC)
        arabicAvailable = result != TextToSpeech.LANG_MISSING_DATA &&
            result != TextToSpeech.LANG_NOT_SUPPORTED
        arabicVoice = findMaleArabicVoice()
        tts.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) {
                isSpeaking = true
            }

            override fun onDone(utteranceId: String?) {
                isSpeaking = false
            }

            @Deprecated("Deprecated in Java")
            override fun onError(utteranceId: String?) {
                isSpeaking = false
            }
        })

        pending?.let { (text, locale) ->
            pending = null
            speakInLocale(text, locale)
        }
    }

    /**
     * Varsayılan Arapça ses kadın sesi; varsa erkek sesi seçilir.
     * Google TTS'te "ard" ve "are" erkek, "arc" ve "arz" kadın sesidir.
     * İnternet gerektirmeyen (local) ses tercih edilir.
     */
    private fun findMaleArabicVoice(): Voice? {
        val arabicVoices = try {
            tts.voices?.filter { it.locale.language == "ar" && !it.features.contains("notInstalled") }
        } catch (e: Exception) {
            null
        } ?: return null
        return MALE_VOICE_NAMES.firstNotNullOfOrNull { name -> arabicVoices.find { it.name == name } }
    }

    /** Zikrin Arapça metnini erkek sesle, vakıf kuralına uygun okur. */
    fun speak(arabicText: String) = speakInLocale(stripQuranMarks(arabicText), ARABIC)

    /** Ayet sonu işaretleri (﴿١﴾), ayet numaraları ve vakıf işaretleri seslendirilmesin; yerine kısa durak. */
    private fun stripQuranMarks(text: String): String =
        text.replace(Regex("﴿[٠-٩0-9]*﴾"), "، ")
            .replace(Regex("\u06DD[٠-٩0-9]*"), "، ")
            .replace(Regex("[\u06D6-\u06DD]"), "")
            .replace(Regex("\\s+"), " ")
            .trim()

    /**
     * Metni verilen dilde okur. Arapça için erkek ses ve vakıf kuralı uygulanır;
     * diğer diller (anlam okunurken) cihazın o dildeki sesiyle okunur.
     */
    fun speakInLocale(text: String, locale: Locale) {
        if (!initialized) {
            // Motor henüz hazır değil; hazır olunca okunacak
            pending = text to locale
            tts // motoru başlat
            return
        }
        val isArabic = locale.language == "ar"
        if (isArabic) {
            if (!arabicAvailable) {
                Toast.makeText(appContext, R.string.tts_unavailable, Toast.LENGTH_LONG).show()
                try {
                    appContext.startActivity(
                        Intent(TextToSpeech.Engine.ACTION_INSTALL_TTS_DATA)
                            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    )
                } catch (e: Exception) {
                    e.printStackTrace()
                }
                return
            }
            val voice = arabicVoice
            if (voice != null) tts.voice = voice else tts.setLanguage(ARABIC)
            // Zikirler acele edilmeden, tane tane okunsun
            tts.setSpeechRate(0.8f)
        } else {
            tts.setLanguage(locale)
            tts.setSpeechRate(0.95f)
        }
        tts.speak(if (isArabic) applyWaqf(text) else text, TextToSpeech.QUEUE_FLUSH, null, "dhikr")
        isSpeaking = true
    }
    // ---- Hazır kayıtlar (MediaPlayer) ----
    private var player: android.media.MediaPlayer? = null
    private val handler = android.os.Handler(android.os.Looper.getMainLooper())

    /** Kayıtları sırayla çalar (ör. önce Arapça, kısa bir aradan sonra Türkçe anlam). */
    fun playClips(clips: List<Int>) {
        stop()
        if (clips.isNotEmpty()) playAt(clips, 0)
    }

    private fun playAt(clips: List<Int>, index: Int) {
        val mp = android.media.MediaPlayer.create(appContext, clips[index]) ?: run { isSpeaking = false; return }
        player = mp
        isSpeaking = true
        mp.setOnCompletionListener {
            it.release()
            if (player === it) player = null
            if (index + 1 < clips.size) handler.postDelayed({ playAt(clips, index + 1) }, 600)
            else isSpeaking = false
        }
        mp.start()
    }

    fun stop() {
        pending = null
        ttsInstance?.stop()
        handler.removeCallbacksAndMessages(null)
        player?.let { runCatching { it.stop() }; it.release() }
        player = null
        isSpeaking = false
    }

    fun shutdown() {
        stop()
        ttsInstance?.stop()
        ttsInstance?.shutdown()
        ttsInstance = null
    }
}

private val ARABIC = Locale("ar")

private val MALE_VOICE_NAMES = listOf("ar-xa-x-ard-local", "ar-xa-x-are-local", "ar-xa-x-ard-network", "ar-xa-x-are-network")

/** Durak (virgül, nokta) veya metin sonundan hemen önceki hareke ve tenvinler. */
private val WAQF_REGEX = Regex("[\\u064B-\\u0650]+(?=\\s*(?:[،؛.,]|$))")

/**
 * Vakıf kuralı: Arapça okunurken durulan yerde kelimenin son harekesi/tenvini okunmaz.
 * Örn: "مُحَمَّدٍ" metin sonunda "Muhammedin" değil "Muhammed" diye okunmalı.
 * Ekranda harekeli metin aynen gösterilir; bu dönüşüm sadece sesli okuma içindir.
 */
internal fun applyWaqf(arabic: String): String = WAQF_REGEX.replace(arabic.trim(), "")

@Composable
fun rememberArabicSpeaker(): ArabicSpeaker {
    val context = LocalContext.current
    val speaker = remember { ArabicSpeaker(context) }
    DisposableEffect(speaker) {
        onDispose { speaker.shutdown() }
    }
    return speaker
}
