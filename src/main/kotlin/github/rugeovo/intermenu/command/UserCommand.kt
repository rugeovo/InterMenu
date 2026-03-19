package github.rugeovo.intermenu.command

import github.rugeovo.intermenu.config.Config
import github.rugeovo.intermenu.config.FileWatcher
import github.rugeovo.intermenu.config.function.FunctionWatcher
import github.rugeovo.intermenu.config.Lang
import github.rugeovo.intermenu.config.Lang.send
import github.rugeovo.intermenu.menu.ChestMenu
import github.rugeovo.intermenu.menu.MenuConfig.menuConfig
import org.bukkit.Bukkit
import org.bukkit.command.CommandSender
import org.bukkit.entity.Player
import org.bukkit.event.player.PlayerCommandPreprocessEvent
import org.bukkit.event.server.ServerCommandEvent
import taboolib.common.platform.command.CommandBody
import taboolib.common.platform.command.CommandHeader
import taboolib.common.platform.command.player
import taboolib.common.platform.command.subCommand
import taboolib.common.platform.event.SubscribeEvent
import taboolib.common.platform.function.adaptCommandSender

@CommandHeader(name = "intermenu", aliases = ["im"], permission = "intermenu.user")
object UserCommand {

    /**
     * 打开菜单（无 with 参数的精确情况）
     *
     * 用法:
     *   /im open <menu>
     *   /im open <menu> <player>
     *
     * 含 with 参数的情况由 onPlayerCommand / onServerCommand 事件拦截处理，
     * 因为 TabooLib 严格路由在有额外未消费 arg 时不会执行 execute 块。
     */
    @CommandBody(permission = "intermenu.open")
    val open = subCommand {
        dynamic(optional = true, comment = "menu") {
            suggestion<CommandSender> { _, _ ->
                menuConfig.keys.toList()
            }
            player("player") {
                execute<CommandSender> { sender, context, _ ->
                    val menu = menuConfig[context["menu"]] ?: return@execute
                    val play = Bukkit.getPlayer(context["player"]) ?: return@execute
                    ChestMenu(play, menu).openChestMenu()
                }
            }
            execute<Player> { sender, context, _ ->
                val menu = menuConfig[context["menu"]] ?: return@execute
                ChestMenu(sender, menu).openChestMenu()
            }
        }
    }

    /**
     * 拦截玩家输入的含 with 参数的 open 命令
     * 在 TabooLib 命令树处理之前执行，避免严格路由对额外 arg 的拦截
     */
    @SubscribeEvent
    fun onPlayerCommand(event: PlayerCommandPreprocessEvent) {
        val parts = event.message.removePrefix("/").trim().split("\\s+".toRegex())
        if (!isOpenWithCommand(parts)) return
        if (!event.player.hasPermission("intermenu.open")) return
        val openArgs = parts.drop(2).toTypedArray()
        val menu = menuConfig[openArgs.getOrNull(0) ?: return] ?: return
        val targetPlayer: Player = if (openArgs.size > 1 && openArgs[1] != "with") {
            Bukkit.getPlayer(openArgs[1]) ?: return
        } else {
            event.player
        }
        event.isCancelled = true
        ChestMenu(targetPlayer, menu).openChestMenu(parseWithArgs(openArgs))
    }

    /**
     * 拦截控制台输入的含 with 参数的 open 命令
     */
    @SubscribeEvent
    fun onServerCommand(event: ServerCommandEvent) {
        val parts = event.command.trim().split("\\s+".toRegex())
        if (!isOpenWithCommand(parts)) return
        val openArgs = parts.drop(2).toTypedArray()
        val menu = menuConfig[openArgs.getOrNull(0) ?: return] ?: return
        // 控制台必须指定目标玩家（第二个 arg 不为 "with"）
        if (openArgs.size <= 1 || openArgs[1] == "with") return
        val targetPlayer = Bukkit.getPlayer(openArgs[1]) ?: return
        event.isCancelled = true
        ChestMenu(targetPlayer, menu).openChestMenu(parseWithArgs(openArgs))
    }

    /** 判断命令是否为需要拦截的 im/intermenu open ... with ... */
    private fun isOpenWithCommand(parts: List<String>): Boolean {
        if (parts.size < 4) return false
        val cmd = parts[0].lowercase()
        if (cmd != "im" && cmd != "intermenu") return false
        if (parts[1].lowercase() != "open") return false
        return parts.contains("with")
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
     * 解析命令中的 with 参数对，直接将字符串值存入 map
     * 语法: with <key> <value> [with <key> <value> ...]
     */
    private fun parseWithArgs(args: Array<String>): Map<String, Any?> {
        if (args.isEmpty()) return emptyMap()
        val result = mutableMapOf<String, Any?>()
        var i = 0
        while (i + 2 < args.size) {
            if (args[i] == "with") {
                result[args[i + 1]] = args[i + 2]
                i += 3
            } else {
                i++
            }
        }
        return result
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
            Lang.reload(Config.language)
            FunctionWatcher.reload()
            val count = FileWatcher.reload()
            send("plugin.reload_success", adaptCommandSender(sender), "count" to count)
        }
    }
}
