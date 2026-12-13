package github.rugeovo.intermenu.menu.render

import github.rugeovo.intermenu.menu.data.IconState
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test

class SlotStatesTest {
    private val states = SlotStates()
    private val empty = IconState(mapOf("name" to "empty"))
    private val filled = IconState(mapOf("name" to "Alex"), mapOf("left" to "visit Alex"))

    @Test
    fun `single slot refresh does not make every empty slot clickable`() {
        val slots = listOf(0, 1, 2)
        val items = mutableMapOf<Int, String>()
        var builds = 0
        fun draw(target: List<Int>, state: IconState?) {
            states.draw(target, state, { icon ->
                builds++
                icon.display["name"].toString()
            }) { slot, name -> items[slot] = name }
        }
        draw(slots, empty)
        assertEquals(1, builds)
        draw(listOf(1), filled)
        draw(slots, null)
        assertEquals(4, builds)
        assertEquals(mapOf(0 to "empty", 1 to "Alex", 2 to "empty"), items)
        assertTrue(states[0]?.actions.orEmpty().isEmpty())
        assertEquals("visit Alex", states[1]?.actions?.get("left"))
        assertTrue(states[2]?.actions.orEmpty().isEmpty())
    }

    @Test
    fun `failed render drops only the affected slot actions`() {
        states.draw(listOf(0, 1), filled, { it }) { _, _ -> }
        states.forget(listOf(1))
        assertSame(filled, states[0])
        assertNull(states[1])
    }

    @Test
    fun `failed item build cannot change click behavior`() {
        states.draw(listOf(0), empty, { it }) { _, _ -> }
        assertThrows(IllegalStateException::class.java) {
            states.draw<Unit>(listOf(0), filled, { error("build failed") }) { _, _ -> }
        }
        assertSame(empty, states[0])
    }
}
