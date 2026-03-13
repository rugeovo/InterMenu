package github.rugeovo.intermenu.listener

import github.rugeovo.intermenu.menu.ChestMenu
import github.rugeovo.intermenu.menu.MenuConfig
import github.rugeovo.intermenu.menu.data.Menu
import org.bukkit.Bukkit
import taboolib.common.platform.command.PermissionDefault
import taboolib.common.platform.command.simpleCommand
import taboolib.common.platform.function.unregisterCommand
import java.util.concurrent.ConcurrentHashMap

object DynamicCommandRegistry {

    // 存储命令到菜单的映射
    private val commandToMenu = ConcurrentHashMap<String, String>()  // command -> menuId

    /**
     * 检查菜单的命令是否已注册
     */
    fun isMenuCommandsRegistered(menuId: String, menu: Menu): Boolean {
        return menu.bindings.commands.any { command ->
            commandToMenu[command] == menuId
        }
    }

    /**
     * 注册菜单的所有命令
     */
    fun registerMenuCommands(menuId: String, menu: Menu) {
        menu.bindings.commands.forEach { command ->
            registerCommand(command, menuId)
        }
    }

    /**
     * 注销菜单的所有命令
     */
    fun unregisterMenuCommands(menuId: String, menu: Menu) {
        menu.bindings.commands.forEach { command ->
            if (commandToMenu[command] == menuId) {
                unregisterCommand(command)
                commandToMenu.remove(command)
            }
        }
    }

    /**
     * 注册单个命令
     */
    private fun registerCommand(command: String, menuId: String) {
        // 检查命令是否已注册
        val existingMenuId = commandToMenu[command]

        // 如果命令已经注册给同一个菜单，只更新菜单引用，不重新注册命令
        if (existingMenuId == menuId) {
            // 命令已存在，跳过注册（避免并发修改异常）
            return
        }

        // 如果命令已被其他菜单绑定，报告冲突
        if (existingMenuId != null) {
            github.rugeovo.intermenu.config.Lang.send(
                "command.conflict",
                taboolib.common.platform.function.console(),
                "command" to command,
                "existingMenuId" to existingMenuId,
                "menuId" to menuId
            )
            return
        }

        // 注册新命令（permissionDefault = TRUE 确保普通玩家可使用）
        simpleCommand(command, permissionDefault = PermissionDefault.TRUE) { sender, _ ->
            val name = sender.name
            if (name != "CONSOLE"){
                val player = Bukkit.getPlayer(name)
                player?.let {
                    // 从 MenuConfig 获取最新的菜单数据
                    val currentMenu = MenuConfig.menuConfig[menuId]
                    if (currentMenu != null) {
                        ChestMenu(it, currentMenu).openChestMenu()
                    }
                }
            }
        }
        commandToMenu[command] = menuId
    }
}
