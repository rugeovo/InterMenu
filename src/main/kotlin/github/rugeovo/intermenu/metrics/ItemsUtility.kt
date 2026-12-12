package github.rugeovo.intermenu.metrics

import github.rugeovo.intermenu.item.ItemDisplay
import github.rugeovo.intermenu.menu.placeholder.PlaceholderContext
import org.bukkit.Material
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack
import github.rugeovo.intermenu.kether.replacePlaceholder
import taboolib.platform.util.ItemBuilder
import taboolib.platform.util.deserializeToItemStack
import taboolib.platform.util.serializeToByteArray
import java.util.Base64

/** 对外保留原有物品 API，菜单图标、绑定物品和 JS 使用同一套构建流程。 */
object ItemsUtility {
    @Deprecated("使用 ItemBaseProviders.setFallbackProvider() 或 registerProvider() 代替")
    var itemBaseProvider: ((String) -> ItemStack?)? = null
        set(value) {
            field = value
            value?.let { ItemBaseProviders.setFallbackProvider { id, _ -> it(id) } }
        }

    fun createMenuItem(config: Map<String, Any?>): ItemStack = build(null, Material.STONE, config)

    fun createMenuItem(player: Player, material: Material, config: Map<String, Any?>): ItemStack =
        build(player, material, config)

    fun createMenuItem(item: ItemStack, config: Map<String, Any?>): ItemStack =
        ItemDisplay(config).applyTo(ItemBuilder(item))

    private fun build(player: Player?, fallback: Material, config: Map<String, Any?>): ItemStack {
        val resolved = config.mapValues { resolve(it.value, player) }
        val name = resolved["material"]?.toString()
        val identifier = resolved["itembase"]?.toString() ?: name?.takeIf { ':' in it }
        val base = identifier?.let { getItemFromBase(it, player) }
        val builder = if (base != null) {
            ItemBuilder(base)
        } else {
            ItemBuilder(name?.let { Material.getMaterial(it.uppercase()) } ?: fallback)
        }
        return ItemDisplay(resolved).applyTo(builder)
    }

    private fun resolve(value: Any?, player: Player?): Any? = when (value) {
        is String -> PlaceholderContext.replace(if (player == null) value.replacePlaceholder() else value.replacePlaceholder(player))
        is Map<*, *> -> value.mapValues { resolve(it.value, player) }
        is List<*> -> value.map { resolve(it, player) }
        else -> value
    }

    fun getItemFromBase(identifier: String, player: Player? = null): ItemStack? =
        ItemBaseProviders.getItem(identifier, player)

    fun ItemStack.itemstackToString(): String = Base64.getEncoder().encodeToString(serializeToByteArray())
    fun String.stringToItemstack(): ItemStack = Base64.getDecoder().decode(this).deserializeToItemStack()
}
