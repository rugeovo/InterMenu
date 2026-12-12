package github.rugeovo.intermenu.listener

import github.rugeovo.intermenu.config.Lang
import github.rugeovo.intermenu.menu.ChestMenu
import github.rugeovo.intermenu.menu.MenuConfig
import org.bukkit.Bukkit
import org.bukkit.entity.Player
import taboolib.common.platform.command.PermissionDefault
import taboolib.common.platform.command.simpleCommand
import taboolib.common.platform.function.warning

/** 只在主线程同步命令差集。已有命令换绑时沿用注册结果，执行时查找最新菜单。 */
internal object DynamicCommandRegistry {
    private val registered = mutableSetOf<String>()
    private var routes = emptyMap<String, String>()

    fun sync() {
        val desired = linkedMapOf<String, String>()
        for ((id, menu) in MenuConfig.menuConfig) {
            for (command in menu.bindings.commands) {
                val owner = desired.putIfAbsent(command, id)
                if (owner != null) {
                    Lang.send("command.conflict", null, "command" to command, "existingMenuId" to owner, "menuId" to id)
                }
            }
        }
        routes = desired
        // TabooLib 6.5 的单条注销会对 CopyOnWriteArrayList 调用 iterator.remove()。
        // 保留命令入口到插件关闭，删除后不再路由，同名菜单恢复时复用入口。
        for (command in desired.keys - registered) {
            if (Bukkit.getPluginCommand(command) != null) {
                warning("Skipping /$command for ${desired[command]}: already registered by another plugin")
                continue
            }
            simpleCommand(command, permissionDefault = PermissionDefault.TRUE) { sender, _ ->
                val player = sender.origin as? Player ?: return@simpleCommand
                val menu = routes[command]?.let { MenuConfig[it] } ?: return@simpleCommand
                ChestMenu(player, menu).openChestMenu()
            }
            registered.add(command)
        }
    }

    fun clear() {
        // 平台在关闭 PluginContext 时注销它所拥有的命令。
        routes = emptyMap()
        registered.clear()
    }
}
