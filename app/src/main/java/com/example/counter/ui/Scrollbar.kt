package com.example.counter.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Listenin sağında ince kaydırma çubuğu: ne kadar aşağı inilebileceği görünsün.
 * Liste ekrana sığıyorsa çizilmez; kaydırırken belirginleşir.
 */
fun Modifier.lazyScrollbar(
    state: LazyListState,
    color: Color,
    width: Dp = 4.dp,
    endPadding: Dp = 6.dp
): Modifier = composed {
    val alpha by animateFloatAsState(if (state.isScrollInProgress) 0.9f else 0.45f, label = "scrollbar")
    drawWithContent {
        drawContent()
        val info = state.layoutInfo
        val total = info.totalItemsCount
        val visible = info.visibleItemsInfo
        if (total == 0 || visible.isEmpty()) return@drawWithContent
        // Liste tamamen sığıyorsa çubuk gerekmez
        val viewport = (info.viewportEndOffset - info.viewportStartOffset).toFloat()
        val first = visible.first()
        val last = visible.last()
        val fits = first.index == 0 && first.offset >= info.viewportStartOffset &&
            last.index == total - 1 && last.offset + last.size <= info.viewportEndOffset
        if (fits) return@drawWithContent

        val avgSize = visible.sumOf { it.size }.toFloat() / visible.size
        val firstFraction = (first.index + (-first.offset + info.viewportStartOffset).coerceAtLeast(0) / first.size.toFloat().coerceAtLeast(1f)) / total
        val visibleFraction = (viewport / (avgSize * total)).coerceIn(0.08f, 1f)
        val h = size.height
        val thumbH = h * visibleFraction
        val top = (firstFraction * h).coerceIn(0f, h - thumbH)
        val w = width.toPx()
        drawRoundRect(
            color = color.copy(alpha = alpha),
            topLeft = Offset(size.width - endPadding.toPx() - w, top),
            size = Size(w, thumbH),
            cornerRadius = CornerRadius(w / 2, w / 2)
        )
    }
}
