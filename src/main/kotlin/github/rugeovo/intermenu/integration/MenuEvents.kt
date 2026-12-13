package github.rugeovo.intermenu.integration

import github.rugeovo.intermenu.api.event.MenuClickEvent
import github.rugeovo.intermenu.api.event.MenuCloseEvent
import github.rugeovo.intermenu.api.event.MenuOpenEvent
import github.rugeovo.intermenu.api.event.MenuPreOpenEvent
import github.rugeovo.intermenu.api.event.MenusReloadedEvent
import github.rugeovo.intermenu.menu.ChestMenu
import github.rugeovo.intermenu.menu.data.Menu
import org.bukkit.Bukkit
import org.bukkit.event.inventory.InventoryClickEvent

/** 只在有订阅者时复制变量和计算差异。 */
internal object MenuEvents {
    fun allowOpen(session: ChestMenu): Boolean {
        if (MenuPreOpenEvent.getHandlerList().registeredListeners.isEmpty()) return true
        val event = MenuPreOpenEvent(session.player, session.menu.menuId, session.vars)
        Bukkit.getPluginManager().callEvent(event)
        return !event.isCancelled
    }

    fun opened(session: ChestMenu) {
        if (MenuOpenEvent.getHandlerList().registeredListeners.isEmpty()) return
        Bukkit.getPluginManager().callEvent(MenuOpenEvent(session.player, session.handle))
    }

    fun allowClick(session: ChestMenu, click: InventoryClickEvent, icon: Char?): Boolean {
        if (MenuClickEvent.getHandlerList().registeredListeners.isEmpty()) return true
        val event = MenuClickEvent(session.player, session.handle, click.rawSlot, icon, click.click, click.action)
        Bukkit.getPluginManager().callEvent(event)
        return !event.isCancelled && session.handle.isActive
    }

    fun captureClose(session: ChestMenu, input: Boolean): MenuCloseEvent? {
        if (MenuCloseEvent.getHandlerList().registeredListeners.isEmpty()) return null
        return MenuCloseEvent(session.player, session.menu.menuId, session.vars, input)
    }

    fun closed(event: MenuCloseEvent?) {
        if (event != null) Bukkit.getPluginManager().callEvent(event)
    }

    fun reloaded(previous: Map<String, Menu>, next: Map<String, Menu>) {
        if (MenusReloadedEvent.getHandlerList().registeredListeners.isEmpty()) return
        val updated = next.keys.filterTo(linkedSetOf()) { it in previous && next[it] !== previous[it] }
        Bukkit.getPluginManager().callEvent(MenusReloadedEvent(next.keys - previous.keys, updated, previous.keys - next.keys))
    }
}
