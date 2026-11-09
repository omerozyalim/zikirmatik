package com.example.counter.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.counter.ui.theme.CardBackground
import com.example.counter.ui.theme.PrimaryNeon
import com.example.counter.ui.theme.TextPrimary

/*
 * Uygulamanın ortak görünüm kuralları. Rehber, Bugün ve Zikir ekranları bu değerleri kullanır:
 * - Kartların köşe yuvarlaklığı: 20 dp
 * - Kart çerçevesi: kartın kendi rengi, %25 opaklıkla
 * - Her kartın solunda 4 dp'lik renk şeridi; bölümün rengini belirler
 * - Bölüm başlıkları: 11 sp, kalın, büyük harf, kart rengi
 * - Gövde metni: 14 sp, satır aralığı 21 sp
 * - Ana düğme: dolu PrimaryNeon, 52 dp yükseklik, 14 dp köşe
 */
object AppStyle {
    val CardRadius: Dp = 20.dp
    val ButtonRadius: Dp = 14.dp
    val ButtonHeight: Dp = 52.dp
    val BodySize = 14.sp
    val BodyLineHeight = 21.sp
}

/** Renk şeritli, tutarlı bölüm kartı. Tüm ekranlar bunu kullanır. */
@Composable
fun SectionCard(
    title: String,
    accent: Color,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        shape = RoundedCornerShape(AppStyle.CardRadius),
        color = CardBackground,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.25f)),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(modifier = Modifier.height(IntrinsicSize.Min)) {
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .fillMaxHeight()
                    .background(accent)
            )
            Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                Text(text = title, fontSize = 11.sp, color = accent, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
                content()
            }
        }
    }
}

/** Ekranın ana düğmesi: dolu, aynı yükseklik ve köşe. */
@Composable
fun AppPrimaryButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Button(
        onClick = onClick,
        modifier = modifier.fillMaxWidth().height(AppStyle.ButtonHeight),
        shape = RoundedCornerShape(AppStyle.ButtonRadius),
        colors = ButtonDefaults.buttonColors(containerColor = PrimaryNeon)
    ) {
        Text(text = text, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = com.example.counter.ui.theme.OnAccent)
    }
}
