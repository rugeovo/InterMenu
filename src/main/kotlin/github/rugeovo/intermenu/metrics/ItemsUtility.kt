package github.rugeovo.intermenu.metrics

import github.rugeovo.intermenu.item.ItemStackCodec
import github.rugeovo.intermenu.item.MenuItemFactory
import github.rugeovo.intermenu.item.provider.ItemProviders
import org.bukkit.Material
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack

/** 保留原包名和方法签名，供已编译的扩展使用。 */
object ItemsUtility {
    @Deprecated("使用 ItemProviders.setFallbackProvider() 或 registerProvider() 代替")
    var itemBaseProvider: ((String) -> ItemStack?)? = null
        set(value) {
            field = value
            value?.let { ItemProviders.setFallbackProvider { id, _ -> it(id) } }
        }

    fun createMenuItem(config: Map<String, Any?>): ItemStack = MenuItemFactory.createMenuItem(config)

    fun createMenuItem(player: Player, material: Material, config: Map<String, Any?>): ItemStack =
        MenuItemFactory.createMenuItem(player, material, config)

    fun createMenuItem(item: ItemStack, config: Map<String, Any?>): ItemStack =
        MenuItemFactory.createMenuItem(item, config)

    fun getItemFromBase(identifier: String, player: Player? = null): ItemStack? =
        ItemProviders.getItem(identifier, player)

    fun ItemStack.itemstackToString(): String = ItemStackCodec.encode(this)
    fun String.stringToItemstack(): ItemStack = ItemStackCodec.decode(this)
}
