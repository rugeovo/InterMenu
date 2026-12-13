package github.rugeovo.intermenu.javascript

import github.rugeovo.intermenu.item.MenuItemFactory
import github.rugeovo.intermenu.item.provider.ItemProviders
import github.rugeovo.intermenu.menu.ChestMenu
import org.bukkit.Material
import org.bukkit.inventory.ItemStack

internal class MenuItemsJS(private val chestMenu: ChestMenu) {
    private val config get() = chestMenu.menu.config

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
        MenuItemFactory.createMenuItem(chestMenu.player, Material.STONE, display)
    }

    fun getItemFromBase(dataBase: String, amount: Int): ItemStack? =
        getItemFromBase(dataBase)?.clone()?.apply { this.amount = amount }

    fun getItemFromBase(dataBase: String): ItemStack? = ItemProviders.getItem(dataBase, chestMenu.player)
}
