package github.rugeovo.intermenu.menu.placeholder

import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test

class PlaceholderRendererTest {
    init {
        PlaceholderMethods.register("echo") { it }
    }

    @Test
    fun `method arguments receive icon first and preserve nested script blocks`() {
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
    fun `external replacements stay literal in mixed titles names and lore`() {
        var calls = 0
        PlaceholderMethods.register("probe") { calls++; "%external%" }
        val value = PlaceholderContext.display("%external%:{probe:ok}:%external%") {
            it.replace("%external%", "{probe:literal}")
        }
        assertEquals("{probe:literal}:%external%:{probe:literal}", value)
        assertEquals(1, calls)
        assertThrows(IllegalArgumentException::class.java) { PlaceholderContext.script("{probe:abc}") }
        assertEquals(1, calls)
        assertEquals("papi %external%", PlaceholderContext.script("papi %external%"))
    }

    @Test
    fun `multiple registered calls keep literal text and escaped quotes intact`() {
        val input = """{page:2}/{echo:"a\"}b"}/{echo:ok}/{echo:unfinished"""
        val expected = """{page:2}/"a\"}b"/ok/{echo:unfinished"""
        assertEquals(expected, PlaceholderRenderer.replace(input, emptyMap()))
    }

    @Test
    fun `a replacement is never executed a second time`() {
        PlaceholderMethods.register("literal") { "{echo:keep}" }
        assertEquals("{echo:keep}", PlaceholderRenderer.replace("{literal:}", emptyMap()))
    }
}
