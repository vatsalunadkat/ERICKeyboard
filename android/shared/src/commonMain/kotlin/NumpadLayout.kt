package com.vatoo.erick.shared

enum class NumpadAction {
    SPACE, BACKSPACE, CHANGE_PAGE
}

/**
 * A key of the number pad. A key without an [action] types its [label].
 * Pass [label] and [spokenName], the name for screen readers, through [ErickAppTranslations].
 */
data class NumpadKey(
    val label: String,
    val action: NumpadAction? = null,
    val spokenName: String = label
)

/** The pages of the number pad, as rows of keys. Both platforms draw the pad from this list. */
object NumpadLayout {
    const val COLUMNS = 4

    private val backspace = NumpadKey("⌫", NumpadAction.BACKSPACE, "Backspace")

    val pages: List<List<List<NumpadKey>>> = listOf(
        listOf(
            textKeys("1", "2", "3", "+"),
            textKeys("4", "5", "6", "-"),
            textKeys("7", "8", "9", ","),
            textKeys(".", "0") + backspace + NumpadKey("#+=", NumpadAction.CHANGE_PAGE, "More symbols")
        ),
        listOf(
            textKeys("(", ")", "*", "+"),
            textKeys("/", "#", "%", "-"),
            textKeys("=", ":", "$", ","),
            textKeys(".") + NumpadKey("Space", NumpadAction.SPACE) + backspace +
                NumpadKey("123", NumpadAction.CHANGE_PAGE, "Numbers")
        )
    )

    private fun textKeys(vararg texts: String): List<NumpadKey> = texts.map { NumpadKey(it) }
}
