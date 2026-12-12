package github.rugeovo.intermenu.menu

import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test

class MenuParserTest {
    private val parser = MenuParser(5)

    @Test
    fun `short rows keep physical slot numbers and empty input slots`() {
        val menu = parser.parse(mapOf("layout" to listOf("A", " @A")))
        assertEquals(listOf(0, 11), menu.slotsByKey['A'])
        assertEquals('@', menu.keyAt(10))
        assertNull(menu.keyAt(1))
        assertNull(menu.keyAt(-1))
        assertNull(menu.keyAt(18))
        assertTrue(menu.icons.isEmpty())
    }

    @Test
    fun `variants choose highest matching priority and keep actions with display`() {
        val icon = mapOf(
            "display" to mapOf("name" to "default"),
            "actions" to mapOf("all" to "default action"),
            "icons" to mapOf(
                2 to mapOf("condition" to "second", "display" to mapOf("name" to "second")),
                10 to mapOf("condition" to "first", "display" to mapOf("name" to "first"),
                    "actions" to mapOf("left" to "first action"))
            ),
            "cooldown" to 0.25
        )
        val parsed = parser.parse(mapOf("layout" to listOf("xx"), "icons" to mapOf("x" to icon)))
        val x = parsed.icons.getValue('x')
        val calls = mutableListOf<String>()
        val selected = x.resolve { calls.add(it) }
        assertEquals(listOf("first"), calls)
        assertEquals("first", selected.display["name"])
        assertEquals("first action", selected.actions["left"])
        assertTrue(x.resolve { it == "second" }.actions.isEmpty())
        assertEquals("default action", x.resolve { false }.actions["all"])
        assertEquals(250L, x.cooldownMillis)
    }

    @Test
    fun `invalid layout and malformed icons identify the configuration node`() {
        val cases = listOf(
            emptyMap<String, Any>() to "layout",
            mapOf("layout" to List(7) { "x" }) to "layout",
            mapOf("layout" to listOf("0123456789")) to "layout[0]",
            mapOf("layout" to "x", "task" to mapOf("period" to "oops")) to "task.period",
            mapOf("layout" to "x", "bindings" to mapOf("commands" to listOf("/im"))) to "bindings.commands",
            mapOf("layout" to "x", "icons" to mapOf("x" to emptyMap<String, Any>())) to "icons.x.display",
            mapOf("layout" to "x", "icons" to mapOf("x" to mapOf("cooldown" to Double.NaN))) to "icons.x.cooldown"
        )
        for ((root, node) in cases) {
            val error = assertThrows(RuntimeException::class.java) { parser.parse(root) }
            assertTrue(error.message.orEmpty().contains(node), error.message)
        }
    }

    @Test
    fun `period is clamped once and a disabled task stays disabled`() {
        val adjusted = mutableListOf<Long>()
        val parser = MenuParser(5) { requested, _ -> adjusted.add(requested) }
        fun task(period: Int) = parser.parse(mapOf("layout" to "x", "task" to mapOf("period" to period, "script" to "pass"))).task
        assertFalse(task(0).isValid)
        assertFalse(task(-1).isValid)
        assertEquals(5L, task(2).period)
        assertEquals(6L, task(6).period)
        assertEquals(listOf(2L), adjusted)
    }

    @Test
    fun `commands normalize once and item order matches ids`() {
        val bindings = mapOf(
            "commands" to listOf("SHOP", "/shop", "other"),
            "items" to listOf("STONE", "PAPER").map { mapOf("display" to mapOf("material" to it)) }
        )
        val menu = parser.parse(mapOf("layout" to "#", "bindings" to bindings))
        assertEquals(listOf("shop", "other"), menu.commands)
        assertEquals(listOf("STONE", "PAPER"), menu.itemDisplays.map { it["material"] })
    }

    @Test
    fun `cooldowns are per icon and refused clicks do not extend them`() {
        var time = 0L
        val cooldowns = ClickCooldowns { time }
        assertNull(cooldowns.tryClick('x', 250))
        assertNull(cooldowns.tryClick('y', 250))
        time = 100
        assertEquals(0.2, cooldowns.tryClick('x', 250))
        time = 249
        assertEquals(0.1, cooldowns.tryClick('x', 250))
        time = 250
        assertNull(cooldowns.tryClick('x', 250))
    }
}
