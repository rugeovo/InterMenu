package github.rugeovo.intermenu.item.provider

import net.Indyuce.mmoitems.MMOItems
import org.bukkit.inventory.ItemStack

internal fun mmoItem(id: String): ItemStack? {
    val parts = id.split(':', limit = 2)
    if (parts.size != 2) return null
    val plugin = MMOItems.plugin
    return plugin.getItem(plugin.types.get(parts[0]), parts[1])
}
