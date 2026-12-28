package com.vatoo.erick

/**
 * Knows whether Android starts another field or the same one again.
 * After a rotation, most apps build their screen again, and Android then starts the same field as a new one.
 */
internal class FieldStarts(private var orientation: Int) {
    private data class Field(val packageName: String?, val id: Int)

    private var field: Field? = null
    // Null when no field can be the one from before a rotation
    private var rotatedAtMs: Long? = null

    /** The platform calls this with each new configuration. */
    fun onOrientation(orientation: Int, nowMs: Long) {
        if (orientation == this.orientation) return
        this.orientation = orientation
        rotatedAtMs = nowMs
    }

    /** Call it once for each start. [hasEditor] is false when the user cannot type into what has the focus. */
    fun isNewField(packageName: String?, fieldId: Int, hasEditor: Boolean, restarting: Boolean, nowMs: Long): Boolean {
        val started = Field(packageName, fieldId)
        if (restarting) {
            // A web page also restarts the input for another field
            if (hasEditor) field = started
            return false
        }
        val isAfterRotation = rotatedAtMs?.let { nowMs - it <= LONGEST_REBUILD_MS } ?: false
        if (!hasEditor) return !isAfterRotation
        // Only once, because two fields can have the same id
        rotatedAtMs = null
        val isSameField = isAfterRotation && started == field
        field = started
        return !isSameField
    }

    private companion object {
        /** How long an app may take after a rotation until it starts its field again. */
        const val LONGEST_REBUILD_MS = 3_000L
    }
}
