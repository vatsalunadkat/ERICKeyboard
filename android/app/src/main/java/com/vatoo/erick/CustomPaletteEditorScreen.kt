package com.vatoo.erick

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.vatoo.erick.shared.ColorPart
import com.vatoo.erick.shared.CustomPalette
import com.vatoo.erick.shared.DialSectionMode

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomPaletteEditorScreen(
    initialColors: String,
    sixSectionDial: Boolean,
    onSave: (String) -> Unit,
    onBack: () -> Unit
) {
    val appLanguage = LocalAppLanguageKey.current
    fun t(english: String): String = erickText(appLanguage, english)
    val slots = remember(sixSectionDial, appLanguage) {
        CustomPalette.slots(
            if (sixSectionDial) DialSectionMode.SIX_SECTION else DialSectionMode.EIGHT_SECTION,
            appLanguage.toKeyboardLanguage()
        )
    }
    // Saveable: after a rotation, the stored colors are not loaded yet, and Save would store the default ones
    var colors by rememberSaveable { mutableStateOf(CustomPalette.colors(initialColors)) }
    var chosenIndex by rememberSaveable { mutableIntStateOf(0) }
    val selectedIndex = chosenIndex.coerceAtMost(slots.lastIndex)

    var hue by remember { mutableFloatStateOf(0f) }
    var saturation by remember { mutableFloatStateOf(1f) }
    var brightness by remember { mutableFloatStateOf(1f) }

    var hexInput by remember { mutableStateOf(colors[0].trimStart('#')) }

    var rInput by remember { mutableStateOf("") }
    var gInput by remember { mutableStateOf("") }
    var bInput by remember { mutableStateOf("") }
    var showAdvancedInputs by remember { mutableStateOf(false) }

    fun syncInputs(hex: String) {
        hexInput = hex.trimStart('#')
        rInput = CustomPalette.part(hex, ColorPart.RED).toString()
        gInput = CustomPalette.part(hex, ColorPart.GREEN).toString()
        bInput = CustomPalette.part(hex, ColorPart.BLUE).toString()
    }

    fun syncFromHex(hex: String) {
        val hsv = FloatArray(3)
        android.graphics.Color.RGBToHSV(
            CustomPalette.part(hex, ColorPart.RED),
            CustomPalette.part(hex, ColorPart.GREEN),
            CustomPalette.part(hex, ColorPart.BLUE),
            hsv
        )
        hue = hsv[0]
        saturation = hsv[1]
        brightness = hsv[2]
        syncInputs(hex)
    }

    fun setSelectedColor(hex: String) {
        colors = CustomPalette.withColor(colors, selectedIndex, hex)
    }

    fun hsvToHex(h: Float, s: Float, v: Float): String {
        val color = android.graphics.Color.HSVToColor(floatArrayOf(h, s, v))
        return CustomPalette.color(
            red = android.graphics.Color.red(color),
            green = android.graphics.Color.green(color),
            blue = android.graphics.Color.blue(color)
        )
    }

    fun updateFromHSV() {
        val hex = hsvToHex(hue, saturation, brightness)
        setSelectedColor(hex)
        syncInputs(hex)
    }

    fun updateFromNumber(part: ColorPart, number: String) {
        val value = number.toIntOrNull() ?: return
        val hex = CustomPalette.withPart(colors[selectedIndex], part, value)
        setSelectedColor(hex)
        syncFromHex(hex)
    }

    // A field that the user leaves empty or half typed shows the real color again
    val syncWhenLeft = Modifier.onFocusChanged { if (!it.isFocused) syncInputs(colors[selectedIndex]) }

    LaunchedEffect(selectedIndex) { syncFromHex(colors[selectedIndex]) }

    BackHandler(onBack = onBack)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(recoverableEnglishTitle(appLanguage, "Custom Palette")) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = t("Back"))
                    }
                },
                actions = {
                    TextButton(onClick = { onSave(CustomPalette.store(colors)) }) {
                        Text(t("Save"))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    navigationIconContentColor = MaterialTheme.colorScheme.onPrimaryContainer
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
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(t("Edit one slot at a time"), style = MaterialTheme.typography.titleSmall)
                    Text(
                        text = t("Pick a direction, adjust the color with the sliders, and only open hex or RGB if you need precise values."),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Text(t("Tap a slot to edit its color:"), style = MaterialTheme.typography.bodyMedium)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                slots.forEachIndexed { index, slot ->
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .selectable(selected = index == selectedIndex, role = Role.RadioButton) {
                                chosenIndex = index
                                syncFromHex(colors[index])
                            }
                            .semantics { contentDescription = slot.spokenName }
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(parseHexColor(colors[index]))
                                .border(
                                    width = if (index == selectedIndex) 3.dp else 1.dp,
                                    color = if (index == selectedIndex) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f),
                                    shape = RoundedCornerShape(6.dp)
                                )
                        )
                        Text(
                            text = slot.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (index == selectedIndex) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(top = 2.dp)
                        )
                    }
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(parseHexColor(colors[selectedIndex]))
                    .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f), RoundedCornerShape(8.dp))
            )

            Text(
                text = "${t("Editing")} ${slots[selectedIndex].label}",
                style = MaterialTheme.typography.titleSmall
            )

            Text(t("Hue"), style = MaterialTheme.typography.labelMedium)
            Slider(
                value = hue,
                onValueChange = { hue = it; updateFromHSV() },
                valueRange = 0f..360f,
                modifier = Modifier.fillMaxWidth()
            )

            Text(t("Saturation"), style = MaterialTheme.typography.labelMedium)
            Slider(
                value = saturation,
                onValueChange = { saturation = it; updateFromHSV() },
                valueRange = 0f..1f,
                modifier = Modifier.fillMaxWidth()
            )

            Text(t("Brightness"), style = MaterialTheme.typography.labelMedium)
            Slider(
                value = brightness,
                onValueChange = { brightness = it; updateFromHSV() },
                valueRange = 0f..1f,
                modifier = Modifier.fillMaxWidth()
            )

            TextButton(onClick = { showAdvancedInputs = !showAdvancedInputs }) {
                Text(if (showAdvancedInputs) t("Hide Hex and RGB") else t("Show Hex and RGB"))
            }

            if (showAdvancedInputs) {
                OutlinedTextField(
                    value = hexInput,
                    onValueChange = { input ->
                        hexInput = CustomPalette.cleanHexText(input)
                        if (CustomPalette.isComplete(hexInput)) {
                            val hex = "#$hexInput"
                            setSelectedColor(hex)
                            syncFromHex(hex)
                        }
                    },
                    label = { Text(t("Hex Color")) },
                    prefix = { Text("#") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().then(syncWhenLeft)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = rInput,
                        onValueChange = { input ->
                            rInput = CustomPalette.cleanNumberText(input)
                            updateFromNumber(ColorPart.RED, rInput)
                        },
                        label = { Text("R") },
                        singleLine = true,
                        modifier = Modifier.weight(1f).then(syncWhenLeft),
                        keyboardOptions = KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Number)
                    )
                    OutlinedTextField(
                        value = gInput,
                        onValueChange = { input ->
                            gInput = CustomPalette.cleanNumberText(input)
                            updateFromNumber(ColorPart.GREEN, gInput)
                        },
                        label = { Text("G") },
                        singleLine = true,
                        modifier = Modifier.weight(1f).then(syncWhenLeft),
                        keyboardOptions = KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Number)
                    )
                    OutlinedTextField(
                        value = bInput,
                        onValueChange = { input ->
                            bInput = CustomPalette.cleanNumberText(input)
                            updateFromNumber(ColorPart.BLUE, bInput)
                        },
                        label = { Text("B") },
                        singleLine = true,
                        modifier = Modifier.weight(1f).then(syncWhenLeft),
                        keyboardOptions = KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Number)
                    )
                }
            }
        }
    }
}