package com.example.counter.ui

import com.example.counter.platform.formatNumber

import androidx.compose.ui.platform.LocalContext

import org.jetbrains.compose.resources.StringResource

import com.example.counter.res.Res
import com.example.counter.res.*

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.counter.group.GroupMember
import com.example.counter.group.GroupTask
import com.example.counter.group.splitShares
import com.example.counter.model.PresetDhikrRepository
import com.example.counter.ui.theme.CardBackground
import com.example.counter.ui.theme.DarkBackground
import com.example.counter.ui.theme.LineColor
import com.example.counter.ui.theme.OnAccent
import com.example.counter.ui.theme.PrimaryNeon
import com.example.counter.ui.theme.TextPrimary
import com.example.counter.ui.theme.TextSecondary

private val HATIM_DAY_OPTIONS = listOf(7, 10, 30, 40)

@Composable
private fun hatimFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedTextColor = TextPrimary,
    unfocusedTextColor = TextPrimary,
    focusedBorderColor = PrimaryNeon,
    unfocusedBorderColor = LineColor,
    cursorColor = PrimaryNeon,
    focusedPlaceholderColor = TextSecondary,
    unfocusedPlaceholderColor = TextSecondary
)

@Composable
private fun hatimChipColors() = FilterChipDefaults.filterChipColors(
    containerColor = Color.Transparent,
    labelColor = TextSecondary,
    selectedContainerColor = PrimaryNeon,
    selectedLabelColor = OnAccent
)

/** "34 × 2 kişi · 33 × 1 kişi" gibi bölüştürme özeti. */
@Composable
internal fun hatimSplitSummary(total: Int, people: Int): String {
    if (people <= 0 || total <= 0) return ""
    val base = total / people
    val extra = total % people
    val parts = buildList {
        if (extra > 0) add(stringResource(Res.string.hatim_preview_part, formatNumber(base + 1), extra))
        if (people - extra > 0 && base > 0) add(stringResource(Res.string.hatim_preview_part, formatNumber(base), people - extra))
    }
    return parts.joinToString(" · ")
}

/**
 * Yöneticinin grup hatmi başlattığı panel: zikir, toplam sayı (zikrin hatim sayısıyla dolar),
 * süre ve gruptaki kişilere nasıl bölüneceğinin önizlemesi.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
internal fun HatimStartSheet(
    memberCount: Int,
    onDismiss: () -> Unit,
    onStart: (presetId: String?, customName: String?, total: Int, days: Int?) -> Unit
) {
    val presets = PresetDhikrRepository.presets
    val firstPreset = presets.firstOrNull { it.hatimCount != null } ?: presets.first()
    var presetId by remember { mutableStateOf(firstPreset.id) }
    var useCustom by remember { mutableStateOf(false) }
    var customName by remember { mutableStateOf("") }
    var totalText by remember { mutableStateOf((firstPreset.hatimCount ?: firstPreset.targetCount).toString()) }
    var days by remember { mutableStateOf<Int?>(null) }
    var pickerOpen by remember { mutableStateOf(false) }

    val preset = presets.first { it.id == presetId }
    val total = totalText.toIntOrNull()?.takeIf { it > 0 }
    val valid = total != null && (!useCustom || customName.isNotBlank()) && memberCount > 0

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = DarkBackground
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(start = 24.dp, end = 24.dp, bottom = 32.dp)
        ) {
            Text(stringResource(Res.string.hatim_dialog_title), fontSize = 22.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
            Text(stringResource(Res.string.hatim_dialog_desc), fontSize = 13.sp, color = TextSecondary)

            EditorLabel(stringResource(Res.string.task_section_dhikr))
            Box {
                Surface(
                    onClick = { pickerOpen = true },
                    shape = RoundedCornerShape(12.dp),
                    color = CardBackground,
                    border = BorderStroke(1.dp, LineColor),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(Modifier.padding(horizontal = 16.dp, vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = if (useCustom) stringResource(Res.string.task_dhikr_custom_selected) else stringResource(preset.titleRes),
                            fontSize = 16.sp, color = TextPrimary, modifier = Modifier.weight(1f),
                            maxLines = 1, overflow = TextOverflow.Ellipsis
                        )
                        Icon(Icons.Default.ArrowDropDown, null, tint = TextSecondary)
                    }
                }
                DropdownMenu(expanded = pickerOpen, onDismissRequest = { pickerOpen = false }, containerColor = CardBackground) {
                    presets.forEach { p ->
                        DropdownMenuItem(
                            text = {
                                Column {
                                    Text(stringResource(p.titleRes), color = TextPrimary)
                                    p.hatimCount?.let {
                                        Text(
                                            stringResource(if (p.hatimSuggested) Res.string.hatim_suggested_count else Res.string.hatim_known_count, formatNumber(it)),
                                            fontSize = 12.sp, color = TextSecondary
                                        )
                                    }
                                }
                            },
                            onClick = {
                                pickerOpen = false
                                useCustom = false
                                presetId = p.id
                                totalText = (p.hatimCount ?: p.targetCount).toString()
                            }
                        )
                    }
                    DropdownMenuItem(
                        text = { Text(stringResource(Res.string.task_dhikr_custom), color = PrimaryNeon, fontWeight = FontWeight.SemiBold) },
                        leadingIcon = { Icon(Icons.Default.Add, null, tint = PrimaryNeon) },
                        onClick = { pickerOpen = false; useCustom = true }
                    )
                }
            }
            if (useCustom) {
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = customName,
                    onValueChange = { customName = it.take(60) },
                    placeholder = { Text(stringResource(Res.string.task_custom_hint)) },
                    singleLine = true,
                    colors = hatimFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            EditorLabel(stringResource(Res.string.hatim_total_label))
            OutlinedTextField(
                value = totalText,
                onValueChange = { v -> totalText = v.filter { it.isDigit() }.take(7) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                colors = hatimFieldColors(),
                modifier = Modifier.fillMaxWidth()
            )
            if (!useCustom) preset.hatimCount?.let {
                Text(stringResource(if (preset.hatimSuggested) Res.string.hatim_suggested_count else Res.string.hatim_known_count, formatNumber(it)), fontSize = 12.sp, color = TextSecondary,
                    modifier = Modifier.padding(top = 4.dp))
            }

            EditorLabel(stringResource(Res.string.hatim_days_label))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = days == null, onClick = { days = null },
                    label = { Text(stringResource(Res.string.duration_unlimited)) }, colors = hatimChipColors()
                )
                HATIM_DAY_OPTIONS.forEach { d ->
                    FilterChip(
                        selected = days == d, onClick = { days = d },
                        label = { Text(pluralStringResource(Res.plurals.n_days, d, d)) }, colors = hatimChipColors()
                    )
                }
            }

            // Önizleme: kaç kişiye nasıl bölünecek
            if (total != null) {
                Spacer(Modifier.height(16.dp))
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = CardBackground,
                    border = BorderStroke(1.dp, LineColor),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(Modifier.padding(14.dp)) {
                        Text(
                            stringResource(Res.string.hatim_preview, memberCount),
                            fontSize = 13.sp, fontWeight = FontWeight.Bold, color = TextPrimary
                        )
                        Text(hatimSplitSummary(total, memberCount), fontSize = 15.sp, color = PrimaryNeon, fontWeight = FontWeight.SemiBold)
                        days?.let { d ->
                            val perPerson = (total + memberCount - 1) / memberCount
                            Text(
                                stringResource(Res.string.hatim_daily_need, formatNumber((perPerson + d - 1) / d)),
                                fontSize = 13.sp, color = TextSecondary
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(20.dp))
            Button(
                onClick = {
                    if (total != null) onStart(if (useCustom) null else presetId, if (useCustom) customName.trim() else null, total, days)
                },
                enabled = valid,
                shape = RoundedCornerShape(AppStyle.ButtonRadius),
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryNeon, contentColor = OnAccent),
                modifier = Modifier.fillMaxWidth().height(50.dp)
            ) { Text(stringResource(Res.string.hatim_start), fontWeight = FontWeight.Bold) }
        }
    }
}

/**
 * Yönetici payları elle düzenler. Toplam değişmez: paylar toplamı başlangıçtaki toplama eşit olmalı.
 * Listede o an gruptaki herkes görünür; payı 0 olan kişiye görev düşmez.
 */
