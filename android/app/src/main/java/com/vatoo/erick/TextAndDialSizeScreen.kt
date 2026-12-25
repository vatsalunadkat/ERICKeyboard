package com.vatoo.erick

import android.content.res.Configuration
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.vatoo.erick.shared.CustomLayout
import com.vatoo.erick.shared.DialSizePreset
import com.vatoo.erick.shared.KeyboardHeightScale
import com.vatoo.erick.shared.KeyboardLanguageProfiles
import com.vatoo.erick.shared.LayoutType
import com.vatoo.erick.shared.TextSizePreset
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TextAndDialSizeScreen(
    preferencesManager: PreferencesManager,
    customLayouts: List<CustomLayout>,
    onBack: () -> Unit
) {
    val appLanguage = LocalAppLanguageKey.current
    fun t(english: String): String = erickText(appLanguage, english)
    val scope = rememberCoroutineScope()
    val labelSize by preferencesManager.labelSize.collectAsState(initial = TextSizePreset.DEFAULT)
    val previewSize by preferencesManager.previewSize.collectAsState(initial = TextSizePreset.DEFAULT)
    val dialSize by preferencesManager.dialSize.collectAsState(initial = DialSizePreset.DEFAULT)
    val highEmphasis by preferencesManager.highEmphasisPreview.collectAsState(initial = false)
    val isLandscape = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE

    BackHandler(onBack = onBack)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(recoverableEnglishTitle(appLanguage, "Text and Dial Size")) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = t("Back"))
                    }
                }
            )
        }
    ) { paddingValues ->
        val preview = @Composable { modifier: Modifier ->
            KeyboardPreview(
                preferencesManager = preferencesManager,
                customLayouts = customLayouts,
                labelSize = labelSize,
                previewSize = previewSize,
                dialSize = dialSize,
                highEmphasis = highEmphasis,
                modifier = modifier
            )
        }
        val settings = @Composable { modifier: Modifier ->
            Column(
                modifier = modifier
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    t("Touch the dials to try them. Nothing is typed."),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.fillMaxWidth()
                )

                SizeCard(
                    title = t("Label Size"),
                    description = t("Larger letters and action names on the dials. A label grows only as far as its segment allows."),
                    options = textSizeOptions(::t),
                    selected = labelSize,
                    onSelect = { scope.launch { preferencesManager.setLabelSize(it) } }
                )
                SizeCard(
                    title = t("Preview and Suggestion Size"),
                    description = t("Larger characters and words in the top bar. The bar keeps its height, so a long word grows less."),
                    options = textSizeOptions(::t),
                    selected = previewSize,
                    onSelect = { scope.launch { preferencesManager.setPreviewSize(it) } }
                )
                SizeCard(
                    title = t("Dial Size"),
                    description = t("Larger dials to aim at. They use the empty space around them, and the keyboard keeps its height."),
                    options = listOf(
                        DialSizePreset.DEFAULT to t("Default"),
                        DialSizePreset.LARGE to t("Large"),
                        DialSizePreset.MAXIMUM to t("Maximum")
                    ),
                    selected = dialSize,
                    onSelect = { scope.launch { preferencesManager.setDialSize(it) } },
                    note = t("For the largest targets, turn on 6-Section Dial Mode. Its segments are larger than a dial size can make them.")
                )
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                        SettingToggle(
                            title = t("High Emphasis Preview"),
                            checked = highEmphasis,
                            enabled = true,
                            onCheckedChange = { checked ->
                                scope.launch { preferencesManager.setHighEmphasisPreview(checked) }
                            }
                        )
                        Text(
                            t("The preview has a strong border, and the other labels are dimmer while you use a dial. The active character is larger where the bar has room."),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                    }
                }
            }
        }

        // The preview stays in place while the settings scroll. A phone on its side has room for it only beside them.
        if (isLandscape) {
            Row(modifier = Modifier.fillMaxSize().padding(paddingValues)) {
                preview(Modifier.weight(1f))
                settings(Modifier.weight(1f))
            }
        } else {
            Column(modifier = Modifier.fillMaxSize().padding(paddingValues)) {
                preview(Modifier.fillMaxWidth())
                settings(Modifier.weight(1f))
            }
        }
    }
}

