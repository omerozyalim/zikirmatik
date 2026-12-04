package com.example.counter.tasks

import androidx.compose.runtime.Composable
import com.example.counter.model.PresetDhikrRepository
import com.example.counter.res.Res
import org.jetbrains.compose.resources.stringResource

/** Görevin ekranda görünen adı (hazır zikrin adı ya da kullanıcının yazdığı ad). */
@Composable
fun taskTitle(task: DhikrTask): String {
    val preset = PresetDhikrRepository.presets.find { it.id == task.presetId }
    return preset?.let { stringResource(it.titleRes) } ?: task.customName.orEmpty()
}
