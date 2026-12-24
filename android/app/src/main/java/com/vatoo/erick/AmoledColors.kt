package com.vatoo.erick

import android.graphics.Color

/** The surface colors of the AMOLED Black theme. Text and icons are the dark theme's. */
internal object AmoledColors {
    val BACKGROUND = Color.BLACK
    val INNER_DIAL = Color.parseColor("#0A0A0A")

    /** Preview capsule, suggestion bar, mode badge, buttons and the selected chip. */
    val RAISED = Color.parseColor("#1A1A1A")

    /** A border or divider drawn on a [RAISED] surface. */
    val RAISED_BORDER = Color.parseColor("#2A2A2A")

    /** For icons that are not already white, such as the settings gear. */
    val TEXT = Color.WHITE
}
