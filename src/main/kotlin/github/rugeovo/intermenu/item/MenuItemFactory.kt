package github.rugeovo.intermenu.item

import github.rugeovo.intermenu.item.provider.ItemProviders
import github.rugeovo.intermenu.platform.replacePlaceholder
import org.bukkit.Material
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack
import taboolib.platform.util.ItemBuilder

/** 菜单图标、物品绑定和脚本使用相同的基础物品选择和属性应用流程。 */
object MenuItemFactory {
    internal fun createBinding(display: Map<String, Any?>): ItemStack =
        build(null, Material.STONE, display, binding = true)

    fun createMenuItem(config: Map<String, Any?>): ItemStack = build(null, Material.STONE, config)

    fun createMenuItem(player: Player, material: Material, config: Map<String, Any?>): ItemStack =
        build(player, material, config)

    fun createMenuItem(item: ItemStack, config: Map<String, Any?>): ItemStack =
        ItemDisplay(config).applyTo(ItemBuilder(item))

    private fun build(player: Player?, fallback: Material, config: Map<String, Any?>, binding: Boolean = false): ItemStack {
        val cache = mutableMapOf<String, String>()
        val resolved = resolveDisplay(config) { text ->
            if ('%' !in text) text else cache.getOrPut(text) { text.replacePlaceholder(player) }
        }
        val name = resolved["material"]?.toString()
        val identifier = resolved["itembase"]?.toString() ?: name?.takeIf { ':' in it }
        val base = identifier?.let { ItemProviders.getItem(it, player) }
        if (binding && identifier != null) require(base != null && !base.type.isAir) {
            "Missing item provider or unknown binding '$identifier'"
        }
        val builder = if (base != null) {
            ItemBuilder(base)
        } else {
            ItemBuilder(name?.let { Material.getMaterial(it.uppercase()) } ?: fallback)
        }
        return ItemDisplay(resolved).applyTo(builder)
    }
}
