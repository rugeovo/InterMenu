package github.rugeovo.intermenu.command

import github.rugeovo.intermenu.menu.MenuConfig
import org.bukkit.Bukkit
import org.bukkit.command.CommandSender
import org.bukkit.entity.Player
import taboolib.common.platform.command.player
import taboolib.common.platform.command.subCommand
import taboolib.platform.util.giveItem

internal fun itemCommand() = subCommand {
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
