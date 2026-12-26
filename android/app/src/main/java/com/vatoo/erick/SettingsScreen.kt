package com.vatoo.erick

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.vatoo.erick.shared.CustomLayout
import com.vatoo.erick.shared.CustomLayoutManager
import com.vatoo.erick.shared.CustomLayoutProblem
import com.vatoo.erick.shared.KeyboardHeightScale
import kotlinx.coroutines.launch

@Composable
fun SettingsScreen(
    preferencesManager: PreferencesManager,
    layoutPreferences: LayoutPreferences,
    onClose: () -> Unit
) {
    val layoutType by preferencesManager.layoutType.collectAsState(initial = PreferencesManager.LAYOUT_LOGICAL)
    val darkTheme by preferencesManager.darkTheme.collectAsState(initial = false)
    val themeMode by preferencesManager.themeMode.collectAsState(initial = PreferencesManager.THEME_SYSTEM)
    val colorblindMode by preferencesManager.colorblindMode.collectAsState(initial = false)
    val colorPalette by preferencesManager.colorPalette.collectAsState(initial = PreferencesManager.PALETTE_OKABE_ITO)
    val keyboardLanguage by preferencesManager.keyboardLanguage.collectAsState(initial = PreferencesManager.LANGUAGE_ENGLISH)
    val leftHandedMode by preferencesManager.leftHandedMode.collectAsState(initial = false)
    val customLayoutId by preferencesManager.customLayoutId.collectAsState(initial = "")
    val fontPreference by preferencesManager.fontPreference.collectAsState(initial = PreferencesManager.FONT_SYSTEM)
    val keyboardHeightScale by preferencesManager.keyboardHeightScale.collectAsState(initial = KeyboardHeightScale.DEFAULT)
    val customPaletteColors by preferencesManager.customPaletteColors.collectAsState(initial = PreferencesManager.DEFAULT_CUSTOM_COLORS)
    val hapticFeedback by preferencesManager.hapticFeedback.collectAsState(initial = false)
    val hapticLevels by preferencesManager.hapticLevels.collectAsState(initial = emptyMap())
    val typingSounds by preferencesManager.typingSounds.collectAsState(initial = false)
    val autoCapitalization by preferencesManager.autoCapitalization.collectAsState(initial = true)
    val doubleSpacePeriod by preferencesManager.doubleSpacePeriod.collectAsState(initial = true)
    val inputMode by preferencesManager.inputMode.collectAsState(initial = PreferencesManager.INPUT_MODE_INSTANT)
    val gamerMode by preferencesManager.gamerMode.collectAsState(initial = false)
    val sendAtOnce by preferencesManager.sendAtOnce.collectAsState(initial = false)
    val gamerPhrases by preferencesManager.gamerPhrases.collectAsState(initial = "")
    val predictionDomain by preferencesManager.predictionDomain.collectAsState(initial = PreferencesManager.PREDICTION_DOMAIN_GENERAL)
    val sixSectionDial by preferencesManager.sixSectionDial.collectAsState(initial = false)
    val controllerDeadZone by preferencesManager.controllerDeadZone.collectAsState(initial = PreferencesManager.DEFAULT_CONTROLLER_DEAD_ZONE)
    val controllerYAxisInverted by preferencesManager.controllerYAxisInverted.collectAsState(initial = false)
    val blockedWords by preferencesManager.blockedWords.collectAsState(initial = emptySet())

    val scope = rememberCoroutineScope()

    val customLayoutManager = remember {
        CustomLayoutManager(preferencesManager.createCustomLayoutStorage()).also { it.loadAll() }
    }
    var customLayouts by remember { mutableStateOf(customLayoutManager.getAll()) }

    var currentScreen by rememberSaveable(stateSaver = settingsNavSaver) { mutableStateOf<SettingsNav>(SettingsNav.Main) }

    when (val nav = currentScreen) {
        is SettingsNav.Main -> MainSettingsContent(
            preferencesManager = preferencesManager,
            layoutType = layoutType,
            darkTheme = darkTheme,
            themeMode = themeMode,
            fontPreference = fontPreference,
            keyboardHeightScale = keyboardHeightScale,
            keyboardLanguage = keyboardLanguage,
            colorblindMode = colorblindMode,
            colorPalette = colorPalette,
            customPaletteColors = customPaletteColors,
            leftHandedMode = leftHandedMode,
            hapticFeedback = hapticFeedback,
            hapticLevels = hapticLevels,
            typingSounds = typingSounds,
            autoCapitalization = autoCapitalization,
            doubleSpacePeriod = doubleSpacePeriod,
            inputMode = inputMode,
            gamerMode = gamerMode,
            sendAtOnce = sendAtOnce,
            predictionDomain = predictionDomain,
            sixSectionDial = sixSectionDial,
            controllerDeadZone = controllerDeadZone,
            controllerYAxisInverted = controllerYAxisInverted,
            customLayoutId = customLayoutId,
            customLayouts = customLayouts,
            scope = scope,
            onClose = onClose,
            onManageCustomLayouts = { currentScreen = SettingsNav.CustomLayoutList },
            onEditCustomLayout = { layout -> currentScreen = SettingsNav.CustomLayoutEditor(layout) },
            onEditCustomPalette = { currentScreen = SettingsNav.CustomPaletteEditor },
            onManageBlockedWords = { currentScreen = SettingsNav.BlockedWords },
            onManageLearnedWords = { currentScreen = SettingsNav.LearnedWords },
            onOpenTextAndDialSize = { currentScreen = SettingsNav.TextAndDialSize },
            onEditPhrases = { currentScreen = SettingsNav.Phrases }
        )
        is SettingsNav.CustomLayoutList -> CustomLayoutListScreen(
            customLayoutManager = customLayoutManager,
            customLayouts = customLayouts,
            onLayoutsChanged = { customLayouts = customLayoutManager.getAll() },
            onEditLayout = { layout -> currentScreen = SettingsNav.CustomLayoutEditor(layout) },
            onBack = { currentScreen = SettingsNav.Main }
        )
        is SettingsNav.CustomLayoutEditor -> {
            var problems by remember { mutableStateOf(emptyList<CustomLayoutProblem>()) }
            CustomLayoutEditorScreen(
                layout = nav.layout,
                colorblindMode = colorblindMode,
                colorPalette = colorPalette,
                customPaletteColors = customPaletteColors,
                onSave = { updated ->
                    problems = customLayoutManager.save(updated)
                    if (problems.isEmpty()) {
                        customLayouts = customLayoutManager.getAll()
                        currentScreen = SettingsNav.CustomLayoutList
                    }
                },
                onBack = { currentScreen = SettingsNav.CustomLayoutList }
            )
            LayoutNotSavedDialog(problems, onDismiss = { problems = emptyList() })
        }
        is SettingsNav.CustomPaletteEditor -> CustomPaletteEditorScreen(
            initialColors = customPaletteColors,
            sixSectionDial = sixSectionDial,
            onSave = { colorsStr ->
                scope.launch { preferencesManager.setCustomPaletteColors(colorsStr) }
                currentScreen = SettingsNav.Main
            },
            onBack = { currentScreen = SettingsNav.Main }
        )
        is SettingsNav.BlockedWords -> BlockedWordsScreen(
            blockedWords = blockedWords,
            onBlock = { word -> scope.launch { preferencesManager.addBlockedWord(word) } },
            onUnblock = { word -> scope.launch { preferencesManager.removeBlockedWord(word) } },
            onClearAll = { scope.launch { preferencesManager.clearBlockedWords() } },
            onBack = { currentScreen = SettingsNav.Main }
        )
        is SettingsNav.LearnedWords -> LearnedWordsScreen(onBack = { currentScreen = SettingsNav.Main })
        is SettingsNav.TextAndDialSize -> TextAndDialSizeScreen(
            preferencesManager = preferencesManager,
            customLayouts = customLayouts,
            onBack = { currentScreen = SettingsNav.Main }
        )
        is SettingsNav.Phrases -> GamerPhrasesScreen(
            storedPhrases = gamerPhrases,
            language = keyboardLanguage.toKeyboardLanguage(),
            onChange = { group, index, phrase ->
                scope.launch {
                    preferencesManager.changeGamerPhrase(keyboardLanguage.toKeyboardLanguage(), group, index, phrase)
                }
            },
            onReset = { scope.launch { preferencesManager.resetGamerPhrases() } },
            onBack = { currentScreen = SettingsNav.Main }
        )
    }
}

