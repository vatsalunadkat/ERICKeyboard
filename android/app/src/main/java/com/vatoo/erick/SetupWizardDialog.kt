package com.vatoo.erick

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.vatoo.erick.shared.SetupWizard
import com.vatoo.erick.shared.SetupWizardController
import com.vatoo.erick.shared.SetupWizardQuestion
import com.vatoo.erick.shared.SetupWizardSettings
import kotlinx.coroutines.flow.first

/** Draws the questions and the summary of the shared [SetupWizard]. [settings] are the stored ones when the wizard opens. */
@Composable
internal fun SetupWizardDialog(
    settings: SetupWizardSettings,
    onDismiss: () -> Unit,
    onApply: (SetupWizardSettings) -> Unit
) {
    val appLanguage = LocalAppLanguageKey.current
    fun t(english: String): String = erickText(appLanguage, english)
    var answers by remember { mutableStateOf(SetupWizard.answersFor(settings)) }
    val recommended = SetupWizard.recommend(answers, settings)
    val changes = SetupWizard.changes(settings, recommended)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(t("Setup Wizard")) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    t("Answer a few questions and ERICK will apply a recommended starting bundle. You can still adjust every setting manually later."),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                SetupWizardQuestion.entries.forEach { question ->
                    Column(
                        modifier = Modifier.selectableGroup(),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(t(question.title), style = MaterialTheme.typography.titleSmall)
                        question.options.forEach { option ->
                            LayoutRadioOption(
                                title = t(option.text),
                                subtitle = null,
                                selected = option in answers,
                                enabled = true,
                                onClick = { answers = answers.choose(option) }
                            )
                        }
                    }
                }

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(t("Settings that change"), style = MaterialTheme.typography.titleSmall)
                        val lines = changes.map { "${t(it.title)}: ${t(it.value)}" }
                            .ifEmpty { listOf(t("Nothing changes: you keep your current settings.")) }
                        lines.forEach { line ->
                            Text(line, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onApply(recommended) }) {
                Text(t("Apply"))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(t("Cancel"))
            }
        }
    )
}

internal suspend fun readSetupWizardSettings(preferences: PreferencesManager) = SetupWizardSettings(
    sixSectionDial = preferences.sixSectionDial.first(),
    inputMode = preferences.inputMode.first(),
    leftHandedMode = preferences.leftHandedMode.first(),
    colorblindMode = preferences.colorblindMode.first(),
    colorPalette = preferences.colorPalette.first(),
    labelSize = preferences.labelSize.first(),
    previewSize = preferences.previewSize.first(),
    highEmphasisPreview = preferences.highEmphasisPreview.first(),
    controller = SetupWizardController(
        deadZone = preferences.controllerDeadZone.first(),
        yAxisInverted = preferences.controllerYAxisInverted.first()
    )
)
