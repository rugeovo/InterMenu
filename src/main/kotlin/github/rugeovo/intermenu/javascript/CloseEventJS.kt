package github.rugeovo.intermenu.javascript

import org.bukkit.event.inventory.InventoryCloseEvent
import taboolib.module.ui.returnItems

class CloseEventJS(private val inventoryCloseEvent: InventoryCloseEvent){

    fun returnItems(slots: Array<*>) {
        inventoryCloseEvent.returnItems(slots.filterIsInstance<Int>())
    }

}