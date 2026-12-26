package com.vatoo.erick

import android.text.InputType
import androidx.core.view.inputmethod.EditorInfoCompat

internal fun isPasswordType(inputType: Int): Boolean {
    val variation = inputType and InputType.TYPE_MASK_VARIATION
    return when (inputType and InputType.TYPE_MASK_CLASS) {
        // Many apps show a password with only the variation, and forget the class
        InputType.TYPE_CLASS_TEXT, InputType.TYPE_NULL -> variation in PASSWORD_VARIATIONS
        InputType.TYPE_CLASS_NUMBER -> variation == InputType.TYPE_NUMBER_VARIATION_PASSWORD
        else -> false
    }
}

/** A password, or a field that asks for no learning, such as one in a private browser tab. */
internal fun isPrivateType(inputType: Int, imeOptions: Int): Boolean =
    isPasswordType(inputType) || (imeOptions and EditorInfoCompat.IME_FLAG_NO_PERSONALIZED_LEARNING) != 0

/**
 * Whether a field that was protected, as a password or as a private field, still is.
 * "Show password" restarts the input with a normal text type while the password is still in the field.
 * After a rotation, the app can start the same field again with that type.
 * A web page also restarts it when the user goes to another field, so after a password there,
 * the text fields that have text stay protected until the user goes to an empty one.
 */
internal fun staysProtected(wasProtected: Boolean, isSameField: Boolean, hasText: Boolean): Boolean =
    wasProtected && isSameField && hasText

private val PASSWORD_VARIATIONS = setOf(
    InputType.TYPE_TEXT_VARIATION_PASSWORD,
    InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD,
    InputType.TYPE_TEXT_VARIATION_WEB_PASSWORD
)
