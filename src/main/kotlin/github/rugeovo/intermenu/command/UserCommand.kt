package github.rugeovo.intermenu.command

import github.rugeovo.intermenu.config.FileWatcher
import github.rugeovo.intermenu.config.Lang
import github.rugeovo.intermenu.menu.ChestMenu
import github.rugeovo.intermenu.menu.MenuConfig
import org.bukkit.Bukkit
import org.bukkit.command.CommandSender
import org.bukkit.entity.Player
import taboolib.common.platform.command.CommandBody
import taboolib.common.platform.command.CommandHeader
import taboolib.common.platform.command.SimpleCommandBody
import taboolib.common.platform.command.player
import taboolib.common.platform.command.subCommand
import taboolib.common.platform.function.adaptCommandSender
import taboolib.platform.util.giveItem

@CommandHeader(name = "intermenu", aliases = ["im"], permission = "intermenu.user")
object UserCommand {
    @CommandBody(permission = OPEN_PERMISSION)
    val open: SimpleCommandBody = openCommand(
        menuIds = { MenuConfig.menuConfig.keys.toList() },
        playerNames = { Bukkit.getOnlinePlayers().map { it.name } }
    ) { sender, menuId, args ->
        val target = if (args.target == null) sender.origin as? Player else Bukkit.getPlayerExact(args.target)
        if (target == null) {
            sender.sendMessage(OPEN_USAGE)
            return@openCommand
        }
        ChestMenu(target, MenuConfig[menuId] ?: return@openCommand).openChestMenu(args.variables)
    }

    @CommandBody(permission = "intermenu.item")
    val item: SimpleCommandBody = subCommand {
        dynamic("menu") {
            suggestion<CommandSender> { _, _ -> MenuConfig.menuConfig.keys.toList() }
            dynamic("id") {
                suggestion<CommandSender> { _, context ->
                    MenuConfig[context["menu"]]?.bindings?.items?.indices?.map(Int::toString).orEmpty()
                }
                player("player") {
                    execute<CommandSender> { _, context, _ ->
                        val target = Bukkit.getPlayerExact(context["player"]) ?: return@execute
                        giveMenuItem(context["menu"], context["id"], target)
                    }
                }
                execute<Player> { sender, context, _ -> giveMenuItem(context["menu"], context["id"], sender) }
            }
        }
    }

    private fun giveMenuItem(menuId: String, itemId: String, player: Player) {
        val item = MenuConfig[menuId]?.bindings?.items?.getOrNull(itemId.toIntOrNull() ?: return) ?: return
        player.giveItem(item.clone())
    }

    @CommandBody(permission = "intermenu.reload")
    val reload: SimpleCommandBody = subCommand {
        execute<CommandSender> { sender, _, _ ->
            val result = FileWatcher.reload()
            val message = if (result.failures == 0) "plugin.reload_success" else "plugin.reload_partial"
            Lang.send(message, adaptCommandSender(sender), "count" to result.menus, "errors" to result.failures)
        }
    }
}
