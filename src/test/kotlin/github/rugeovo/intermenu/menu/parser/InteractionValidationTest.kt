package github.rugeovo.intermenu.menu.parser

import github.rugeovo.intermenu.menu.data.MenuDefinition.Reload
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test

class InteractionValidationTest {
    private val parser = MenuParser(5)
    private val root = mapOf("layout" to listOf(" @A", "@"), "icons" to mapOf("A" to mapOf("display" to mapOf("material" to "PAPER"))))

    @Test
    fun `blank and unknown slots are locked by default`() {
        val menu = parser.parse(root)
        assertTrue(menu.inputSlots.isEmpty())
        assertEquals(Reload.KEEP, menu.reload)
        val input = parser.parse(root + mapOf("interaction" to mapOf("input-slots" to "@"),
            "permission" to "menu.use", "on-reload" to "close"))
        assertEquals(setOf(1, 9), input.inputSlots)
        assertEquals("menu.use", input.permission)
        assertEquals(Reload.CLOSE, input.reload)
        for (key in listOf("A", "?", " ", "AA")) {
            assertThrows(IllegalArgumentException::class.java) {
                parser.parse(root + ("interaction" to mapOf("input-slots" to key)))
            }
        }
    }

    @Test
    fun `static display and action errors carry paths and dynamic materials are deferred`() {
        fun parse(display: Map<String, Any>, actions: Map<String, String> = emptyMap()) =
            parser.parse(root + ("icons" to mapOf("A" to mapOf("display" to display, "actions" to actions))))
                .validateDisplays { it == "PAPER" }
        parse(mapOf("material" to "{node:dynamic}"))
        parse(mapOf("material" to "minecraft:paper"))
        for ((key, value) in mapOf("material" to "PAPERR", "amount" to 0, "lore" to "line")) {
            val error = assertThrows(IllegalArgumentException::class.java) { parse(mapOf(key to value)) }
            assertTrue(error.message!!.contains("icons.A.display.$key"))
        }
        val error = assertThrows(IllegalArgumentException::class.java) { parse(emptyMap(), mapOf("lefft" to "pass")) }
        assertTrue(error.message!!.contains("icons.A.actions.lefft"))
    }
}
