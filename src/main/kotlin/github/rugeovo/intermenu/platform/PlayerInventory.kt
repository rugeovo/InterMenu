package github.rugeovo.intermenu.platform

import org.bukkit.entity.Player
import org.bukkit.inventory.Inventory
import taboolib.module.ui.InventoryViewProxy

internal fun Player.topInventory(): Inventory = InventoryViewProxy.getTopInventory(openInventory)
