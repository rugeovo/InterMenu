package github.rugeovo.intermenu.menu

import github.rugeovo.intermenu.menu.placeholder.PlaceholderContext
import github.rugeovo.intermenu.menu.placeholder.PlaceholderMethods
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import java.util.concurrent.CompletableFuture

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

    @Test
    fun `method arguments receive icon first and preserve nested script blocks`() {
        PlaceholderMethods.register("echo") { it }
        assertEquals("tell \"}\"", PlaceholderContext.replace("{echo:tell \"}\"}"))
        PlaceholderContext.with(mapOf("icon" to "#")) {
            val text = "{echo:if true then { tell @icon@ } else { tell 0 }}"
            assertEquals("if true then { tell # } else { tell 0 }", PlaceholderContext.replace(text))
        }
    }

    @Test
    fun `javascript object literals and malformed placeholders survive interpolation`() {
        val input = "menu.open('shop', {page:2}) &{#ffeeaa} {echo:incomplete"
        assertEquals(input, PlaceholderContext.replace(input))
    }

    @Test
    fun `synchronous expression never waits for an unfinished future`() {
        val pending = CompletableFuture<Any?>()
        assertThrows(IllegalStateException::class.java) { pending.immediateValue() }
        pending.complete("ready")
        assertEquals("ready", pending.immediateValue())
    }
}
