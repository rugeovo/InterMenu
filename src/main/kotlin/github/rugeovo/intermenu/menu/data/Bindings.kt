package github.rugeovo.intermenu.menu.data

import org.bukkit.inventory.ItemStack
import taboolib.library.configuration.ConfigurationSection

data class Bindings (
    val commands: List<String> = emptyList(),
    val items: List<ItemStack> = emptyList(),
)
