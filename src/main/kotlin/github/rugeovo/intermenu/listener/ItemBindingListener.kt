package github.rugeovo.intermenu.listener

import github.rugeovo.intermenu.menu.ChestMenu
import github.rugeovo.intermenu.menu.MenuConfig
import org.bukkit.event.block.Action
import org.bukkit.event.player.PlayerInteractEvent
import org.bukkit.inventory.EquipmentSlot
import taboolib.common.platform.event.SubscribeEvent

object ItemBindingListener {
    @SubscribeEvent
    fun onInteract(event: PlayerInteractEvent) {
        if (event.action == Action.PHYSICAL || event.hand != EquipmentSlot.HAND) return
        val menu = MenuConfig.matchItem(event.item ?: return) ?: return
        event.isCancelled = true
        ChestMenu(event.player, menu).openChestMenu()
    }
}
