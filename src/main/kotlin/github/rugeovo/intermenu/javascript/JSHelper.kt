package github.rugeovo.intermenu.javascript

import github.rugeovo.intermenu.menu.ChestMenu
import github.rugeovo.intermenu.menu.MenuConfig
import github.rugeovo.intermenu.menu.immediateValue
import github.rugeovo.intermenu.metrics.ItemsUtility
import org.bukkit.Material
import org.bukkit.inventory.ItemStack
import taboolib.module.ui.type.Chest

/** menu-js 的 menu 对象。保留显式 Java 重载，避免 Nashorn 依赖 Kotlin 默认参数。 */
class JSHelper(private val chest: Chest, private val chestMenu: ChestMenu) {
    private val definition get() = chestMenu.menu.definition
    private val config get() = chestMenu.menu.config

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

    fun updateTitle(title: String) = chestMenu.updateTitle(chest, title)
    fun update() = chestMenu.update()
    fun update(char: String) = chestMenu.update(char)
    fun update(slot: Int) = chestMenu.update(slot)
    fun refresh() = chestMenu.refresh()
    fun refresh(char: String) = chestMenu.refresh(char)
    fun refresh(slot: Int) = chestMenu.refresh(slot)

    @JvmOverloads
    fun runKether(script: String, value: Map<String, Any> = emptyMap()): Any? =
        chestMenu.scripts.evaluate(script, value).immediateValue()

    @JvmOverloads
    fun runKether(scripts: Array<*>, value: Map<String, Any> = emptyMap()): Any? =
        runKether(scripts.filterIsInstance<String>().joinToString("\n"), value)

    fun getItemStack(path: String): ItemStack =
        buildItem(config.getConfigurationSection(path)?.toMap().orEmpty())

    fun getItemStack(path: String, index: Int): ItemStack {
        val entry = config.getList(path)?.getOrNull(index) as? Map<*, *> ?: return ItemStack(Material.AIR)
        return fromEntry(entry)
    }

    fun getItemStacks(path: String): Array<ItemStack> = config.getMapList(path).map(::fromEntry).toTypedArray()

    private fun fromEntry(entry: Map<*, *>): ItemStack {
        val display = entry["display"] as? Map<*, *> ?: emptyMap<Any, Any>()
        return buildItem(display.entries.associate { it.key.toString() to it.value })
    }

    private fun buildItem(display: Map<String, Any?>) = chestMenu.scripts.scoped(null) {
        ItemsUtility.createMenuItem(chestMenu.player, Material.STONE, display)
    }

    fun getItemFromBase(dataBase: String, amount: Int): ItemStack? =
        getItemFromBase(dataBase)?.clone()?.apply { this.amount = amount }

    fun getItemFromBase(dataBase: String): ItemStack? = ItemsUtility.getItemFromBase(dataBase, chestMenu.player)

    @JvmOverloads
    fun open(menuId: String, vars: Map<*, *> = emptyMap<String, Any>()) {
        val menu = MenuConfig[menuId] ?: return
        ChestMenu(chestMenu.player, menu).openChestMenu(vars.entries.associate { it.key.toString() to it.value })
    }

    fun setVar(key: String, value: Any?) = chestMenu.setVariable(key, value)
    fun getVar(key: String): Any? = chestMenu.vars[key]
    fun removeVar(key: String) { chestMenu.vars.remove(key) }
    fun hasVar(key: String): Boolean = chestMenu.vars.containsKey(key)
}
