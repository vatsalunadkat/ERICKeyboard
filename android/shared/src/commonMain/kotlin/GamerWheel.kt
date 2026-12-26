package com.vatoo.erick.shared

/** A page of the wheel. The pages with phrases have a [group]. */
enum class GamerPage(val group: GamerPhraseGroup? = null) {
    START,
    CALLOUTS(GamerPhraseGroup.CALLOUTS),
    COUNTS(GamerPhraseGroup.COUNTS),
    REQUESTS(GamerPhraseGroup.REQUESTS),
    REACTIONS(GamerPhraseGroup.REACTIONS),
    SOCIAL(GamerPhraseGroup.SOCIAL),
    KEYS
}

enum class GamerAction {
    OPEN_PAGE, TYPE_PHRASE, ENTER, BACKSPACE, SPACE, LETTERS, NUMBERS
}

/**
 * One of the six fields of the wheel. [label] and [spokenName], the name for screen readers, are already in the
 * keyboard language: do not translate them again, because a phrase of the user can be a word that the app translates.
 * [centerDegrees] is the middle of the field: 0 is right and 90 is down. The field goes 30 degrees to each side.
 */
data class GamerField(
    val direction: Direction,
    val centerDegrees: Int,
    val label: String,
    val spokenName: String,
    val action: GamerAction,
    /** The page that [GamerAction.OPEN_PAGE] shows. Back shows the first page. */
    val opens: GamerPage? = null
)

/** What the platform draws: always six [fields], and the direction under the finger or the stick, or NONE. */
data class GamerWheelState(val fields: List<GamerField>, val highlighted: Direction)

/** [UP] chooses the highlighted field, as a lift does on the dials. [CANCEL] is for a touch that the system takes away. */
enum class GamerTouch {
    DOWN_OR_MOVE, UP, CANCEL
}

/** The pages of the wheel in gamer mode. The directions are the ones of the 6-section dial. */
internal object GamerWheel {
    // Straight up is the line between N and NE, because the 6-section dial is turned by 30 degrees
    private const val FIRST_CENTER_DEGREES = 240
    private const val FIELD_DEGREES = 60

    private val directions = KeyboardLogic().apply { dialSectionMode = DialSectionMode.SIX_SECTION }

    fun directionAt(x: Float, y: Float): Direction = directions.getDirectionFromXY(x, y)

    /** The fields in the order N, NE, SE, S, SW, NW. [changes] comes from [GamerPhrases.readChanges]. */
    fun fields(page: GamerPage, language: KeyboardLanguage, changes: Map<String, String>): List<GamerField> {
        val contents = when {
            page == GamerPage.START ->
                GamerPage.entries.mapNotNull { target -> target.group?.let { pageContent(it.title, target) } } +
                    pageContent("Keys", GamerPage.KEYS)
            page.group != null ->
                GamerPhrases.phrases(changes, language, page.group)
                    .map { Content(it, action = GamerAction.TYPE_PHRASE, isPhrase = true) } + back
            else -> keys + back
        }
        return contents.mapIndexed { index, content ->
            GamerField(
                direction = KeyboardLogic.directions6[index],
                centerDegrees = (FIRST_CENTER_DEGREES + index * FIELD_DEGREES) % 360,
                label = content.textIn(language, content.label),
                spokenName = content.textIn(language, content.spokenName),
                action = content.action,
                opens = content.opens
            )
        }
    }

    private class Content(
        val label: String,
        val spokenName: String = label,
        val action: GamerAction,
        val opens: GamerPage? = null,
        private val isPhrase: Boolean = false
    ) {
        fun textIn(language: KeyboardLanguage, text: String): String =
            if (isPhrase) text else ErickAppTranslations.text(language, text)
    }

    private val back = pageContent("Back", GamerPage.START)

    private val keys = listOf(
        Content("Enter", action = GamerAction.ENTER),
        Content("⌫", spokenName = "Backspace", action = GamerAction.BACKSPACE),
        Content("Space", action = GamerAction.SPACE),
        Content("Letters", action = GamerAction.LETTERS),
        Content("Numbers", action = GamerAction.NUMBERS)
    )

    private fun pageContent(label: String, page: GamerPage) =
        Content(label, action = GamerAction.OPEN_PAGE, opens = page)
}

internal enum class WheelPointer {
    TOUCH, LEFT_STICK, RIGHT_STICK
}

/** Where the finger and the two sticks are. It follows the sticks also while the wheel is closed. */
internal class WheelPointers {
    private val directions = mutableMapOf<WheelPointer, Direction>()
    private val ignored = mutableSetOf<WheelPointer>()

    // With more than one, the first in the order of WheelPointer counts
    private val active: WheelPointer?
        get() = WheelPointer.entries.firstOrNull { it !in ignored && isHeld(it) }

    val highlighted: Direction get() = active?.let { directions[it] } ?: Direction.NONE

    fun move(pointer: WheelPointer, direction: Direction) {
        directions[pointer] = direction
    }

    /** Returns the direction that this release chooses, or NONE. */
    fun release(pointer: WheelPointer): Direction {
        val chosen = if (pointer == active) highlighted else Direction.NONE
        directions.remove(pointer)
        ignored.remove(pointer)
        return chosen
    }

    /** What is held now was meant for another page or for the dials, so it chooses nothing until its release. */
    fun ignoreHeld() {
        ignored += WheelPointer.entries.filter(::isHeld)
    }

    fun isIgnored(pointer: WheelPointer): Boolean = pointer in ignored

    private fun isHeld(pointer: WheelPointer): Boolean =
        (directions[pointer] ?: Direction.NONE) != Direction.NONE
}
