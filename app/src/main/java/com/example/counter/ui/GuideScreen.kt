package com.example.counter.ui

import android.content.Context
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.counter.audio.rememberArabicSpeaker
import com.example.counter.guide.GuideDua
import com.example.counter.guide.GuideRepository
import com.example.counter.guide.GuideTopic
import com.example.counter.guide.Surah
import com.example.counter.ui.theme.CardBackground
import com.example.counter.ui.theme.GoldYellow
import com.example.counter.ui.theme.PrimaryNeon
import com.example.counter.ui.theme.TextPrimary
import com.example.counter.ui.theme.TextSecondary

private const val GUIDE_PREFS = "guide_prefs"
private const val KEY_MEMORIZED = "memorized_surahs"

/**
 * Rehber sekmesi: konu listesi, adım adım konular ve ezber bölümü.
 * Seçilen konu ve adım döndürmede korunur.
 */
@Composable
fun GuideScreen(modifier: Modifier = Modifier) {
    var topicId by rememberSaveable { mutableStateOf<String?>(null) }
    val topic = GuideRepository.topics.find { it.id == topicId }

    when {
        topicId == GuideRepository.SURAH_TOPIC_ID -> SurahListScreen(
            onBack = { topicId = null },
            modifier = modifier
        )
        topic == null -> TopicList(
            topics = GuideRepository.topics,
            onTopicClick = { topicId = it.id },
            modifier = modifier
        )
        else -> StepScreen(
            topic = topic,
            onBack = { topicId = null },
            modifier = modifier
        )
    }
}

@Composable
private fun TopicList(
    topics: List<GuideTopic>,
    onTopicClick: (GuideTopic) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
        Text(text = "Rehber", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
        Spacer(modifier = Modifier.height(4.dp))
        Text(text = "Abdest, namaz, oruç ve sureler adım adım.", fontSize = 13.sp, color = TextSecondary)
        Spacer(modifier = Modifier.height(16.dp))

        topics.forEach { topic ->
            Surface(
                onClick = { onTopicClick(topic) },
                shape = RoundedCornerShape(AppStyle.CardRadius),
                color = CardBackground,
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.08f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = topic.title, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary)
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(text = topic.summary, fontSize = 12.sp, color = TextSecondary)
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = null,
                        tint = TextSecondary
                    )
                }
            }
        }
    }
}

/* ----------------------------- Adım adım konular ----------------------------- */

