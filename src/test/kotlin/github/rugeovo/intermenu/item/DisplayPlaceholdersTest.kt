package github.rugeovo.intermenu.item

import github.rugeovo.intermenu.menu.placeholder.PlaceholderContext
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test

class DisplayPlaceholdersTest {
    @Test
    fun `nested replacements preserve the original display and non-string values`() {
        val raw = mapOf(
            "name" to "@icon@",
            "lore" to listOf("@icon@", 2, null),
            "texture" to mapOf("value" to "value-@icon@")
        )
        val result = PlaceholderContext.with(mapOf("icon" to "A")) { resolveDisplay(raw) }
        assertEquals("A", result["name"])
        assertEquals(listOf("A", 2, null), result["lore"])
        assertEquals(mapOf("value" to "value-A"), result["texture"])
        assertEquals("@icon@", raw["name"])
        assertEquals(raw, resolveDisplay(raw))
    }
}
