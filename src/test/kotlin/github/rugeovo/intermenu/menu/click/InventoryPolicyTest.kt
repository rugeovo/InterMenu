package github.rugeovo.intermenu.menu.click

import github.rugeovo.intermenu.menu.click.InventoryPolicy.Decision.*
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class InventoryPolicyTest {
    @Test
    fun `only declared inputs accept vanilla transfers and bottom clicks never dispatch buttons`() {
        fun decide(slot: Int, action: String) = InventoryPolicy.decide(slot, 9, setOf(3), action)
        assertEquals(BLOCK, decide(-999, "NOTHING"))
        assertEquals(BLOCK, decide(15, "MOVE_TO_OTHER_INVENTORY"))
        assertEquals(BLOCK, decide(10, "COLLECT_TO_CURSOR"))
        assertEquals(LOCAL, decide(12, "PICKUP_ALL"))
        assertEquals(INPUT, decide(3, "PLACE_ALL"))
        assertEquals(INPUT, decide(3, "MOVE_TO_OTHER_INVENTORY"))
        assertEquals(BLOCK, decide(3, "HOTBAR_SWAP"))
        assertEquals(BLOCK, decide(3, "CLONE_STACK"))
        assertEquals(BUTTON, decide(1, "PICKUP_ALL"))
        assertEquals(BUTTON, decide(0, "MOVE_TO_OTHER_INVENTORY"))
    }
}
