package com.example.counter.ui

import android.content.Context
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.counter.guide.DailyExtrasRepository
import com.example.counter.guide.DailyRepository
import com.example.counter.ui.theme.AccentCyan
import com.example.counter.ui.theme.CardBackground
import com.example.counter.ui.theme.DarkBackground
import com.example.counter.ui.theme.GoldYellow
import com.example.counter.ui.theme.PrimaryLight
import com.example.counter.ui.theme.PrimaryNeon
import com.example.counter.ui.theme.TextPrimary
import com.example.counter.ui.theme.TextSecondary
import java.time.LocalDate
import java.time.chrono.HijrahDate
import java.time.temporal.ChronoField

private val MILADI_AYLAR = listOf(
    "Ocak", "Şubat", "Mart", "Nisan", "Mayıs", "Haziran",
    "Temmuz", "Ağustos", "Eylül", "Ekim", "Kasım", "Aralık"
)

private val GUNLER = listOf("Pazartesi", "Salı", "Çarşamba", "Perşembe", "Cuma", "Cumartesi", "Pazar")

private val HICRI_AYLAR = listOf(
    "Muharrem", "Safer", "Rebiü'l-evvel", "Rebiü'l-âhir", "Cemaziyelevvel", "Cemaziyelâhir",
    "Recep", "Şaban", "Ramazan", "Şevval", "Zilkade", "Zilhicce"
)

private const val TODAY_PREFS = "today_prefs"

/**
 * Bugün sekmesi, tek sayfa (kaydırmasız): tarih, günün sözü, günün görevi,
 * günün kıssası ve tarihte bugün. Her bölümün kendi renk şeridi var.
 */
@Composable
fun TodayScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val today = remember { LocalDate.now() }
    val word = remember(today) { DailyRepository.forDate(today) }
    val task = remember(today) { DailyExtrasRepository.taskFor(today) }
    val story = remember(today) { DailyExtrasRepository.storyFor(today) }
    val event = remember(today) { DailyExtrasRepository.historyFor(today) }
    val hijri = remember(today) { HijrahDate.from(today) }
    val taskKey = "task_done_$today"
    var taskDone by rememberSaveable(taskKey) { mutableStateOf(loadTaskDone(context, taskKey)) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Tarih: tek satır, sade
        Text(
            text = "${today.dayOfMonth} ${MILADI_AYLAR[today.monthValue - 1]} ${today.year}, ${GUNLER[today.dayOfWeek.value - 1]}" +
                "  ·  ${hijri.get(ChronoField.DAY_OF_MONTH)} ${HICRI_AYLAR[hijri.get(ChronoField.MONTH_OF_YEAR) - 1]} ${hijri.get(ChronoField.YEAR)}",
            fontSize = 12.sp,
            color = TextSecondary,
            textAlign = TextAlign.Center
        )

        // Günün sözü: en üstte, en belirgin kart
        Surface(
            shape = RoundedCornerShape(AppStyle.CardRadius),
            color = CardBackground,
            border = BorderStroke(1.5.dp, PrimaryNeon.copy(alpha = 0.6f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.verticalGradient(listOf(PrimaryNeon.copy(alpha = 0.25f), Color.Transparent)))
                    .padding(horizontal = 20.dp, vertical = 16.dp)
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                    Text(text = "GÜNÜN SÖZÜ", fontSize = 11.sp, color = GoldYellow, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "“${noOrphans(word.text)}”",
                        fontSize = 19.sp,
                        lineHeight = 27.sp,
                        fontWeight = FontWeight.Medium,
                        color = TextPrimary,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(text = word.source, fontSize = 12.sp, color = TextSecondary, textAlign = TextAlign.Center)
                }
            }
        }

        // Bugünün görevi: tek satır, dokununca işaretlenir
        SectionCard(title = "BUGÜNÜN GÖREVİ", accent = GoldYellow) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        taskDone = !taskDone
                        saveTaskDone(context, taskKey, taskDone)
                    }
            ) {
                Icon(
                    imageVector = if (taskDone) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                    contentDescription = null,
                    tint = if (taskDone) GoldYellow else TextSecondary,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = noOrphans(task.text),
                    fontSize = 14.sp,
                    lineHeight = 21.sp,
                    fontWeight = FontWeight.Medium,
                    color = if (taskDone) TextSecondary else TextPrimary
                )
            }
        }

        // Günün kıssası
        SectionCard(title = "GÜNÜN KISSASI", accent = PrimaryLight) {
            Text(text = story.title, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
            Spacer(modifier = Modifier.height(6.dp))
            Text(text = noOrphans(story.text), fontSize = 13.sp, lineHeight = 20.sp, color = TextPrimary.copy(alpha = 0.9f))
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = "Kaynak: ${story.source}", fontSize = 11.sp, color = TextSecondary)
        }

        // Tarihte bugün: sadece kaydı olan günlerde
        if (event != null) {
            SectionCard(title = "TARİHTE BUGÜN · ${event.year}", accent = AccentCyan) {
                Text(
                    text = noOrphans(event.text),
                    fontSize = 14.sp,
                    lineHeight = 21.sp,
                    color = TextPrimary.copy(alpha = 0.9f)
                )
            }
        }
    }
}

/**
 * Satır sonunda tek başına kalan çok kısa kelimeleri (O, a, ve gibi) sonraki kelimeyle
 * bağlar: "O ona" bir arada kalır, "O" satır sonunda yalnız durmaz.
 */
private fun noOrphans(text: String): String =
    text.replace(Regex("(?<=\\s)(\\p{L}{1,2})\\s"), "$1 ")

private fun loadTaskDone(context: Context, key: String): Boolean = try {
    context.getSharedPreferences(TODAY_PREFS, Context.MODE_PRIVATE).getBoolean(key, false)
} catch (e: Exception) {
    false
}

private fun saveTaskDone(context: Context, key: String, done: Boolean) {
    try {
        context.getSharedPreferences(TODAY_PREFS, Context.MODE_PRIVATE).edit().putBoolean(key, done).apply()
    } catch (e: Exception) {
        e.printStackTrace()
    }
}