sealed class SettingsNav {
    data object Main : SettingsNav()
    data object CustomLayoutList : SettingsNav()
    data class CustomLayoutEditor(val layout: CustomLayout) : SettingsNav()
    data object CustomPaletteEditor : SettingsNav()
    data object BlockedWords : SettingsNav()
    data object LearnedWords : SettingsNav()
    data object TextAndDialSize : SettingsNav()
    data object Phrases : SettingsNav()
}

/** These screens and the layout editor stay open when the phone rotates. Any other screen goes back to the main one. */
private val screensKeptAtRotation =
    listOf(SettingsNav.LearnedWords, SettingsNav.TextAndDialSize, SettingsNav.Phrases, SettingsNav.CustomPaletteEditor)

/** Saves the layout of the editor as text, and any other screen as its index. */
internal val settingsNavSaver = Saver<SettingsNav, Any>(
    save = {
        if (it is SettingsNav.CustomLayoutEditor) with(customLayoutSaver) { save(it.layout) }
        else screensKeptAtRotation.indexOf(it)
    },
    restore = {
        if (it is String) customLayoutSaver.restore(it)?.let(SettingsNav::CustomLayoutEditor)
        else screensKeptAtRotation.getOrNull(it as Int) ?: SettingsNav.Main
    }
)
