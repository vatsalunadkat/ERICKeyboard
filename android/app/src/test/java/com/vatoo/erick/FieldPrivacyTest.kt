package com.vatoo.erick

import android.text.InputType
import android.view.inputmethod.EditorInfo
import androidx.core.view.inputmethod.EditorInfoCompat
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FieldPrivacyTest {
    private val passwordTypes = mapOf(
        "password" to text(InputType.TYPE_TEXT_VARIATION_PASSWORD),
        "visible password" to text(InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD),
        "visible password without a class" to InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD,
        "web password" to text(InputType.TYPE_TEXT_VARIATION_WEB_PASSWORD),
        "password with flags" to
            (text(InputType.TYPE_TEXT_VARIATION_PASSWORD) or InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS),
        "number PIN" to (InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_VARIATION_PASSWORD),
    )

    private val otherTypes = mapOf(
        "none" to InputType.TYPE_NULL,
        "normal text" to text(InputType.TYPE_TEXT_VARIATION_NORMAL),
        "sentences" to (InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_CAP_SENTENCES),
        "email" to text(InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS),
        "web email" to text(InputType.TYPE_TEXT_VARIATION_WEB_EMAIL_ADDRESS),
        "web address" to text(InputType.TYPE_TEXT_VARIATION_URI),
        "number" to InputType.TYPE_CLASS_NUMBER,
        "phone" to InputType.TYPE_CLASS_PHONE,
        // The same variation bits as a number PIN and as a text password, in another class
        "text with the bits of a PIN" to text(InputType.TYPE_NUMBER_VARIATION_PASSWORD),
        "number with the bits of a password" to
            (InputType.TYPE_CLASS_NUMBER or InputType.TYPE_TEXT_VARIATION_PASSWORD),
    )

    @Test
    fun passwordsArePasswordsAndPrivate() {
        for ((name, type) in passwordTypes) {
            assertTrue(name, isPasswordType(type))
            assertTrue(name, isPrivateType(type, EditorInfo.IME_ACTION_DONE))
        }
    }

    @Test
    fun otherFieldsAreNotPrivate() {
        for ((name, type) in otherTypes) {
            assertFalse(name, isPasswordType(type))
            assertFalse(name, isPrivateType(type, EditorInfo.IME_ACTION_DONE or EditorInfo.IME_FLAG_NO_EXTRACT_UI))
        }
    }

    @Test
    fun aFieldThatAsksForNoLearningIsPrivateButNotAPassword() {
        val imeOptions = EditorInfo.IME_ACTION_SEARCH or EditorInfoCompat.IME_FLAG_NO_PERSONALIZED_LEARNING
        for ((name, type) in otherTypes) {
            assertTrue(name, isPrivateType(type, imeOptions))
            assertFalse(name, isPasswordType(type))
        }
    }

    @Test
    fun aShownPasswordStaysProtected() {
        assertTrue(staysProtected(wasProtected = true, isSameField = true, hasText = true))
    }

    @Test
    fun otherFieldsAfterAPasswordAreNotProtected() {
        assertFalse("an empty field on the same page", staysProtected(wasProtected = true, isSameField = true, hasText = false))
        assertFalse("a field of another app", staysProtected(wasProtected = true, isSameField = false, hasText = true))
        assertFalse("a normal field that restarts", staysProtected(wasProtected = false, isSameField = true, hasText = true))
    }

    private fun text(variation: Int): Int = InputType.TYPE_CLASS_TEXT or variation
}