private fun textSizeOptions(t: (String) -> String): List<Pair<TextSizePreset, String>> = listOf(
    TextSizePreset.DEFAULT to t("Default"),
    TextSizePreset.LARGE to t("Large"),
    TextSizePreset.EXTRA_LARGE to t("Extra Large")
)

@Composable
private fun <T> SizeCard(
    title: String,
    description: String,
    options: List<Pair<T, String>>,
    selected: T,
    onSelect: (T) -> Unit,
    note: String? = null
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall)
            Text(
                description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            options.forEach { (option, label) ->
                LayoutRadioOption(
                    title = label,
                    subtitle = null,
                    selected = option == selected,
                    enabled = true,
                    onClick = { onSelect(option) }
                )
            }
            if (note != null) {
                Text(
                    note,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun KeyboardPreview(
    preferencesManager: PreferencesManager,
    customLayouts: List<CustomLayout>,
    labelSize: TextSizePreset,
    previewSize: TextSizePreset,
    dialSize: DialSizePreset,
    highEmphasis: Boolean,
    modifier: Modifier
) {
    val appLanguage = LocalAppLanguageKey.current
    val themeMode by preferencesManager.themeMode.collectAsState(initial = PreferencesManager.THEME_SYSTEM)
    val fontPreference by preferencesManager.fontPreference.collectAsState(initial = PreferencesManager.FONT_SYSTEM)
    val colorblindMode by preferencesManager.colorblindMode.collectAsState(initial = false)
    val colorPalette by preferencesManager.colorPalette.collectAsState(initial = PreferencesManager.PALETTE_OKABE_ITO)
    val customPaletteColors by preferencesManager.customPaletteColors.collectAsState(initial = PreferencesManager.DEFAULT_CUSTOM_COLORS)
    val sixSectionDial by preferencesManager.sixSectionDial.collectAsState(initial = false)
    val layout by preferencesManager.layoutType.collectAsState(initial = PreferencesManager.LAYOUT_LOGICAL)
    val customLayoutId by preferencesManager.customLayoutId.collectAsState(initial = "")
    val leftHandedMode by preferencesManager.leftHandedMode.collectAsState(initial = false)
    val heightScale by preferencesManager.keyboardHeightScale.collectAsState(initial = KeyboardHeightScale.DEFAULT)
    val layoutType = layoutTypeFor(layout)
    val language = appLanguage.toKeyboardLanguage()

    val style = KeyboardPreviewStyle(
        labelSize = labelSize,
        previewSize = previewSize,
        dialSize = dialSize,
        highEmphasis = highEmphasis,
        themeMode = themeMode,
        fontPreference = fontPreference,
        paletteType = paletteTypeFor(colorblindMode, colorPalette),
        customPaletteColors = customPaletteColors,
        sixSectionMode = sixSectionDial,
        layoutType = layoutType,
        customLayout = customLayouts.firstOrNull { it.id == customLayoutId }.takeIf { layoutType == LayoutType.CUSTOM },
        language = language,
        leftHandedMode = leftHandedMode,
        // A taller keyboard would leave no room for the settings below it, and it has the same dials
        heightScale = minOf(heightScale, KeyboardHeightScale.DEFAULT),
        suggestions = KeyboardLanguageProfiles.profile(language).defaultSuggestions
            .ifEmpty { listOf("I", "The", "Hello") }
    )
    val description = erickText(appLanguage, "Keyboard preview")
    AndroidView(
        factory = { context -> KeyboardPreviewView(context) },
        modifier = modifier.semantics { contentDescription = description },
        update = { view -> view.show(style) }
    )
}
