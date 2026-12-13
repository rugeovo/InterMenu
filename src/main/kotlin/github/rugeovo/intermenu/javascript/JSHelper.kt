package github.rugeovo.intermenu.javascript

import github.rugeovo.intermenu.menu.ChestMenu
import github.rugeovo.intermenu.menu.MenuConfig
import github.rugeovo.intermenu.menu.script.immediateValue
import org.bukkit.inventory.ItemStack
import taboolib.module.ui.type.Chest

/** menu-js 的 menu 对象。保留显式 Java 重载，避免 Nashorn 依赖 Kotlin 默认参数。 */
class JSHelper(private val chest: Chest, private val chestMenu: ChestMenu) {
    private val slots = MenuSlotsJS(chestMenu)
    private val items = MenuItemsJS(chestMenu)

    fun setCharItem(char: String, item: ItemStack) = slots.setCharItem(char, item)
    fun getCharItems(char: String): Array<ItemStack> = slots.getCharItems(char)
    fun setSlotItem(slot: Int, item: ItemStack) = slots.setSlotItem(slot, item)
    fun getSlotItem(slot: Int): ItemStack? = slots.getSlotItem(slot)
    fun getChar(slot: Int): Char = slots.getChar(slot)
    fun getSlots(char: String): Array<Int> = slots.getSlots(char)
    fun getFirstSlot(char: String): Int = slots.getFirstSlot(char)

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

    fun getItemStack(path: String): ItemStack = items.getItemStack(path)
    fun getItemStack(path: String, index: Int): ItemStack = items.getItemStack(path, index)
    fun getItemStacks(path: String): Array<ItemStack> = items.getItemStacks(path)
    fun getItemFromBase(dataBase: String, amount: Int): ItemStack? = items.getItemFromBase(dataBase, amount)
    fun getItemFromBase(dataBase: String): ItemStack? = items.getItemFromBase(dataBase)

    @JvmOverloads
    fun open(menuId: String, vars: Map<*, *> = emptyMap<String, Any>()) {
        val menu = MenuConfig[menuId] ?: return
        ChestMenu(chestMenu.player, menu).openChestMenu(vars.entries.associate { it.key.toString() to it.value })
    }

    /** 读取现行的服务端菜单配置，供跨菜单校验商品等数据。 */
    fun getMenuConfig(id: String): ConfigurationJS? = MenuConfig[id]?.let { ConfigurationJS(it.config) }

    fun setVar(key: String, value: Any?) = chestMenu.setVariable(key, value)
    fun getVar(key: String): Any? = chestMenu.vars[key]
    fun removeVar(key: String) { chestMenu.vars.remove(key) }
    fun hasVar(key: String): Boolean = chestMenu.vars.containsKey(key)
}
