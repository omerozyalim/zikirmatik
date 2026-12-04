package com.example.counter.ui

import org.jetbrains.compose.resources.StringResource
import com.example.counter.platform.formatNumber

import com.example.counter.res.Res
import com.example.counter.res.*

import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import org.jetbrains.compose.resources.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.counter.model.PresetDhikr
import com.example.counter.model.PresetDhikrRepository
import com.example.counter.ui.theme.CardBackground
import com.example.counter.ui.theme.DarkBackground
import com.example.counter.ui.theme.GoldYellow
import com.example.counter.ui.theme.PrimaryNeon
import com.example.counter.ui.theme.TextPrimary
import com.example.counter.ui.theme.TextSecondary
import com.example.counter.ui.theme.LineColor
import com.example.counter.ui.theme.SoftFill

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecommendedDhikrSheet(
    sheetState: SheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    selectedDhikrId: String?,
    onDhikrSelected: (PresetDhikr) -> Unit,
    onDismiss: () -> Unit
) {
    val presets = remember { PresetDhikrRepository.presets }
    // Kategoriler string kaynak kimliğiyle tutulur; null = "Tümü"
    val categories: List<StringResource?> = remember {
        listOf<StringResource?>(null) + presets.map { it.categoryRes }.distinct()
    }
    var selectedCategory by remember { mutableStateOf<StringResource?>(null) }

    val filteredPresets = remember(selectedCategory) {
        if (selectedCategory == null) presets
        else presets.filter { it.categoryRes == selectedCategory }
    }


    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = DarkBackground,
        dragHandle = { Spacer(modifier = Modifier.height(16.dp)) },
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        // Kaydırarak kapanmasın (yanlışlıkla çıkılmasın): listenin en üstünde aşağı çekmek ve
        // başlıktan sürüklemek sayfaya iletilmez. Kapatmak için ✕ ya da telefonun geri tuşu.
        val blockSheetDrag = remember {
            object : androidx.compose.ui.input.nestedscroll.NestedScrollConnection {
                override fun onPostScroll(
                    consumed: androidx.compose.ui.geometry.Offset,
                    available: androidx.compose.ui.geometry.Offset,
                    source: androidx.compose.ui.input.nestedscroll.NestedScrollSource
                ) = available
                override suspend fun onPostFling(
                    consumed: androidx.compose.ui.unit.Velocity,
                    available: androidx.compose.ui.unit.Velocity
                ) = available
            }
        }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .nestedScroll(blockSheetDrag)
                .pointerInput(Unit) {
                    detectVerticalDragGestures { change, _ -> change.consume() }
                }
                // Başlık üst kenara yapışmasın: azıcık boşluk
                .padding(top = 26.dp, bottom = 28.dp)
        ) {
            // Başlık Çubuğu
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.linearGradient(
                                    listOf(PrimaryNeon, PrimaryNeon)
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = null,
                            tint = com.example.counter.ui.theme.OnAccent,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = stringResource(Res.string.recommended_title),
                            fontSize = 19.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        Text(
                            text = stringResource(Res.string.sheet_subtitle),
                            fontSize = 13.sp,
                            color = TextSecondary
                        )
                    }
                }

                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(SoftFill)
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = stringResource(Res.string.cd_close),
                        tint = TextSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Kategori Filtre Butonları (Yatay Kaydırılabilir)
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 24.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(categories.size) { index ->
                    val cat = categories[index]
                    val isSelected = cat == selectedCategory
                    Surface(
                        onClick = { selectedCategory = cat },
                        shape = RoundedCornerShape(12.dp),
                        color = if (isSelected) PrimaryNeon else CardBackground,
                        border = BorderStroke(
                            1.dp,
                            if (isSelected) PrimaryNeon else LineColor
                        )
                    ) {
                        Text(
                            text = stringResource(cat ?: Res.string.category_all),
                            fontSize = 13.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = if (isSelected) com.example.counter.ui.theme.OnAccent else TextSecondary,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Tesbih Kartları Listesi
            val listState = androidx.compose.foundation.lazy.rememberLazyListState()
            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxWidth().lazyScrollbar(listState, TextSecondary),
                contentPadding = PaddingValues(horizontal = 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(filteredPresets, key = { it.id }) { dhikr ->
                    DhikrListCard(
                        dhikr = dhikr,
                        isCurrentlyActive = dhikr.id == selectedDhikrId,
                        targetText = stringResource(Res.string.count_unit, formatNumber(dhikr.targetCount)),
                        onClick = { onDhikrSelected(dhikr) }
                    )
                }
            }
        }
    }
}

/**
 * Listedeki tek bir tesbih kartı: başlık + adet, Arapça metin, okunuşu ve kısa açıklama.
 * Uzun metinler kısaltılır; tam metin seçildikten sonra ana ekranda görünür.
 */
@Composable
private fun DhikrListCard(
    dhikr: PresetDhikr,
    isCurrentlyActive: Boolean,
    targetText: String,
    onClick: () -> Unit
) {
    val tagColor = PrimaryNeon
    val transliteration = stringResource(dhikr.transliterationRes)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(AppStyle.CardRadius),
        colors = CardDefaults.cardColors(
            containerColor = if (isCurrentlyActive) tagColor.copy(alpha = 0.12f) else CardBackground
        ),
        border = BorderStroke(
            width = if (isCurrentlyActive) 1.5.dp else 1.dp,
            color = if (isCurrentlyActive) tagColor.copy(alpha = 0.7f) else SoftFill
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            // Üst satır: renkli nokta + başlık (+ seçili işareti), sağda hedef adet
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (isCurrentlyActive) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = stringResource(Res.string.cd_selected),
                        tint = tagColor,
                        modifier = Modifier.size(16.dp)
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(tagColor)
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(dhikr.titleRes),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = targetText,
                    color = GoldYellow,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            // Arapça metin listede gösterilmez; seçildikten sonra ana ekrandaki kartta görünür
            if (transliteration.isNotBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = transliteration,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = tagColor,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = stringResource(dhikr.descriptionRes),
                fontSize = 12.sp,
                lineHeight = 16.sp,
                color = TextSecondary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
