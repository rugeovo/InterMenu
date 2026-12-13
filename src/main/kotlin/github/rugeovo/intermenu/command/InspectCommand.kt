package github.rugeovo.intermenu.command

import github.rugeovo.intermenu.config.Lang
import github.rugeovo.intermenu.config.MenuValidation
import github.rugeovo.intermenu.menu.CustomMenuHolder
import github.rugeovo.intermenu.menu.MenuConfig
import github.rugeovo.intermenu.menu.session.MenuTimings
import github.rugeovo.intermenu.platform.topInventory
import org.bukkit.Bukkit
import org.bukkit.command.CommandSender
import taboolib.common.platform.command.subCommand
import taboolib.common.platform.function.adaptCommandSender
import taboolib.common.platform.function.info

internal fun validateCommand() = subCommand {
    fun validate(sender: CommandSender, id: String?) {
        val result = MenuValidation.check(id)
        Lang.send("command.validation", adaptCommandSender(sender), "count" to result.count, "errors" to result.errors.size)
        result.errors.forEach { sender.sendMessage(it) }
        info("validate actor=${sender.name} files=${result.count} errors=${result.errors.size}")
    }
    execute<CommandSender> { sender, _, _ -> validate(sender, null) }
    dynamic("menu", optional = true) {
        suggestionUncheck<CommandSender> { _, _ -> MenuConfig.menuConfig.keys.toList() }
        execute<CommandSender> { sender, _, id -> validate(sender, id) }
    }
}

internal fun infoCommand() = subCommand {
    execute<CommandSender> { sender, _, _ ->
        val active = Bukkit.getOnlinePlayers().count { it.topInventory().holder is CustomMenuHolder }
        Lang.send("command.info", adaptCommandSender(sender), "count" to MenuConfig.menuConfig.size, "active" to active)
        MenuTimings.summary().forEach(sender::sendMessage)
    }
}

internal fun listCommand() = subCommand {
    execute<CommandSender> { sender, _, _ ->
        sender.sendMessage(MenuConfig.menuConfig.keys.sorted().joinToString(", ").ifEmpty { "—" })
    }
}
