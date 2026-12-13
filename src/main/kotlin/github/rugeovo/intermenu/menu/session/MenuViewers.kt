package github.rugeovo.intermenu.menu.session

import github.rugeovo.intermenu.menu.ChestMenu
import github.rugeovo.intermenu.menu.CustomMenuHolder
import github.rugeovo.intermenu.menu.MenuConfig
import github.rugeovo.intermenu.menu.data.Menu
import github.rugeovo.intermenu.menu.data.MenuDefinition.Reload
import github.rugeovo.intermenu.platform.topInventory
import org.bukkit.Bukkit
import taboolib.common.platform.function.submit

internal fun refreshViewers(previous: Map<String, Menu>, next: Map<String, Menu>) {
    if (previous.isEmpty()) return
    for (player in Bukkit.getOnlinePlayers()) {
        val holder = player.topInventory().holder as? CustomMenuHolder ?: continue
        val session = holder.chestMenu
        val id = session.menu.menuId
        val replacement = next[id]
        if (previous[id] === replacement) continue
        submit(delay = 1) {
            // 等待期间玩家可能已经关闭或切换窗口，也可能又发生了一次重载。
            if (!player.isOnline || player.topInventory().holder !== holder) return@submit
            if (MenuConfig[id] !== replacement) return@submit
            when {
                replacement == null || replacement.definition.reload == Reload.CLOSE ||
                    replacement.definition.permission?.let { !player.hasPermission(it) } == true ||
                    replacement.definition.permission != session.menu.definition.permission -> player.closeInventory()
                replacement.definition.reload == Reload.REOPEN ->
                    ChestMenu(player, replacement).openChestMenu(session.vars.toMap())
            }
        }
    }
}
