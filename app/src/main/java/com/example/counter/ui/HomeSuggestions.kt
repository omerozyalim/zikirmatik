package com.example.counter.ui

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.counter.R
import com.example.counter.model.PresetDhikr
import com.example.counter.model.PresetDhikrRepository
import com.example.counter.tasks.DhikrTask
import com.example.counter.tasks.taskTitle
import com.example.counter.ui.theme.CardBackground
import com.example.counter.ui.theme.LineColor
import com.example.counter.ui.theme.PrimaryNeon
import com.example.counter.ui.theme.TextPrimary
import com.example.counter.ui.theme.TextSecondary
import java.text.NumberFormat

/** Ana sayfa boşken: bugün bitmemiş görevler; görev yoksa tek satırlık sade yönlendirme. */
@Composable
fun HomeSuggestions(
    pendingTasks: List<DhikrTask>,
    onStartTask: (DhikrTask) -> Unit
) {
    val context = LocalContext.current
    val nf = remember { NumberFormat.getInstance() }

    Column(Modifier.fillMaxWidth().padding(top = 20.dp)) {
        if (pendingTasks.isNotEmpty()) {
            SectionTitle(stringResource(R.string.home_tasks))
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
                            text = taskTitle(context, task),
                            fontSize = 15.sp,
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = nf.format(task.currentCount()) + " / " + nf.format(task.target),
                            fontSize = 13.sp,
                            color = TextSecondary,
                            modifier = Modifier.padding(horizontal = 8.dp)
                        )
                        Icon(Icons.Default.PlayArrow, null, tint = PrimaryNeon, modifier = Modifier.size(22.dp))
                    }
                }
            }
        } else {
            StartHereArrow()
        }
    }
}

/**
 * Yukarıdaki "Tavsiye edilen tesbihler" butonunu gösteren, elle çizilmiş gibi kıvrık ince ok
 * ve "Buradan başla" yazısı. Ok yavaşça yukarı-aşağı süzülür.
 */
@Composable
private fun StartHereArrow() {
    val float = rememberInfiniteTransition(label = "arrow")
    val dy by float.animateFloat(
        initialValue = 0f,
        targetValue = -6f,
        animationSpec = infiniteRepeatable(tween(1400, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "arrowFloat"
    )
    Column(
        modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Canvas(
            modifier = Modifier
                .size(width = 90.dp, height = 84.dp)
                .graphicsLayer { translationY = dy.dp.toPx() }
        ) {
            val w = size.width
            val h = size.height
            val stroke = 2.2.dp.toPx()
            // aşağıdan başlayıp hafif S çizerek yukarı kıvrılan gövde
            val body = Path().apply {
                moveTo(w * 0.30f, h * 0.98f)
                cubicTo(w * 0.05f, h * 0.70f, w * 0.85f, h * 0.55f, w * 0.55f, h * 0.10f)
            }
            drawPath(body, color = PrimaryNeon, style = Stroke(width = stroke, cap = StrokeCap.Round))
            // ok ucu: iki kısa çizgi
            val tip = Offset(w * 0.55f, h * 0.10f)
            drawLine(PrimaryNeon, tip, Offset(w * 0.40f, h * 0.20f), strokeWidth = stroke, cap = StrokeCap.Round)
            drawLine(PrimaryNeon, tip, Offset(w * 0.66f, h * 0.24f), strokeWidth = stroke, cap = StrokeCap.Round)
        }
        Spacer(Modifier.height(6.dp))
        Text(
            text = stringResource(R.string.home_start_here),
            fontSize = 20.sp,
            fontStyle = FontStyle.Italic,
            color = PrimaryNeon
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = stringResource(R.string.home_hint),
            fontSize = 13.sp,
            lineHeight = 19.sp,
            color = TextSecondary,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 24.dp)
        )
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
