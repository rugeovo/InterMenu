package github.rugeovo.intermenu.javascript

import github.rugeovo.intermenu.menu.ChestMenu
import org.bukkit.Material
import org.bukkit.inventory.ItemStack

internal class MenuSlotsJS(private val chestMenu: ChestMenu) {
    private val definition get() = chestMenu.menu.definition

    private fun slots(char: String) = definition.slotsByKey[char.firstOrNull()].orEmpty()

    fun setCharItem(char: String, item: ItemStack) {
        slots(char).forEach { setSlotItem(it, item) }
    }

    fun getCharItems(char: String): Array<ItemStack> = slots(char)
        .mapNotNull(::getSlotItem)
        .filterNot { it.type == Material.AIR }
        .toTypedArray()

    fun setSlotItem(slot: Int, item: ItemStack) {
        val inventory = chestMenu.inventory ?: return
        if (slot in 0 until inventory.size) inventory.setItem(slot, item)
    }

    fun getSlotItem(slot: Int): ItemStack? {
        val inventory = chestMenu.inventory ?: return null
        return if (slot in 0 until inventory.size) inventory.getItem(slot) else null
    }

    fun getChar(slot: Int): Char = definition.keyAt(slot) ?: ' '
    fun getSlots(char: String): Array<Int> = slots(char).toTypedArray()
    fun getFirstSlot(char: String): Int = slots(char).firstOrNull() ?: -1
}