@Composable
private fun StepScreen(
    topic: GuideTopic,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    var stepIndex by rememberSaveable(topic.id) { mutableIntStateOf(0) }
    val step = topic.steps[stepIndex]
    val isLast = stepIndex == topic.steps.lastIndex

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 12.dp)
    ) {
        TopBar(title = topic.title, onBack = onBack)

        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Adım ${stepIndex + 1} / ${topic.steps.size}",
            fontSize = 12.sp,
            color = GoldYellow,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(6.dp))
        LinearProgressIndicator(
            progress = { (stepIndex + 1f) / topic.steps.size },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp)),
            color = PrimaryNeon,
            trackColor = Color.White.copy(alpha = 0.1f)
        )

        Spacer(modifier = Modifier.height(16.dp))
        StepImagePlaceholder(stepNumber = stepIndex + 1)
        Spacer(modifier = Modifier.height(16.dp))

        Text(text = step.title, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = step.text,
            fontSize = 17.sp,
            lineHeight = 26.sp,
            color = TextPrimary.copy(alpha = 0.9f)
        )

        step.duas.forEach { dua ->
            Spacer(modifier = Modifier.height(16.dp))
            DuaCard(dua = dua)
        }

        Spacer(modifier = Modifier.height(24.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedButton(
                onClick = { stepIndex-- },
                enabled = stepIndex > 0,
                modifier = Modifier.weight(1f).height(AppStyle.ButtonHeight),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text("Geri", fontSize = 16.sp)
            }
            Button(
                onClick = { if (isLast) onBack() else stepIndex++ },
                modifier = Modifier.weight(1f).height(AppStyle.ButtonHeight),
                shape = RoundedCornerShape(AppStyle.CardRadius),
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryNeon)
            ) {
                Text(if (isLast) "Bitti" else "İleri", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

/* ------------------------------- Ezber bölümü ------------------------------- */

@Composable
private fun SurahListScreen(onBack: () -> Unit, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    var surahId by rememberSaveable { mutableStateOf<String?>(null) }
    val surah = GuideRepository.surahs.find { it.id == surahId }
    val memorized = remember { mutableStateOf(loadMemorized(context)) }

    if (surah != null) {
        SurahDetail(
            surah = surah,
            isMemorized = surah.id in memorized.value,
            onMemorizedChange = { checked ->
                val updated = if (checked) memorized.value + surah.id else memorized.value - surah.id
                memorized.value = updated
                saveMemorized(context, updated)
            },
            onBack = { surahId = null },
            modifier = modifier
        )
        return
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 12.dp)
    ) {
        TopBar(title = "Namaz sureleri", onBack = onBack)
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Ezberlenen: ${memorized.value.size} / ${GuideRepository.surahs.size}",
            fontSize = 13.sp,
            color = GoldYellow,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(12.dp))

        GuideRepository.surahs.forEach { s ->
            val done = s.id in memorized.value
            Surface(
                onClick = { surahId = s.id },
                shape = RoundedCornerShape(AppStyle.CardRadius),
                color = CardBackground,
                border = BorderStroke(1.dp, if (done) GoldYellow.copy(alpha = 0.5f) else Color.White.copy(alpha = 0.08f)),
                modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = s.name, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary)
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(text = s.meaning, fontSize = 12.sp, color = TextSecondary)
                    }
                    if (done) {
                        Icon(Icons.Default.CheckCircle, contentDescription = "Ezberlendi", tint = GoldYellow)
                    } else {
                        Icon(
                            Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = null,
                            tint = TextSecondary
                        )
                    }
                }
            }
        }
    }
}

/**
 * Sure ekranı, iki sayfa:
 * - Okunuş: surenin tamamı Türkçe okunuşuyla, altında Türkçe anlamı.
 * - Arapça: surenin tamamı Arapça.
 * Üstteki butonla sayfalar arasında geçilir; 🔊 sureyi Arapça olarak sesli okur.
 */
