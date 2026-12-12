package github.rugeovo.intermenu.command

import taboolib.common.platform.ProxyCommandSender
import taboolib.common.platform.command.subCommand

internal const val OPEN_PERMISSION = "intermenu.open"
internal const val OPEN_USAGE = "/im open <menu> [player] [with <key> <value>]..."

/** TabooLib 6.5 把末尾动态节点之后的参数合并进该节点，所有分支均经过命令树权限检查。 */
internal fun openCommand(
    menuIds: () -> List<String>,
    playerNames: () -> List<String>,
    open: (ProxyCommandSender, String, OpenArguments) -> Unit
) = subCommand {
    dynamic("menu") {
        suggestion<ProxyCommandSender> { _, _ -> menuIds() }
        execute<ProxyCommandSender> { sender, context, _ ->
            open(sender, context["menu"], OpenArguments(null, emptyMap()))
        }
        dynamic("arguments", optional = true) {
            suggestionUncheck<ProxyCommandSender> { _, _ -> playerNames() + "with" }
            execute<ProxyCommandSender> { sender, context, tail ->
                val args = OpenArguments.parse(tail)
                if (args == null) sender.sendMessage(OPEN_USAGE) else open(sender, context["menu"], args)
            }
        }
    }
}
