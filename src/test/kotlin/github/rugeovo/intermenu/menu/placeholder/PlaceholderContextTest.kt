package github.rugeovo.intermenu.menu.placeholder

import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test

class PlaceholderContextTest {
    @Test
    fun `nested context restores outer icon even on failure`() {
        PlaceholderContext.with(mapOf("icon" to "x")) {
            assertThrows(IllegalArgumentException::class.java) {
                PlaceholderContext.with(mapOf("icon" to "y")) {
                    assertEquals("y", PlaceholderContext.replace("@icon@"))
                    throw IllegalArgumentException("test")
                }
            }
            assertEquals("x", PlaceholderContext.replace("@icon@"))
        }
        assertTrue(PlaceholderContext.getPlaceholders().isEmpty())
    }
}
