package com.vatoo.erick

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.vatoo.erick.shared.HapticLevel
import com.vatoo.erick.shared.HapticType

/** "Customize Haptics": opens and closes one row of strengths for each type of action. */
@Composable
internal fun HapticLevelSettings(
    levels: Map<HapticType, HapticLevel>,
    onLevelChange: (HapticType, HapticLevel) -> Unit,
    onReset: () -> Unit
) {
    val appLanguage = LocalAppLanguageKey.current
    fun t(english: String): String = erickText(appLanguage, english)
    val context = LocalContext.current
    val vibrator = remember(context) { context.phoneVibrator() }
    var expanded by remember { mutableStateOf(false) }
    val rotationAngle by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        label = "haptics chevron"
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { expanded = !expanded }
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = t("Customize Haptics"),
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.weight(1f)
        )
        Icon(
            imageVector = Icons.Default.ExpandMore,
            contentDescription = if (expanded) t("Collapse") else t("Expand"),
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.rotate(rotationAngle)
        )
    }

    AnimatedVisibility(visible = expanded) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            HapticType.entries.forEach { type ->
                HapticLevelRow(
                    typeLabel = t(type.textKey),
                    levelLabel = { t(it.textKey) },
                    selected = levels[type] ?: type.defaultLevel,
                    onSelect = { level ->
                        vibrator.play(type.pattern(level))
                        onLevelChange(type, level)
                    }
                )
            }
            TextButton(onClick = onReset) {
                Text(t("Reset to Defaults"))
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun HapticLevelRow(
    typeLabel: String,
    levelLabel: (HapticLevel) -> String,
    selected: HapticLevel,
    onSelect: (HapticLevel) -> Unit
) {
    val shape = RoundedCornerShape(8.dp)

    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(text = typeLabel, style = MaterialTheme.typography.bodyMedium)
        // Four equal choices in one line; a large system font moves the last ones to a second line instead of cutting them
        FlowRow(
            modifier = Modifier
                .fillMaxWidth()
                .selectableGroup(),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            HapticLevel.entries.forEach { level ->
                val isSelected = level == selected
                val label = levelLabel(level)
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .clip(shape)
                        .background(
                            if (isSelected) MaterialTheme.colorScheme.secondaryContainer
                            else MaterialTheme.colorScheme.surface
                        )
                        .border(1.dp, MaterialTheme.colorScheme.outline, shape)
                        .selectable(selected = isSelected, role = Role.RadioButton) { onSelect(level) }
                        .semantics { contentDescription = "$typeLabel: $label" }
                        .padding(horizontal = 2.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelMedium,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        color = if (isSelected) MaterialTheme.colorScheme.onSecondaryContainer
                        else MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.clearAndSetSemantics { }
                    )
                }
            }
        }
    }
}
