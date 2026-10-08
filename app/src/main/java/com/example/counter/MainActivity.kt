package com.example.counter

import android.content.Context
import android.os.Build
import android.os.Bundle
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.counter.model.PresetDhikrRepository
import com.example.counter.ui.RecommendedDhikrSheet
import com.example.counter.ui.theme.CardBackground
import com.example.counter.ui.theme.CounterTheme
import com.example.counter.ui.theme.DangerRed
import com.example.counter.ui.theme.DarkBackground
import com.example.counter.ui.theme.GoldYellow
import com.example.counter.ui.theme.TextPrimary
import com.example.counter.ui.theme.TextSecondary
import java.text.NumberFormat
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CounterTheme {
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    containerColor = DarkBackground
                ) { innerPadding ->
                    CounterScreen(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}

/**
 * Hedefe ulaşıldığında telefonun hafifçe titremesini sağlayan fonksiyon.
 * Normal basışlarda titreşim çalışmaz, sadece hedef değere ulaşıldığında tetiklenir.
 */
fun triggerMilestoneVibration(context: Context) {
    try {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vibratorManager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
            val vibrator = vibratorManager?.defaultVibrator
            // Hafif ve hoş bir titreşim (200 milisaniye)
            val vibrationEffect = VibrationEffect.createOneShot(200, 160)
            vibrator?.vibrate(vibrationEffect)
        } else {
            @Suppress("DEPRECATION")
            val vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val vibrationEffect = VibrationEffect.createOneShot(200, VibrationEffect.DEFAULT_AMPLITUDE)
                vibrator?.vibrate(vibrationEffect)
            } else {
                @Suppress("DEPRECATION")
                vibrator?.vibrate(200)
            }
        }
    } catch (e: Exception) {
        e.printStackTrace()
    }
}

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun CounterScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current

    // Sayaç değeri, hedef sayısı ve seçili tavsiye edilen tesbih (ekran döndürmesinde korunur)
    var count by rememberSaveable { mutableIntStateOf(0) }
    var targetGoal by rememberSaveable { mutableIntStateOf(100) }
    var selectedDhikrId by rememberSaveable { mutableStateOf<String?>(null) }

    val selectedDhikr = remember(selectedDhikrId) {
        PresetDhikrRepository.presets.find { it.id == selectedDhikrId }
    }

    // Dialog & BottomSheet görünürlük durumları
    var showResetDialog by remember { mutableStateOf(false) }
    var showGoalDialog by remember { mutableStateOf(false) }
    var showRecommendedSheet by remember { mutableStateOf(false) }

    // Binlik ayraçlı sayı formatlayıcı (Örn: 1.000)
    val numberFormatter = remember { NumberFormat.getInstance(Locale("tr", "TR")) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // 1. Üst Bar: Başlık, Hedef Seçim Butonu ve Küçük Sıfırlama Butonu
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(top = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Sayaç",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )

                // Hedef Ayarı Açılır Popup Butonu
                Surface(
                    onClick = { showGoalDialog = true },
                    shape = RoundedCornerShape(10.dp),
                    color = CardBackground,
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.12f)),
                    modifier = Modifier.padding(top = 4.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Tune,
                            contentDescription = "Hedef Ayarla",
                            tint = TextSecondary,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.size(6.dp))
                        Text(
                            text = "Hedef: ${numberFormatter.format(targetGoal)}",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            color = TextPrimary
                        )
                    }
                }
            }

            // Küçük Sıfırlama Tuşu
            FilledTonalButton(
                onClick = { showResetDialog = true },
                colors = ButtonDefaults.filledTonalButtonColors(
                    containerColor = DangerRed.copy(alpha = 0.15f),
                    contentColor = DangerRed
                ),
                shape = RoundedCornerShape(12.dp),
                contentPadding = ButtonDefaults.ButtonWithIconContentPadding
            ) {
                Icon(
                    imageVector = Icons.Default.Refresh,
                    contentDescription = "Sıfırla",
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.size(6.dp))
                Text(
                    text = "Sıfırla",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // 2. Tavsiye Edilen Tesbihler Butonu veya Seçili Tesbih Kartı (Ekranın Üstü)
        if (selectedDhikr == null) {
            // Tavsiye Edilen Tesbihler Seçim Butonu
            Surface(
                onClick = { showRecommendedSheet = true },
                shape = RoundedCornerShape(16.dp),
                color = CardBackground,
                border = BorderStroke(
                    1.dp,
                    Brush.horizontalGradient(
                        listOf(Color(0xFF6C5CE7), GoldYellow.copy(alpha = 0.6f))
                    )
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF6C5CE7).copy(alpha = 0.25f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = null,
                                tint = GoldYellow,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "Tavsiye Edilen Tesbihler",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                            Text(
                                text = "Zenginlik, Sağlık, Tövbe ve fazlası...",
                                fontSize = 12.sp,
                                color = TextSecondary
                            )
                        }
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = "Listeyi Aç",
                        tint = TextSecondary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        } else {
            // Seçili Tesbih Gösterim Kartı (Ekranın üstünde çekilecek tesbih ve otomatik hedef bilgisi)
            val tagColor = Color(selectedDhikr.tagColorHex)
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = CardBackground,
                border = BorderStroke(1.2.dp, tagColor.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    // Üst Satır: Kategori Rozeti + Değiştir Butonu + Kapat Butonu
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                color = tagColor.copy(alpha = 0.2f),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = selectedDhikr.category.uppercase(),
                                    color = tagColor,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = selectedDhikr.title,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = TextPrimary
                            )
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                onClick = { showRecommendedSheet = true },
                                shape = RoundedCornerShape(8.dp),
                                color = Color.White.copy(alpha = 0.08f)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.SwapHoriz,
                                        contentDescription = "Değiştir",
                                        tint = TextSecondary,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "Değiştir",
                                        fontSize = 11.sp,
                                        color = TextSecondary,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.width(6.dp))

                            IconButton(
                                onClick = { selectedDhikrId = null },
                                modifier = Modifier.size(26.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Kapat",
                                    tint = TextSecondary,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Çekilecek Tesbih / Zikir Cümlesi
                    Text(
                        text = selectedDhikr.dhikrText,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = TextPrimary,
                        textAlign = TextAlign.Start,
                        lineHeight = 26.sp
                    )

                    if (selectedDhikr.meaning.isNotBlank()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "“${selectedDhikr.meaning}”",
                            fontSize = 12.sp,
                            color = TextSecondary,
                            lineHeight = 16.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // İlerleme ve Kalan Adet
                    val progress = (count.toFloat() / targetGoal.coerceAtLeast(1)).coerceIn(0f, 1f)
                    val remaining = (targetGoal - count).coerceAtLeast(0)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Hedef: ${numberFormatter.format(targetGoal)}",
                            fontSize = 12.sp,
                            color = GoldYellow,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (remaining > 0) "Kalan: ${numberFormatter.format(remaining)}" else "Tamamlandı! 🎉",
                            fontSize = 12.sp,
                            color = if (remaining == 0) GoldYellow else TextSecondary,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp)),
                        color = tagColor,
                        trackColor = Color.White.copy(alpha = 0.1f)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // 3. Sayaç Göstergesi ve Başarı Rozeti
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Hedefe ulaşıldığında gösterilen tebrik rozeti
            AnimatedVisibility(
                visible = count >= targetGoal && targetGoal > 0,
                enter = fadeIn() + scaleIn(),
                exit = fadeOut() + scaleOut()
            ) {
                Surface(
                    color = GoldYellow.copy(alpha = 0.18f),
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier.padding(bottom = 12.dp)
                ) {
                    val celebrationText = if (selectedDhikr != null) {
                        "🎉 ${selectedDhikr.title} Tamamlandı!"
                    } else {
                        "🎉 ${numberFormatter.format(targetGoal)} Hedefine Ulaşıldı!"
                    }
                    Text(
                        text = celebrationText,
                        color = GoldYellow,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                    )
                }
            }

            // Sayı Ekranı
            Text(
                text = numberFormatter.format(count),
                fontSize = when {
                    count >= 100000 -> 54.sp
                    count >= 10000 -> 66.sp
                    else -> 80.sp
                },
                fontWeight = FontWeight.Black,
                color = if (count == targetGoal && targetGoal > 0) GoldYellow else TextPrimary,
                letterSpacing = (-2).sp,
                textAlign = TextAlign.Center
            )

            Text(
                text = if (selectedDhikr != null) "Çekilen Zikir Sayısı" else if (count == 0) "Saymak için butona dokunun" else "Toplam Tıklama",
                fontSize = 14.sp,
                color = TextSecondary,
                textAlign = TextAlign.Center
            )
        }

        Spacer(modifier = Modifier.height(30.dp))

        // 4. EKRANIN ORTASINDA: BÜYÜK RENKSİZ TUŞ (+1)
        BigCountButton(
            onClick = {
                val nextCount = count + 1
                count = nextCount

                // Normal basışlarda titreşim yok, sadece hedefte titrer
                if (targetGoal > 0 && nextCount == targetGoal) {
                    triggerMilestoneVibration(context)
                }
            }
        )

        Spacer(modifier = Modifier.weight(1f))
    }

    // Tavsiye Edilen Tesbihler Menüsü (Bottom Sheet)
    if (showRecommendedSheet) {
        RecommendedDhikrSheet(
            selectedDhikrId = selectedDhikrId,
            onDhikrSelected = { dhikr ->
                selectedDhikrId = dhikr.id
                targetGoal = dhikr.targetCount
                count = 0
                showRecommendedSheet = false
            },
            onDismiss = {
                showRecommendedSheet = false
            }
        )
    }

    // Hedef Belirleme Popup / Ayar Diyaloğu
    if (showGoalDialog) {
        GoalSettingsDialog(
            currentGoal = targetGoal,
            onDismiss = { showGoalDialog = false },
            onGoalSelected = { newGoal ->
                targetGoal = newGoal
                showGoalDialog = false
            }
        )
    }

    // Sıfırlama Onay İletişim Kutusu (AlertDialog)
    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            icon = {
                Icon(
                    imageVector = Icons.Default.WarningAmber,
                    contentDescription = null,
                    tint = DangerRed,
                    modifier = Modifier.size(32.dp)
                )
            },
            title = {
                Text(
                    text = "Sayacı Sıfırla",
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
            },
            text = {
                Text(
                    text = "Sayacı sıfırlamak istediğinize emin misiniz? Bu işlem geri alınamaz.",
                    color = TextSecondary,
                    fontSize = 15.sp
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        count = 0
                        showResetDialog = false
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = DangerRed)
                ) {
                    Text(
                        text = "Evet, Sıfırla",
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showResetDialog = false },
                    colors = ButtonDefaults.textButtonColors(contentColor = TextSecondary)
                ) {
                    Text(text = "Vazgeç")
                }
            },
            containerColor = CardBackground,
            shape = RoundedCornerShape(24.dp)
        )
    }
}

