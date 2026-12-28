package com.vatoo.erick

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import com.vatoo.erick.shared.LearningPlatform
import com.vatoo.erick.shared.PracticeLessons
import com.vatoo.erick.shared.PrivacyTexts
import com.vatoo.erick.ui.theme.ERICKTheme
import kotlinx.coroutines.launch

class HelpActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.enableEdgeToEdge(window)
        val preferencesManager = PreferencesManager(this)
        setContent {
            val themeMode by preferencesManager.themeMode.collectAsState(initial = PreferencesManager.THEME_SYSTEM)
            ProvideAppLanguage(preferencesManager = preferencesManager) {
                ERICKTheme(themeMode = themeMode) {
                    HelpScreen(onBack = { finish() })
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HelpScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val appLanguage = LocalAppLanguageKey.current
    val preferencesManager = androidx.compose.runtime.remember(context) { PreferencesManager(context) }
    val layoutType by preferencesManager.layoutType.collectAsState(initial = PreferencesManager.LAYOUT_LOGICAL)
    val sixSectionDial by preferencesManager.sixSectionDial.collectAsState(initial = false)
    val quickstartSteps = androidx.compose.runtime.remember(appLanguage) {
        PracticeLessons.quickstartSteps(appLanguage.toKeyboardLanguage(), LearningPlatform.ANDROID)
    }
    val sixSectionSwipes = androidx.compose.runtime.remember(appLanguage) {
        PracticeLessons.sixSectionSwipes(appLanguage.toKeyboardLanguage())
    }
    val coroutineScope = rememberCoroutineScope()
    var expandedSections by rememberSaveable {
        mutableStateOf(setOf<HelpSectionId>(HelpSectionId.CHORDS, HelpSectionId.UTILITY))
    }
    var showQuickstart by rememberSaveable { mutableStateOf(false) }
    var quickstartStep by rememberSaveable { mutableStateOf(0) }

    if (showQuickstart) {
        val boundedStep = quickstartStep.coerceIn(0, quickstartSteps.lastIndex)
        QuickstartDialog(
            step = quickstartSteps[boundedStep],
            stepIndex = boundedStep,
            totalSteps = quickstartSteps.size,
            onPrevious = {
                quickstartStep = (boundedStep - 1).coerceAtLeast(0)
            },
            onNext = {
                quickstartStep = (boundedStep + 1).coerceAtMost(quickstartSteps.lastIndex)
            },
            onSkip = {
                showQuickstart = false
                coroutineScope.launch {
                    preferencesManager.setOnboardingDismissed(true)
                }
            },
            onFinish = {
                showQuickstart = false
                coroutineScope.launch {
                    preferencesManager.setOnboardingCompleted(true)
                }
            },
            onDismiss = {
                showQuickstart = false
                coroutineScope.launch {
                    preferencesManager.setOnboardingDismissed(true)
                }
            }
        )
    }

    fun toggleSection(sectionId: HelpSectionId) {
        expandedSections = if (expandedSections.contains(sectionId)) {
            expandedSections - sectionId
        } else {
            expandedSections + sectionId
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(erickText(appLanguage, "How to Type")) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = erickText(appLanguage, "Close"))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            SectionCard(erickText(appLanguage, "Start Here")) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        erickText(appLanguage, "Use this order so you only learn the next thing you need."),
                        style = MaterialTheme.typography.bodyMedium
                    )
                    HelpBullet(erickText(appLanguage, "Open Quickstart for the core dial model."))
                    HelpBullet(erickText(appLanguage, "Use Practice Lessons for guided drills instead of memorizing rules here."))
                    HelpBullet(erickText(appLanguage, "Open Controller Diagnostics only when you plan to type with a gamepad."))
                    Button(
                        onClick = {
                            quickstartStep = 0
                            showQuickstart = true
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(erickText(appLanguage, "Replay Quickstart"))
                    }
                    Button(
                        onClick = {
                            context.startActivity(android.content.Intent(context, PracticeHubActivity::class.java))
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(erickText(appLanguage, "Open Practice Hub"))
                    }
                }
            }

            ExpandableHelpCard(
                title = erickText(appLanguage, "Who ERICK Can Help"),
                summary = erickText(appLanguage, "Examples across physical access, cognitive support, and everyday use."),
                expanded = expandedSections.contains(HelpSectionId.BENEFITS),
                onToggle = { toggleSection(HelpSectionId.BENEFITS) }
            ) {
                BenefitsOverviewContent()
            }

            ExpandableHelpCard(
                title = erickText(appLanguage, "Chord Mechanics"),
                summary = erickText(appLanguage, "Left picks the row. Right picks the letter. Let go of the right dial to type."),
                expanded = expandedSections.contains(HelpSectionId.CHORDS),
                onToggle = { toggleSection(HelpSectionId.CHORDS) }
            ) {
                HelpBullet(erickText(appLanguage, "Move the left dial first to reveal a row."))
                HelpBullet(erickText(appLanguage, "Move the right dial to the character you want."))
                HelpBullet(erickText(appLanguage, "Let go of the right dial to type the letter."))
                HelpBullet(erickText(appLanguage, "Watch the preview bar instead of trying to memorize every row."))
                // A custom layout has only the characters that the user gave it, and it works only with 8 sections
                if (sixSectionDial || layoutType != PreferencesManager.LAYOUT_CUSTOM) {
                    HelpBullet(erickText(appLanguage, "With 8 sections, the special letters are on the letter dials. With 6 sections, they are in Symbols: swipe up and left with the right dial."))
                }
            }

            ExpandableHelpCard(
                title = erickText(appLanguage, "6-Section Utility Wheel"),
                summary = sixSectionSwipes.joinToString { "${it.direction}: ${it.action}" },
                expanded = expandedSections.contains(HelpSectionId.UTILITY),
                onToggle = { toggleSection(HelpSectionId.UTILITY) }
            ) {
                sixSectionSwipes.forEach { HelpMappingRow(it.direction, it.action) }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    erickText(appLanguage, "In 8-section mode, the right dial exposes the full 8-direction utility wheel."),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            ExpandableHelpCard(
                title = erickText(appLanguage, "Input Modes"),
                summary = erickText(appLanguage, "Quick Type is fastest. Steady Type is more deliberate. One-Handed locks the left-side row."),
                expanded = expandedSections.contains(HelpSectionId.MODES),
                onToggle = { toggleSection(HelpSectionId.MODES) }
            ) {
                HelpBullet("${erickText(appLanguage, "Quick Type")}: ${erickText(appLanguage, "ERICK types the letter when you let go of the right dial. When you let go of the left dial first, ERICK types no letter.")}")
                HelpBullet("${erickText(appLanguage, "Steady Type")}: ${erickText(appLanguage, "ERICK types one letter when you let go of one of the two dials. Before the next letter, both dials must be in the center.")}")
                HelpBullet(erickText(appLanguage, "One-Handed locks the row of the left dial when you let go, so you can finish the letter with the right dial."))
            }

            ExpandableHelpCard(
                title = erickText(appLanguage, "Layouts and Predictions"),
                summary = erickText(appLanguage, "Logical is easiest to learn. Efficiency is faster later. Predictions appear at rest."),
                expanded = expandedSections.contains(HelpSectionId.LAYOUTS),
                onToggle = { toggleSection(HelpSectionId.LAYOUTS) }
            ) {
                HelpBullet(erickText(appLanguage, "Logical keeps the alphabet easy to learn."))
                HelpBullet(erickText(appLanguage, "Efficiency optimizes common English letters."))
                HelpBullet(erickText(appLanguage, "Custom layouts stay available in 8-section mode."))
                HelpBullet(erickText(appLanguage, "When both dials rest at center, ERICK shows up to three predictions."))
            }

            ExpandableHelpCard(
                title = erickText(appLanguage, "How Suggestions Work"),
                summary = erickText(appLanguage, "What a tap does, and how ERICK learns your words."),
                expanded = expandedSections.contains(HelpSectionId.SUGGESTIONS),
                onToggle = { toggleSection(HelpSectionId.SUGGESTIONS) }
            ) {
                HelpBullet(erickText(appLanguage, "While you type a word, a tap on a suggestion replaces what you typed. The bold letters are the ones that it adds."))
                HelpBullet(erickText(appLanguage, "A line under a word marks a correction: a tap changes letters or accents that you typed."))
                HelpBullet(erickText(appLanguage, "After a complete word, a tap adds the next word."))
                HelpBullet(erickText(appLanguage, "ERICK learns the words you type and suggests them."))
                HelpBullet(erickText(appLanguage, PrivacyTexts.NOT_SENT))
                HelpBullet(erickText(appLanguage, "ERICK also learns which words you type one after the other. It learns nothing in a password field."))
                HelpBullet(erickText(appLanguage, "See, add, or delete these words in Settings, Prediction, Learned Words."))
                HelpBullet(erickText(appLanguage, PrivacyTexts.ANDROID_BACKUP))
            }

            ExpandableHelpCard(
                title = erickText(appLanguage, "Text and Dial Size"),
                summary = erickText(appLanguage, "Make the labels, the preview, or the dials larger in Settings, Accessibility."),
                expanded = expandedSections.contains(HelpSectionId.DISPLAY_SIZES),
                onToggle = { toggleSection(HelpSectionId.DISPLAY_SIZES) }
            ) {
                HelpBullet(erickText(appLanguage, "Choose a larger label size when the letters on the dials are hard to read."))
                HelpBullet(erickText(appLanguage, "Choose a larger preview size when the characters or the suggestions in the top bar are hard to read."))
                HelpBullet(erickText(appLanguage, "Choose a larger dial size when you often miss a direction."))
                HelpBullet(erickText(appLanguage, "For the largest targets, turn on 6-Section Dial Mode. Its segments are larger than a dial size can make them."))
                HelpBullet(erickText(appLanguage, "In One-Handed mode the sizes work the same way. High Emphasis Preview helps you see the locked row."))
                HelpBullet(erickText(appLanguage, "With a controller you do not touch the dials, so a larger preview helps more than larger dials."))
            }

            ExpandableHelpCard(
                title = erickText(appLanguage, "Controller Typing"),
                summary = erickText(appLanguage, "A controller mirrors the two dials with both analog sticks."),
                expanded = expandedSections.contains(HelpSectionId.CONTROLLER),
                onToggle = { toggleSection(HelpSectionId.CONTROLLER) }
            ) {
                HelpBullet(erickText(appLanguage, "Use both analog sticks the same way you use the touch dials."))
                HelpBullet(erickText(appLanguage, "Calibrate dead zone and Y-axis inversion in Controller Diagnostics before drills."))
                HelpBullet(erickText(appLanguage, "Start controller drills only after the touch version feels comfortable."))
            }
        }
    }
}

private enum class HelpSectionId {
    BENEFITS,
    CHORDS,
    UTILITY,
    MODES,
    LAYOUTS,
    SUGGESTIONS,
    DISPLAY_SIZES,
    CONTROLLER
}

@Composable
private fun SectionCard(title: String, content: @Composable () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 8.dp)
            )
            content()
        }
    }
}

@Composable
private fun ExpandableHelpCard(
    title: String,
    summary: String,
    expanded: Boolean,
    onToggle: () -> Unit,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(
                        text = summary,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = onToggle) {
                    Icon(
                        imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                        contentDescription = expandLabel(LocalAppLanguageKey.current, title, expanded)
                    )
                }
            }

            if (expanded) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp), content = content)
            }
        }
    }
}

@Composable
private fun HelpBullet(text: String) {
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("•", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
        Text(text, style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
private fun HelpMappingRow(direction: String, action: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = direction,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.width(120.dp)
        )
        Text(text = action, style = MaterialTheme.typography.bodyMedium)
    }
}

