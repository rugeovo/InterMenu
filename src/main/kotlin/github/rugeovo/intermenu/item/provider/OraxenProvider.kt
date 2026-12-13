package github.rugeovo.intermenu.item.provider

import io.th0rgal.oraxen.api.OraxenItems
import org.bukkit.inventory.ItemStack

internal fun oraxenItem(id: String): ItemStack? = OraxenItems.getItemById(id)?.build()