/**
 * Hedef Sayı Ayarlama Popup Diyaloğu
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GoalSettingsDialog(
    currentGoal: Int,
    onDismiss: () -> Unit,
    onGoalSelected: (Int) -> Unit
) {
    var customGoalText by remember { mutableStateOf(currentGoal.toString()) }
    val quickGoals = listOf(33, 99, 100, 500, 1000, 3000, 5000, 10000)

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = Icons.Default.Flag,
                contentDescription = null,
                tint = TextPrimary,
                modifier = Modifier.size(32.dp)
            )
        },
        title = {
            Text(
                text = "Titreşim Hedefi Belirle",
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
        },
        text = {
            Column {
                Text(
                    text = "Sayaç bu sayıya ulaştığında telefonunuz hafifçe titreyecektir.",
                    color = TextSecondary,
                    fontSize = 14.sp
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Hızlı Seçim:",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TextSecondary
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Hızlı Seçim Butonları
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    quickGoals.forEach { goal ->
                        val isSelected = customGoalText == goal.toString()
                        Surface(
                            onClick = {
                                customGoalText = goal.toString()
                            },
                            shape = RoundedCornerShape(8.dp),
                            color = if (isSelected) Color.White.copy(alpha = 0.2f) else CardBackground,
                            border = androidx.compose.foundation.BorderStroke(
                                1.dp,
                                if (isSelected) Color.White else Color.White.copy(alpha = 0.15f)
                            )
                        ) {
                            Text(
                                text = NumberFormat.getInstance(Locale("tr", "TR")).format(goal),
                                color = TextPrimary,
                                fontSize = 13.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Özel Sayı Girme Alanı
                OutlinedTextField(
                    value = customGoalText,
                    onValueChange = { input ->
                        if (input.all { it.isDigit() } && input.length <= 7) {
                            customGoalText = input
                        }
                    },
                    label = { Text("Hedef Sayı") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color.White.copy(alpha = 0.8f),
                        unfocusedBorderColor = TextSecondary.copy(alpha = 0.4f),
                        focusedLabelColor = TextPrimary,
                        cursorColor = TextPrimary,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val parsed = customGoalText.toIntOrNull()
                    if (parsed != null && parsed > 0) {
                        onGoalSelected(parsed)
                    } else {
                        onDismiss()
                    }
                },
                colors = ButtonDefaults.textButtonColors(contentColor = TextPrimary)
            ) {
                Text(
                    text = "Kaydet",
                    fontWeight = FontWeight.Bold
                )
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                colors = ButtonDefaults.textButtonColors(contentColor = TextSecondary)
            ) {
                Text(text = "Vazgeç")
            }
        },
        containerColor = CardBackground,
        shape = RoundedCornerShape(24.dp)
    )
}

/**
 * Ekranda yer alan BÜYÜK RENKSİZ / Sade ve şık artırma butonu.
 */
@Composable
fun BigCountButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    // Tuşa basıldığında yumuşak yaylanma animasyonu
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.92f else 1.0f,
        animationSpec = spring(dampingRatio = 0.55f, stiffness = 450f),
        label = "ButtonScaleAnimation"
    )

    Box(
        modifier = modifier
            .scale(scale)
            .size(220.dp)
            .clip(CircleShape)
            .background(Color.White.copy(alpha = 0.05f))
            .border(
                width = 2.dp,
                color = if (isPressed) Color.White.copy(alpha = 0.35f) else Color.White.copy(alpha = 0.16f),
                shape = CircleShape
            )
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        // İç halka ve sade ikon / metin
        Box(
            modifier = Modifier
                .size(190.dp)
                .clip(CircleShape)
                .background(
                    if (isPressed) Color.White.copy(alpha = 0.08f) else Color.White.copy(alpha = 0.02f)
                )
                .border(
                    width = 1.dp,
                    color = Color.White.copy(alpha = 0.08f),
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Default.TouchApp,
                    contentDescription = "Artır",
                    tint = TextPrimary.copy(alpha = 0.9f),
                    modifier = Modifier.size(56.dp)
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "+1",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary.copy(alpha = 0.9f)
                )
            }
        }
    }
}
