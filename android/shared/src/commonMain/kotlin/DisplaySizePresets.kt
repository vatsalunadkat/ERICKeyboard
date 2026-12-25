package com.vatoo.erick.shared

/** The label size setting and the preview size setting. A platform stores [key]. */
enum class TextSizePreset(
    val key: String,
    /** For the characters and the action names on the dials. */
    val labelScale: Float,
    /** For the live preview, the suggestions and the block question in the top bar. */
    val previewScale: Float,
) {
    DEFAULT("default", labelScale = 1f, previewScale = 1f),
    LARGE("large", labelScale = 1.2f, previewScale = 1.25f),
    EXTRA_LARGE("extra_large", labelScale = 1.4f, previewScale = 1.5f);

    companion object {
        fun fromKey(key: String?): TextSizePreset = entries.firstOrNull { it.key == key } ?: DEFAULT
    }
}

/** The dial size setting. The dials grow into the empty space, and the keyboard keeps its height. */
enum class DialSizePreset(
    val key: String,
    /** For the space around and between the dials, as a part of the space at Default. */
    val emptySpaceScale: Float,
    private val fillProgress: Float,
) {
    DEFAULT("default", emptySpaceScale = 1f, fillProgress = 0f),
    LARGE("large", emptySpaceScale = 0.6f, fillProgress = 0.5f),
    MAXIMUM("maximum", emptySpaceScale = 0.3f, fillProgress = 1f);

    /** The part of its frame that a dial fills. Both ends come from the platform, because each one draws its own border. */
    fun fillFraction(defaultFraction: Float, largestFraction: Float): Float =
        defaultFraction + (largestFraction - defaultFraction) * fillProgress

    companion object {
        fun fromKey(key: String?): DialSizePreset = entries.firstOrNull { it.key == key } ?: DEFAULT
    }
}
