package com.vatoo.erick

import android.graphics.Typeface
import android.text.SpannableString
import android.text.Spanned
import android.text.style.StyleSpan
import android.text.style.UnderlineSpan
import com.vatoo.erick.shared.Suggestion
import com.vatoo.erick.shared.SuggestionType

/** Shows what a tap does: the letters that it adds are bold, and a correction has a line under it. */
internal fun suggestionText(suggestion: Suggestion): CharSequence {
    val text = SpannableString(suggestion.text)
    when (suggestion.type) {
        SuggestionType.COMPLETION ->
            text.setSpan(StyleSpan(Typeface.BOLD), suggestion.typedLength, text.length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
        SuggestionType.CORRECTION -> text.setSpan(UnderlineSpan(), 0, text.length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
        SuggestionType.NEXT_WORD -> Unit
    }
    return text
}

/** What a screen reader says, for example "Correction, their". */
internal fun suggestionDescription(suggestion: Suggestion, languageKey: String): String =
    "${erickText(languageKey, suggestion.type.textKey)}, ${suggestion.text}"
