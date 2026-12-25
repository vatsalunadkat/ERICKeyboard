package com.vatoo.erick

import android.graphics.Bitmap
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import com.vatoo.erick.shared.KeyboardBackground
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

/**
 * Opens the photo picker of the system and stores the answer. It must exist while the Appearance section is
 * closed too: Android can restart the settings behind the picker, and the answer then comes to a closed section.
 */
internal class BackgroundPhotoPicker(val store: BackgroundImageStore, private val scope: CoroutineScope) {
    var isStoring by mutableStateOf(false)
        private set
    var hasFailed by mutableStateOf(false)
        private set
    internal var openPicker: () -> Unit = {}

    fun open() {
        hasFailed = false
        openPicker()
    }

    fun onPhotoPicked(uri: Uri?) {
        if (uri == null) return
        scope.launch {
            isStoring = true
            hasFailed = !store.setPhoto(uri)
            isStoring = false
        }
    }

    fun remove() {
        hasFailed = false
        scope.launch { hasFailed = !store.remove() }
    }
}

@Composable
internal fun rememberBackgroundPhotoPicker(preferencesManager: PreferencesManager): BackgroundPhotoPicker {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val picker = remember {
        BackgroundPhotoPicker(BackgroundImageStore(context.applicationContext, preferencesManager), scope)
    }
    val launcher = rememberLauncherForActivityResult(PickVisualMedia()) { uri -> picker.onPhotoPicked(uri) }
    LaunchedEffect(picker) { picker.store.deleteUnusedCopies() }
    picker.openPicker = { launcher.launch(PickVisualMediaRequest(PickVisualMedia.ImageOnly)) }
    return picker
}

/** The settings of the photo behind the keyboard, as a part of the Appearance section. */
@Composable
internal fun BackgroundImageSection(
    preferencesManager: PreferencesManager,
    picker: BackgroundPhotoPicker,
    isDarkTheme: Boolean
) {
    val appLanguage = LocalAppLanguageKey.current
    fun t(english: String): String = erickText(appLanguage, english)
    val scope = rememberCoroutineScope()
    val settings by preferencesManager.backgroundImage.collectAsState(initial = BackgroundImageSettings())
    // Null also when the file is gone, as after a restore from a backup, which does not contain the photo
    val photo by produceState<Bitmap?>(initialValue = null, settings.version) {
        value = picker.store.loadShownPhoto(settings.version)
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = t("Background Image"),
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.padding(bottom = 4.dp)
        )
        Text(
            text = t("ERICK keeps a small copy of the photo on this device. It cannot see your other photos."),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 8.dp)
        )

        photo?.let {
            BackgroundImageThumbnail(
                photo = it,
                overlayColor = Color(backgroundOverlayColor(settings, isDarkTheme)),
                description = t("Background image preview")
            )
        }

        OutlinedButton(
            onClick = picker::open,
            enabled = !picker.isStoring,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(t("Choose Image"))
        }

        if (picker.hasFailed) {
            Text(
                text = t("ERICK could not use this photo. Nothing has changed."),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier
                    .padding(horizontal = 8.dp)
                    .semantics { liveRegion = LiveRegionMode.Polite }
            )
        }

        if (photo != null) {
            SaveOnReleaseSlider(
                title = t("Overlay Opacity"),
                value = settings.overlayPercent,
                valueText = { "$it%" },
                range = KeyboardBackground.MIN_OVERLAY_PERCENT..KeyboardBackground.MAX_OVERLAY_PERCENT,
                step = KeyboardBackground.OVERLAY_STEP_PERCENT,
                onSave = { percent ->
                    preferencesManager.setBackgroundOverlayPercent(percent)
                    true
                }
            )
            if (KeyboardBackground.isHardToRead(settings.overlayPercent)) {
                Text(
                    text = t("Text can be hard to read when the overlay is below 20%."),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier
                        .padding(horizontal = 8.dp)
                        .semantics { liveRegion = LiveRegionMode.Polite }
                )
            }

            Text(
                text = t("Overlay Style"),
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(start = 8.dp, end = 8.dp, top = 8.dp)
            )
            listOf(
                KeyboardBackground.OVERLAY_AUTO to t("Auto"),
                KeyboardBackground.OVERLAY_DARK to t("Dark"),
                KeyboardBackground.OVERLAY_LIGHT to t("Light")
            ).forEach { (style, label) ->
                LayoutRadioOption(
                    title = label,
                    subtitle = null,
                    selected = settings.overlayStyle == style,
                    enabled = true,
                    onClick = { scope.launch { preferencesManager.setBackgroundOverlayStyle(style) } }
                )
            }

            SaveOnReleaseSlider(
                title = t("Blur"),
                value = settings.blur,
                valueText = { "$it" },
                range = KeyboardBackground.MIN_BLUR..KeyboardBackground.MAX_BLUR,
                step = 1,
                onSave = picker.store::setBlur
            )

            OutlinedButton(
                onClick = picker::remove,
                enabled = !picker.isStoring,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(t("Remove Image"), color = MaterialTheme.colorScheme.error)
            }
        }
    }
}

@Composable
private fun BackgroundImageThumbnail(photo: Bitmap, overlayColor: Color, description: String) {
    Box(
        modifier = Modifier
            .padding(8.dp)
            // About the shape of the keyboard on a phone
            .size(width = 160.dp, height = 120.dp)
            .clip(RoundedCornerShape(8.dp))
    ) {
        Image(
            bitmap = remember(photo) { photo.asImageBitmap() },
            contentDescription = description,
            contentScale = ContentScale.Crop,
            modifier = Modifier.matchParentSize()
        )
        Box(modifier = Modifier.matchParentSize().background(overlayColor))
    }
}

/** A slider that saves its value when the user lets go. [onSave] returns false when it could not save. */
@Composable
private fun SaveOnReleaseSlider(
    title: String,
    value: Int,
    valueText: (Int) -> String,
    range: IntRange,
    step: Int,
    onSave: suspend (Int) -> Boolean
) {
    val scope = rememberCoroutineScope()
    // What the user has chosen, until it is the saved value
    var draft by remember { mutableStateOf<Int?>(null) }
    LaunchedEffect(value) { if (draft == value) draft = null }
    val shownValue = draft ?: value

    Text(
        text = "$title: ${valueText(shownValue)}",
        style = MaterialTheme.typography.bodyMedium,
        modifier = Modifier.padding(start = 8.dp, end = 8.dp, top = 8.dp)
    )
    Slider(
        value = shownValue.toFloat(),
        onValueChange = { draft = it.roundToInt() },
        onValueChangeFinished = {
            draft?.let { chosen ->
                scope.launch {
                    val isSaved = onSave(chosen)
                    // Without a new value, nothing else ends the draft
                    if (draft == chosen && (!isSaved || chosen == value)) draft = null
                }
            }
        },
        valueRange = range.first.toFloat()..range.last.toFloat(),
        // Compose counts only the positions between the two ends
        steps = (range.last - range.first) / step - 1,
        modifier = Modifier
            .padding(horizontal = 8.dp)
            .semantics {
                contentDescription = title
                stateDescription = valueText(shownValue)
            }
    )
}
