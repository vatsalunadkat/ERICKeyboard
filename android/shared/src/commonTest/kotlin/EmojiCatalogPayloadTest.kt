package com.vatoo.erick.shared

import kotlin.test.Test
import kotlin.test.assertTrue

class EmojiCatalogPayloadTest {

    // The JSON reader of iOS refuses the whole text for one mistake, and the emoji panel is then empty
    @Test
    fun theCatalogIsValidJson() {
        assertTrue(JsonText.isValid(EmojiCatalogPayload.load()))
    }
}
