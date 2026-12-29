package com.example.counter.ui

import com.example.counter.QuranFont
import com.example.counter.platform.formatNumber
import com.example.counter.platform.isIosPlatform

import com.example.counter.res.Res
import com.example.counter.res.*

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.border
import androidx.compose.runtime.getValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.foundation.layout.PaddingValues
import com.example.counter.ui.theme.OnAccent
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.example.counter.platform.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.counter.model.PresetDhikr
import com.example.counter.model.PresetDhikrRepository
import com.example.counter.tasks.DhikrTask
import com.example.counter.tasks.taskTitle
import com.example.counter.ui.theme.CardBackground
import com.example.counter.ui.theme.LineColor
import com.example.counter.ui.theme.PrimaryNeon
import com.example.counter.ui.theme.TextPrimary
import com.example.counter.ui.theme.TextSecondary

/**
 * Ana sayfa, zikir seçilmemişken: klasik bir karşılama kartı (Tesbihleri gör)
 * ve altında varsa bugün bitmemiş görevler.
 */
@Composable
fun HomeSuggestions(
    showWelcome: Boolean,
    pendingTasks: List<DhikrTask>,
    onStartTask: (DhikrTask) -> Unit,
    onOpenList: () -> Unit
) {

    Column(Modifier.fillMaxWidth()) {
        if (showWelcome) WelcomeCard(onOpenList)
        // İlk açılış: sağ alttan "Tesbihleri gör" butonuna doğru kıvrılan ok
        if (showWelcome && com.example.counter.Onboarding.pickHint.value) HintArrow()

        if (pendingTasks.isNotEmpty()) {
            Spacer(Modifier.height(16.dp))
            SectionTitle(stringResource(Res.string.home_tasks))
            pendingTasks.forEach { task ->
                Surface(
                    onClick = { onStartTask(task) },
                    shape = RoundedCornerShape(14.dp),
                    color = CardBackground,
                    border = BorderStroke(1.dp, LineColor),
                    modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = taskTitle(task),
                            fontSize = 15.sp,
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = formatNumber(task.currentCount()) + " / " + formatNumber(task.target),
                            fontSize = 13.sp,
                            color = TextSecondary,
                            modifier = Modifier.padding(horizontal = 8.dp)
                        )
                        Icon(Icons.Default.PlayArrow, null, tint = PrimaryNeon, modifier = Modifier.size(22.dp))
                    }
                }
            }
        }
    }
}

/** Büyük Arapça yazı, ince süs çizgisi, başlık ve "Tesbihleri gör" butonu. */
@Composable
private fun WelcomeCard(onOpenList: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = CardBackground,
        border = BorderStroke(1.dp, LineColor),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "سُبْحَانَ اللّٰهِ",
                style = TextStyle(textDirection = TextDirection.Rtl, fontFeatureSettings = "cv62"),
                fontFamily = QuranFont,
                fontSize = 34.sp,
                lineHeight = 54.sp,
                color = TextPrimary,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(10.dp))
            Ornament()
            Spacer(Modifier.height(14.dp))
            Text(
                text = stringResource(Res.string.home_welcome_title),
                fontSize = 21.sp,
                color = TextPrimary
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = stringResource(Res.string.home_welcome_text),
                fontSize = 13.sp,
                lineHeight = 19.sp,
                color = TextSecondary,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(18.dp))
            val hint = com.example.counter.Onboarding.pickHint.value
            val pulse = rememberInfiniteTransition(label = "pickHint")
            val ringAlpha by pulse.animateFloat(
                initialValue = 0.2f, targetValue = 1f,
                animationSpec = infiniteRepeatable(tween(900, easing = FastOutSlowInEasing), RepeatMode.Reverse),
                label = "ringAlpha"
            )
            Button(
                onClick = { com.example.counter.Onboarding.pickDone(); onOpenList() },
                shape = RoundedCornerShape(AppStyle.ButtonRadius),
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryNeon, contentColor = OnAccent),
                contentPadding = PaddingValues(horizontal = 28.dp, vertical = 12.dp),
                modifier = if (hint) Modifier
                    .border(2.dp, com.example.counter.ui.theme.GoldYellow.copy(alpha = ringAlpha), RoundedCornerShape(AppStyle.ButtonRadius))
                    .padding(3.dp)
                else Modifier
            ) {
                Text(stringResource(Res.string.home_welcome_button), fontSize = 15.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

/** Sağ alttan, "Tesbihleri gör" butonuna doğru yukarı çıkan yavaşça yanıp sönen ok. */
@Composable
private fun HintArrow() {
    val pulse = rememberInfiniteTransition(label = "arrow")
    val alpha by pulse.animateFloat(
        initialValue = 0.35f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(900, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "arrowAlpha"
    )
    androidx.compose.foundation.layout.Box(Modifier.fillMaxWidth().height(130.dp)) {
        Canvas(
            Modifier
                .align(Alignment.TopCenter)
                .offset(x = 70.dp, y = (-14).dp)
                .size(width = 140.dp, height = 120.dp)
        ) {
            val w = size.width
            val h = size.height
            val color = com.example.counter.ui.theme.GoldYellow.copy(alpha = alpha)
            val start = Offset(w - 6.dp.toPx(), h)
            val ctrl = Offset(w * 0.12f, h * 0.85f)
            val tip = Offset(w * 0.06f, 8.dp.toPx())
            val path = Path().apply {
                moveTo(start.x, start.y)
                quadraticBezierTo(ctrl.x, ctrl.y, tip.x, tip.y)
            }
            drawPath(path, color, style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round))
            // Ok başı: son yönün tersine ±30°
            val ang = kotlin.math.atan2(tip.y - ctrl.y, tip.x - ctrl.x)
            val len = 14.dp.toPx()
            val spread = 0.52f
            listOf(spread, -spread).forEach { d ->
                val a2 = ang + kotlin.math.PI.toFloat() + d
                drawLine(
                    color,
                    tip,
                    Offset(tip.x + len * kotlin.math.cos(a2), tip.y + len * kotlin.math.sin(a2)),
                    strokeWidth = 3.dp.toPx(), cap = StrokeCap.Round
                )
            }
        }
    }
}

/** ─── ◆ ─── süs çizgisi */
@Composable
private fun Ornament() {
    Canvas(Modifier.size(width = 140.dp, height = 12.dp)) {
        val y = size.height / 2
        val cx = size.width / 2
        val d = 5.dp.toPx()
        val gap = 10.dp.toPx()
        drawLine(LineColor, Offset(0f, y), Offset(cx - gap, y), strokeWidth = 1.5.dp.toPx())
        drawLine(LineColor, Offset(cx + gap, y), Offset(size.width, y), strokeWidth = 1.5.dp.toPx())
        val diamond = Path().apply {
            moveTo(cx, y - d); lineTo(cx + d, y); lineTo(cx, y + d); lineTo(cx - d, y); close()
        }
        drawPath(diamond, PrimaryNeon)
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text = text,
        fontSize = 13.sp,
        fontWeight = FontWeight.Bold,
        color = TextSecondary,
        modifier = Modifier.padding(bottom = 8.dp)
    )
}
