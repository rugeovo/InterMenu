package github.rugeovo.intermenu.menu.data

import org.bukkit.inventory.ItemStack

data class Bindings(
    val commands: List<String> = emptyList(),
    val items: List<ItemStack> = emptyList(),
)