@Composable
internal fun HatimSharesDialog(
    task: GroupTask,
    members: List<GroupMember>,
    onDismiss: () -> Unit,
    onSave: (Map<String, Int>) -> Unit
) {
    val required = task.shares.values.sum()
    val texts = remember {
        mutableStateMapOf<String, String>().apply {
            members.forEach { m -> put(m.uid, (task.shares[m.uid] ?: 0).toString()) }
        }
    }
    val values = members.associate { it.uid to (texts[it.uid]?.toIntOrNull() ?: 0) }
    val sum = values.values.sum()
    // Gruptan ayrılanların payı listede görünmez; onlarınki de toplama dahil edilir
    val goneSum = task.shares.filterKeys { uid -> members.none { it.uid == uid } }.values.sum()
    val ok = sum + goneSum == required

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(Res.string.hatim_edit_shares), color = TextPrimary, fontWeight = FontWeight.Bold) },
        text = {
            Column(Modifier.heightIn(max = 420.dp).verticalScroll(rememberScrollState())) {
                members.forEach { m ->
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 4.dp)) {
                        Text(m.name, color = TextPrimary, fontSize = 15.sp, modifier = Modifier.weight(1f),
                            maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Spacer(Modifier.width(8.dp))
                        OutlinedTextField(
                            value = texts[m.uid].orEmpty(),
                            onValueChange = { v -> texts[m.uid] = v.filter { it.isDigit() }.take(7) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            colors = hatimFieldColors(),
                            modifier = Modifier.width(110.dp)
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    stringResource(Res.string.hatim_shares_sum, formatNumber(sum + goneSum), formatNumber(required)),
                    color = if (ok) PrimaryNeon else Color(0xFFB3261E), fontWeight = FontWeight.SemiBold, fontSize = 14.sp
                )
                if (!ok) {
                    Text(stringResource(Res.string.hatim_shares_mismatch, formatNumber(required)), color = TextSecondary, fontSize = 12.sp)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val gone = task.shares.filterKeys { uid -> members.none { it.uid == uid } }
                onSave(gone + values)
            }, enabled = ok) {
                Text(stringResource(Res.string.save), color = if (ok) PrimaryNeon else TextSecondary, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(Res.string.cancel), color = TextSecondary) } },
        containerColor = CardBackground
    )
}

/** Yeniden dağıtımda kimin ne kadar alacağının önizlemesi (onay penceresi için). */
internal fun redistributePreview(task: GroupTask, members: List<GroupMember>): Pair<Int, Int> {
    var eligible = members.filter { !it.completed(task) }
    if (eligible.isEmpty()) eligible = members
    val remaining = task.hatimRemaining.coerceAtMost(Int.MAX_VALUE.toLong()).toInt()
    return remaining to splitShares(remaining, eligible.map { it.uid }).size
}
