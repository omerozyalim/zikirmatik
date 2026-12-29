package com.example.counter.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.foundation.BorderStroke
import androidx.compose.material3.Surface
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.example.counter.ui.theme.DarkBackground
import com.example.counter.ui.theme.PrimaryNeon
/** Menü ikonunun köşesindeki küçük "okunmamış" noktası. */
@Composable
fun UnreadDot(modifier: Modifier = Modifier) {
    Surface(
        shape = CircleShape, color = androidx.compose.ui.graphics.Color(0xFFE53935),
        border = BorderStroke(1.5.dp, DarkBackground),
        modifier = modifier.size(12.dp)
    ) {}
}
