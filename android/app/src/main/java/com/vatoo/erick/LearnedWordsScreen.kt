package com.vatoo.erick

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import com.vatoo.erick.shared.KeyboardLanguage
import com.vatoo.erick.shared.KeyboardLanguageProfiles
import com.vatoo.erick.shared.LearnedWords
import com.vatoo.erick.shared.LearnedWordsFile
import com.vatoo.erick.shared.PrivacyTexts
import java.io.IOException
import java.text.Collator
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LearnedWordsScreen(onBack: () -> Unit) {
    val appLanguage = LocalAppLanguageKey.current
    fun t(english: String): String = erickText(appLanguage, english)
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val store = remember { PredictionProfileStore(context) }
    val files = remember { LearnedWordsFiles(context) }

    val profiles by store.changes.collectAsState(initial = remember { store.load() })
    var language by rememberSaveable { mutableStateOf(appLanguage.toKeyboardLanguage()) }
    var query by rememberSaveable { mutableStateOf("") }
    val words = remember(profiles, language) {
        val collator = Collator.getInstance(Locale.forLanguageTag(KeyboardLanguageProfiles.localeTag(language)))
        LearnedWords.words(profiles, language).sortedWith(compareBy(collator) { it.word })
    }
    val shownWords = remember(words, query) { LearnedWords.search(words, query) }

    var newWord by rememberSaveable { mutableStateOf("") }
    val canAdd = LearnedWords.canAdd(newWord)
    var showClearDialog by remember { mutableStateOf(false) }
    // Not the translated text: after a recreation the app language is English until the settings are read
    var importResult by remember { mutableStateOf<LearnedWordsFile?>(null) }
    var exportFailed by remember { mutableStateOf(false) }

    val languageOptions = keyboardLanguageOptions(appLanguage)
    fun languageLabel(of: KeyboardLanguage): String = languageOptions.first { it.value.toKeyboardLanguage() == of }.label

    BackHandler(onBack = onBack)
    // Not again after a rotation: another app may be reading the file
    var deletedOldExports by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        if (!deletedOldExports) {
            withContext(Dispatchers.IO) { files.deleteExports() }
            deletedOldExports = true
        }
    }

    fun addWord() {
        if (!canAdd) return
        store.save(LearnedWords.addWord(store.load(), language, newWord))
        newWord = ""
    }

    fun export() {
        val stored = store.load()
        val exported = language
        scope.launch {
            try {
                val share = withContext(Dispatchers.IO) {
                    files.export(LearnedWords.fileName(exported), LearnedWords.exportFile(stored, exported))
                }
                context.startActivity(Intent.createChooser(share, null))
            } catch (_: IOException) {
                exportFailed = true
            }
        }
    }

    val filePicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            val file = withContext(Dispatchers.IO) { files.read(uri) }
            if (file is LearnedWordsFile.Read) {
                store.save(LearnedWords.merge(store.load(), file))
                language = file.language
            }
            importResult = file
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(recoverableEnglishTitle(appLanguage, "Learned Words")) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = t("Back"))
                    }
                }
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(vertical = 16.dp)
        ) {
            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        SmallText(
                            listOf(
                                "ERICK learns the words you type and suggests them.",
                                PrivacyTexts.NOT_SENT,
                                PrivacyTexts.ANDROID_BACKUP
                            ).joinToString(" ") { t(it) }
                        )
                        LanguagePicker(
                            label = t("Language"),
                            selected = languageLabel(language),
                            options = languageOptions,
                            onSelect = { language = it.value.toKeyboardLanguage() }
                        )
                        OutlinedTextField(
                            value = newWord,
                            onValueChange = { newWord = it },
                            modifier = Modifier.fillMaxWidth(),
                            label = { Text(t("Word to add")) },
                            supportingText = { Text(t("One word, without spaces or hyphens")) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(
                                capitalization = KeyboardCapitalization.None,
                                imeAction = ImeAction.Done
                            ),
                            keyboardActions = KeyboardActions(onDone = { addWord() })
                        )
                        Button(onClick = { addWord() }, enabled = canAdd, modifier = Modifier.fillMaxWidth()) {
                            Text(t("Add"))
                        }
                    }
                }
            }

            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        SmallText(t("The exported file holds the words you typed, as plain text, also names and other private words. ERICK never sends it: you choose where it goes."))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(onClick = { export() }, enabled = words.isNotEmpty(), modifier = Modifier.weight(1f)) {
                                Text(t("Export"))
                            }
                            // Any type: many apps do not know that a .json file is JSON
                            OutlinedButton(onClick = { filePicker.launch(arrayOf("*/*")) }, modifier = Modifier.weight(1f)) {
                                Text(t("Import"))
                            }
                        }
                    }
                }
            }

            if (words.isEmpty()) {
                item { CenteredText(t("No learned words yet.")) }
            } else {
                // Above the list, because the list can have thousands of words
                item {
                    OutlinedButton(onClick = { showClearDialog = true }, modifier = Modifier.fillMaxWidth()) {
                        Text(t("Clear All Learned Words"), color = MaterialTheme.colorScheme.error)
                    }
                }
                item {
                    OutlinedTextField(
                        value = query,
                        onValueChange = { query = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text(t("Search words")) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.None,
                            imeAction = ImeAction.Search
                        )
                    )
                }
                item {
                    SmallText(t("ERICK can still suggest a deleted word if it is in the built-in dictionary. Use Blocked Words to stop that."))
                }
                if (shownWords.isEmpty()) {
                    item { CenteredText(t("No words match your search.")) }
                }
                items(shownWords, key = { it.word }) { learned ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .semantics(mergeDescendants = true) {}
                            ) {
                                Text(learned.word, style = MaterialTheme.typography.titleSmall)
                                SmallText("${t("Count")}: ${learned.count}")
                            }
                            IconButton(onClick = {
                                store.save(LearnedWords.deleteWord(store.load(), language, learned.word))
                            }) {
                                Icon(Icons.Default.Delete, contentDescription = "${t("Delete")} ${learned.word}")
                            }
                        }
                    }
                }
            }
        }
    }

    if (showClearDialog) {
        AlertDialog(
            onDismissRequest = { showClearDialog = false },
            title = { Text(t("Clear All Learned Words")) },
            text = { Text("${languageLabel(language)}: ${t("This cannot be undone.")}") },
            confirmButton = {
                TextButton(onClick = {
                    store.save(LearnedWords.clearWords(store.load(), language))
                    showClearDialog = false
                }) { Text(t("Clear All"), color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { showClearDialog = false }) { Text(t("Cancel")) }
            }
        )
    }

    // Title and text
    val message = when (val file = importResult) {
        is LearnedWordsFile.Read -> t("Import finished") to listOf(
            languageLabel(file.language),
            "${t("Merged words and word pairs")}: ${file.mergedCount}",
            "${t("Skipped entries")}: ${file.skippedCount}"
        ).joinToString("\n")
        is LearnedWordsFile.Refused -> t("Import failed") to t(file.problem.message)
        null -> if (exportFailed) t("Export failed") to t("ERICK could not make the file.") else null
    }
    message?.let { (title, text) ->
        fun close() {
            importResult = null
            exportFailed = false
        }
        AlertDialog(
            onDismissRequest = { close() },
            title = { Text(title) },
            text = { Text(text) },
            confirmButton = {
                TextButton(onClick = { close() }) { Text(t("Close")) }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun LanguagePicker(
    label: String,
    selected: String,
    options: List<KeyboardLanguageOption>,
    onSelect: (KeyboardLanguageOption) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = it }) {
        OutlinedTextField(
            value = selected,
            onValueChange = {},
            readOnly = true,
            singleLine = true,
            label = { Text(label) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier
                .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                .fillMaxWidth()
        )
        ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(option.label) },
                    onClick = {
                        onSelect(option)
                        expanded = false
                    }
                )
            }
        }
    }
}

@Composable
private fun SmallText(text: String) {
    Text(text, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
}

@Composable
private fun CenteredText(text: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 24.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(text, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