@Composable
private fun SurahDetail(
    surah: Surah,
    isMemorized: Boolean,
    onMemorizedChange: (Boolean) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val speaker = rememberArabicSpeaker()
    var showArabic by rememberSaveable(surah.id) { mutableStateOf(false) }
    val transliteration = GuideRepository.transliterations[surah.id].orEmpty()
    val meaning = GuideRepository.verseMeanings[surah.id].orEmpty().joinToString(" ")
    val arabicFull = surah.verses.joinToString(" ")

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Geri", tint = TextPrimary)
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(text = surah.name, fontSize = 17.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary)
                Text(text = surah.meaning, fontSize = 12.sp, color = TextSecondary)
            }
            IconButton(onClick = {
                if (speaker.isSpeaking) speaker.stop() else speaker.speak(arabicFull)
            }) {
                Icon(
                    Icons.Default.VolumeUp,
                    contentDescription = "Sureyi dinle",
                    tint = if (speaker.isSpeaking) GoldYellow else TextPrimary
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Sayfa seçimi: Okunuş / Arapça
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            PageTab(label = "Okunuş", selected = !showArabic) { showArabic = false }
            PageTab(label = "Arapça", selected = showArabic) { showArabic = true }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Surface(
            shape = RoundedCornerShape(18.dp),
            color = CardBackground,
            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.08f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                if (showArabic) {
                    Text(
                        text = arabicFull,
                        style = TextStyle(textDirection = TextDirection.Rtl),
                        fontSize = 22.sp,
                        lineHeight = 42.sp,
                        color = TextPrimary,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                    // Arapçanın Türkçe okunuşu: Arapçayı okuyamayanlar için
                    if (transliteration.isNotBlank()) {
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(text = "OKUNUŞU", fontSize = 12.sp, color = GoldYellow, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = transliteration,
                            fontSize = 15.sp,
                            lineHeight = 24.sp,
                            color = TextSecondary
                        )
                    }
                } else {
                    Text(
                        text = transliteration,
                        fontSize = 17.sp,
                        lineHeight = 28.sp,
                        fontWeight = FontWeight.Medium,
                        color = TextPrimary
                    )
                    if (meaning.isNotBlank()) {
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(text = "ANLAMI", fontSize = 12.sp, color = GoldYellow, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(text = meaning, fontSize = 15.sp, lineHeight = 24.sp, color = TextSecondary)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Button(
            onClick = { onMemorizedChange(!isMemorized) },
            modifier = Modifier.fillMaxWidth().height(52.dp),
            shape = RoundedCornerShape(AppStyle.CardRadius),
            colors = ButtonDefaults.buttonColors(
                containerColor = if (isMemorized) GoldYellow else PrimaryNeon
            )
        ) {
            Text(
                text = if (isMemorized) "Ezberledim ✓ (kaldır)" else "Ezberledim olarak işaretle",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = if (isMemorized) Color.Black else Color.White
            )
        }
    }
}

@Composable
private fun PageTab(label: String, selected: Boolean, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(10.dp),
        color = if (selected) PrimaryNeon.copy(alpha = 0.3f) else Color.White.copy(alpha = 0.05f)
    ) {
        Text(
            text = label,
            fontSize = 14.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = if (selected) TextPrimary else TextSecondary,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
        )
    }
}

/* --------------------------------- Ortak parçalar --------------------------------- */

@Composable
private fun TopBar(title: String, onBack: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = onBack) {
            Icon(Icons.Default.ArrowBack, contentDescription = "Geri", tint = TextPrimary)
        }
        Text(text = title, fontSize = 17.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary)
    }
}

@Composable
private fun StepImagePlaceholder(stepNumber: Int) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(180.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(Color.White.copy(alpha = 0.04f))
            .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(20.dp)),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(PrimaryNeon.copy(alpha = 0.25f)),
                contentAlignment = Alignment.Center
            ) {
                Text(text = "$stepNumber", fontSize = 26.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = "Çizim yakında", fontSize = 12.sp, color = TextSecondary)
        }
    }
}

/** Adımda okunan duanın kutusu: Arapça, okunuş ve anlam. Açılıp kapanabilir. */
@Composable
private fun DuaCard(dua: GuideDua) {
    var expanded by rememberSaveable { mutableStateOf(true) }

    Surface(
        shape = RoundedCornerShape(AppStyle.CardRadius),
        color = CardBackground,
        border = BorderStroke(1.dp, GoldYellow.copy(alpha = 0.35f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth().clickable { expanded = !expanded },
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Okunan dua",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = GoldYellow,
                    modifier = Modifier.weight(1f)
                )
                Icon(
                    imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = null,
                    tint = GoldYellow
                )
            }

            if (expanded) {
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = dua.arabic,
                    style = TextStyle(textDirection = TextDirection.Rtl),
                    fontSize = 20.sp,
                    lineHeight = 34.sp,
                    color = TextPrimary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(text = dua.transliteration, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = GoldYellow, lineHeight = 20.sp)
                Spacer(modifier = Modifier.height(6.dp))
                Text(text = dua.meaning, fontSize = 14.sp, lineHeight = 20.sp, color = TextSecondary)
            }
        }
    }
}

/* --------------------------- Ezber kayıtları (SharedPreferences) --------------------------- */

private fun loadMemorized(context: Context): Set<String> = try {
    context.getSharedPreferences(GUIDE_PREFS, Context.MODE_PRIVATE)
        .getStringSet(KEY_MEMORIZED, emptySet()) ?: emptySet()
} catch (e: Exception) {
    emptySet()
}

private fun saveMemorized(context: Context, ids: Set<String>) {
    try {
        context.getSharedPreferences(GUIDE_PREFS, Context.MODE_PRIVATE)
            .edit()
            .putStringSet(KEY_MEMORIZED, ids)
            .apply()
    } catch (e: Exception) {
        e.printStackTrace()
    }
}
