package github.rugeovo.intermenu.defaults

import github.rugeovo.intermenu.menu.parser.MenuParser
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.ValueSource

class BundledMenusTest {
    @ParameterizedTest
    @ValueSource(strings = ["ch", "en"])
    fun `starter pack is independent and locked by default`(language: String) {
        val menus = loadDefaults(language, "menus", "starter").map(MenuParser(5)::parse)
        assertEquals(2, menus.size)
        assertEquals(listOf("imenu"), menus.flatMap { it.commands })
        assertTrue(menus.all { it.inputSlots.isEmpty() && it.permission == null })
        assertTrue(menus.none { it.task.isValid })
    }

    @ParameterizedTest
    @ValueSource(strings = ["ch", "en"])
    fun `all bundled menus parse`(language: String) {
        val menus = loadDefaults(language, "menus").map(MenuParser(5)::parse)
        assertEquals(11, menus.size)
        assertTrue(menus.any { "shop" in it.commands })
    }
}
