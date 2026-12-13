package github.rugeovo.intermenu.item.provider

import dev.lone.itemsadder.api.CustomStack
import org.bukkit.inventory.ItemStack

internal fun itemsAdderItem(id: String): ItemStack? = CustomStack.getInstance(id)?.itemStack
