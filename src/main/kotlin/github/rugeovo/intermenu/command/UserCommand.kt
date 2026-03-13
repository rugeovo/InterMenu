package github.rugeovo.intermenu.command

import github.rugeovo.intermenu.config.FileWatcher
import github.rugeovo.intermenu.config.function.FunctionWatcher
import github.rugeovo.intermenu.config.Lang.send
import github.rugeovo.intermenu.menu.ChestMenu
import github.rugeovo.intermenu.menu.MenuConfig.menuConfig
import org.bukkit.Bukkit
import org.bukkit.command.CommandSender
import org.bukkit.entity.Player
import taboolib.common.platform.command.CommandBody
import taboolib.common.platform.command.CommandHeader
import taboolib.common.platform.command.player
import taboolib.common.platform.command.subCommand
import taboolib.common.platform.function.adaptCommandSender

@CommandHeader(name = "intermenu", aliases = ["im"], permission = "intermenu.user")
object UserCommand {

    @CommandBody(permission = "intermenu.open")
    val open = subCommand {
        dynamic(optional = true, comment = "menu") {
            suggestion<CommandSender> { _, _ ->
                menuConfig.keys.toList()
            }
            player("player") {
                execute<CommandSender> { _, context, _ ->
                    val menu = menuConfig[context["menu"]] ?: return@execute
                    val play = Bukkit.getPlayer(context["player"])
                    play?.let {
                        ChestMenu(it, menu).openChestMenu()
                    }
                }
            }
            execute<Player> { sender, context, _ ->
                val menu = menuConfig[context["menu"]] ?: return@execute
                ChestMenu(sender, menu).openChestMenu()
            }
        }
    }

    @CommandBody(permission = "intermenu.item")
    val item = subCommand {
        dynamic(optional = true, comment = "menu") {
            suggestion<CommandSender> { _, _ ->
                menuConfig.keys.toList()
            }
            dynamic(optional = true, comment = "id") {
                suggestion<CommandSender> { _, context ->
                    val menu = menuConfig[context["menu"]]
                    menu?.bindings?.items?.indices?.map { it.toString() } ?: emptyList()
                }

                // 给指定玩家物品
                player("player") {
                    execute<CommandSender> { _, context, _ ->
                        giveMenuItem(context["menu"], context["id"], context["player"])
                    }
                }

                // 给命令执行者物品（必须是玩家）
                execute<Player> { sender, context, _ ->
                    giveMenuItem(context["menu"], context["id"], sender.name)
                }
            }
        }
    }

    /**
     * 给玩家菜单绑定的物品
     */
    private fun giveMenuItem(menuId: Any?, itemId: Any?, playerName: Any?) {
        val menu = menuConfig[menuId as? String ?: return] ?: return
        val item = menu.bindings.items.getOrNull((itemId as? String)?.toIntOrNull() ?: return) ?: return
        val player = Bukkit.getPlayer(playerName as? String ?: return) ?: return
        player.inventory.addItem(item)
    }

    @CommandBody(permission = "intermenu.reload")
    val reload = subCommand {
        execute<CommandSender>{ sender, _, _ ->
            FunctionWatcher.reload()
            val count = FileWatcher.reload()
            send("plugin.reload_success", adaptCommandSender(sender), "count" to count)
        }
    }
}