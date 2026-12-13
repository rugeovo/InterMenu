package github.rugeovo.intermenu.command

import github.rugeovo.intermenu.config.Lang
import github.rugeovo.intermenu.menu.ChestMenu
import github.rugeovo.intermenu.menu.MenuConfig
import org.bukkit.Bukkit
import org.bukkit.entity.Player
import taboolib.common.platform.ProxyCommandSender
import taboolib.common.platform.command.subCommand

internal const val OPEN_PERMISSION = "intermenu.open"
internal const val OTHERS_PERMISSION = "intermenu.open.others"
internal const val ARGUMENTS_PERMISSION = "intermenu.open.arguments"
internal const val OPEN_USAGE = "/im open <menu> [player] [with <key> <value>]..."

internal fun openCommand() = openCommand(
    menuIds = { MenuConfig.menuConfig.keys.toList() },
    playerNames = { Bukkit.getOnlinePlayers().map { it.name } },
    denied = { sender, node -> Lang.send("command.denied", sender, "node" to node) }
) { sender, menuId, args ->
    val target = if (args.target == null) sender.origin as? Player else Bukkit.getPlayerExact(args.target)
    if (target == null) {
        sender.sendMessage(OPEN_USAGE)
        return@openCommand
    }
    val menu = MenuConfig[menuId] ?: return@openCommand
    if (args.target != null || args.variables.isNotEmpty()) {
        taboolib.common.platform.function.info("open actor=${sender.name} player=${target.name} menu=$menuId args=${args.variables.size}")
    }
    ChestMenu(target, menu).openChestMenu(args.variables)
}

/** TabooLib 6.5 把末尾动态节点之后的参数合并进该节点，所有分支均经过命令树权限检查。 */
internal fun openCommand(
    menuIds: () -> List<String>,
    playerNames: () -> List<String>,
    denied: (ProxyCommandSender, String) -> Unit = { sender, node -> sender.sendMessage("Missing permission: $node") },
    open: (ProxyCommandSender, String, OpenArguments) -> Unit
) = subCommand {
    dynamic("menu") {
        suggestion<ProxyCommandSender> { _, _ -> menuIds() }
        execute<ProxyCommandSender> { sender, context, _ ->
            open(sender, context["menu"], OpenArguments(null, emptyMap()))
        }
        dynamic("arguments", optional = true) {
            suggestionUncheck<ProxyCommandSender> { sender, _ ->
                buildList {
                    if (sender.hasPermission(OTHERS_PERMISSION)) addAll(playerNames())
                    if (sender.hasPermission(ARGUMENTS_PERMISSION)) add("with")
                }
            }
            execute<ProxyCommandSender> { sender, context, tail ->
                val args = OpenArguments.parse(tail)
                when {
                    args == null -> sender.sendMessage(OPEN_USAGE)
                    args.target != null && !args.target.equals(sender.name, true) &&
                        !sender.hasPermission(OTHERS_PERMISSION) -> denied(sender, OTHERS_PERMISSION)
                    args.variables.isNotEmpty() && !sender.hasPermission(ARGUMENTS_PERMISSION) ->
                        denied(sender, ARGUMENTS_PERMISSION)
                    else -> open(sender, context["menu"], args)
                }
            }
        }
    }
}
