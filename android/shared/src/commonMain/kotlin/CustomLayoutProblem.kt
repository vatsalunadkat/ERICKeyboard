package com.vatoo.erick.shared

/** Why ERICK refuses a custom layout. [message] is the English text for the user, with a translation in [ErickAppTranslations]. */
sealed class CustomLayoutProblem(val message: String) {
    data object NoName : CustomLayoutProblem("The layout needs a name.")

    data object LongName : CustomLayoutProblem("The name is longer than ${CustomLayoutManager.MAX_NAME_LENGTH} characters.")

    /** The characters that are in more than one place of the same mode. */
    data class DoubleCharacters(val normal: List<String>, val shifted: List<String>) :
        CustomLayoutProblem("These characters are in more than one place. Keep each one in only one place:")

    /** A missing direction or a wrong number of places. The editors cannot make such a layout, so this is an error in ERICK. */
    data object Incomplete : CustomLayoutProblem("The layout is incomplete because of an error in ERICK.")

    companion object {
        /** The text for the user, with each problem on a new line. */
        fun text(problems: List<CustomLayoutProblem>, language: KeyboardLanguage): String {
            fun t(english: String) = ErickAppTranslations.text(language, english)
            // The names of the tabs in the editor
            fun line(tab: String, characters: List<String>) =
                "${t(tab)}: ${characters.joinToString(" ") { if (it.isBlank()) t("Space") else it }}"

            return problems.flatMap { problem ->
                buildList {
                    add(t(problem.message))
                    if (problem is DoubleCharacters) {
                        if (problem.normal.isNotEmpty()) add(line("Normal", problem.normal))
                        if (problem.shifted.isNotEmpty()) add(line("Shifted", problem.shifted))
                    }
                }
            }.joinToString("\n")
        }
    }
}
