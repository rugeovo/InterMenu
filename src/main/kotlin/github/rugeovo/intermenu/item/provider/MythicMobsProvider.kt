package github.rugeovo.intermenu.item.provider

import io.lumine.mythic.bukkit.MythicBukkit
import org.bukkit.inventory.ItemStack

internal fun mythicItem(id: String): ItemStack? = MythicBukkit.inst().itemManager.getItemStack(id)
