package com.vatoo.erick

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.vatoo.erick.shared.GamerPhraseGroup
import com.vatoo.erick.shared.GamerPhrases
import com.vatoo.erick.shared.KeyboardLanguage

/** The editor for the phrases of gamer mode. It stores each change at once. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GamerPhrasesScreen(
    storedPhrases: String,
    language: KeyboardLanguage,
    onChange: (group: GamerPhraseGroup, index: Int, phrase: String) -> Unit,
    onReset: () -> Unit,
    onBack: () -> Unit
) {
    val appLanguage = LocalAppLanguageKey.current
    fun t(english: String): String = erickText(appLanguage, english)
    // Not the stored phrases, because those have no space at the end, and the user can be in the middle of a phrase
    var texts by rememberSaveable { mutableStateOf(changedPhrases(storedPhrases, language)) }
    var showResetDialog by remember { mutableStateOf(false) }

    BackHandler(onBack = onBack)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(recoverableEnglishTitle(appLanguage, "Phrases")) },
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
                .consumeWindowInsets(paddingValues)
                .imePadding()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(vertical = 16.dp)
        ) {
            item {
                Text(
                    t("Change the phrases of the wheel. An empty phrase goes back to the default one, in your keyboard language. A phrase has at most 24 characters."),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            items(GamerPhraseGroup.entries, key = { it.name }) { group ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(t(group.title), style = MaterialTheme.typography.titleMedium)
                        GamerPhrases.defaults(language, group).forEachIndexed { index, defaultPhrase ->
                            val position = positionOf(group, index)
                            Column {
                                // Above the field: a label inside it would hide the placeholder
                                Text("${t("Phrase")} ${index + 1}", style = MaterialTheme.typography.labelMedium)
                                OutlinedTextField(
                                    value = texts[position],
                                    onValueChange = { typed ->
                                        val phrase = GamerPhrases.limitLength(typed)
                                        texts = texts.toMutableList().also { it[position] = phrase }
                                        onChange(group, index, phrase)
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                    placeholder = { Text(defaultPhrase) },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next)
                                )
                            }
                        }
                    }
                }
            }

            item {
                OutlinedButton(onClick = { showResetDialog = true }, modifier = Modifier.fillMaxWidth()) {
                    Text(t("Reset to Defaults"), color = MaterialTheme.colorScheme.error)
                }
            }
        }
    }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            title = { Text(t("Reset to Defaults")) },
            text = { Text(t("This cannot be undone.")) },
            confirmButton = {
                TextButton(onClick = {
                    onReset()
                    texts = changedPhrases("", language)
                    showResetDialog = false
                }) { Text(t("Reset to Defaults"), color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) { Text(t("Cancel")) }
            }
        )
    }
}

private fun positionOf(group: GamerPhraseGroup, index: Int): Int =
    group.ordinal * GamerPhrases.PHRASES_PER_GROUP + index

/** The text of each field, in the order of [positionOf]. A default phrase is only a placeholder, so its text is empty. */
internal fun changedPhrases(stored: String, language: KeyboardLanguage): List<String> =
    GamerPhraseGroup.entries.flatMap { group ->
        val defaults = GamerPhrases.defaults(language, group)
        GamerPhrases.phrases(stored, language, group).mapIndexed { index, phrase ->
            if (phrase == defaults[index]) "" else phrase
        }
    }
