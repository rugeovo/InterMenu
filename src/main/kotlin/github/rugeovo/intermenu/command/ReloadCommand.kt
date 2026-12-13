package github.rugeovo.intermenu.command

import github.rugeovo.intermenu.config.FileWatcher
import github.rugeovo.intermenu.config.Lang
import org.bukkit.command.CommandSender
import taboolib.common.platform.command.subCommand
import taboolib.common.platform.function.adaptCommandSender

internal fun reloadCommand() = subCommand {
    execute<CommandSender> { sender, _, _ ->
        val result = FileWatcher.reload()
        taboolib.common.platform.function.info("reload actor=${sender.name} menus=${result.menus} errors=${result.failures}")
        val message = if (result.failures == 0) "plugin.reload_success" else "plugin.reload_partial"
        Lang.send(message, adaptCommandSender(sender), "count" to result.menus, "errors" to result.failures)
    }
}
