package github.rugeovo.intermenu.javascript

import org.bukkit.event.inventory.InventoryCloseEvent
import taboolib.platform.util.giveItem

/** 先清空槽位，兼容重复调用及框架的 finally 兜底。 */
class CloseEventJS(private val event: InventoryCloseEvent) {
    fun returnItems(slots: Array<*>) = returnRemaining(slots.filterIsInstance<Int>())

    internal fun returnRemaining(slots: Iterable<Int>) {
        val inventory = event.inventory
        for (slot in slots) {
            if (slot !in 0 until inventory.size) continue
            val item = inventory.getItem(slot)?.clone() ?: continue
            if (item.type.isAir) continue
            inventory.clear(slot)
            event.player.giveItem(item)
        }
    }
}
