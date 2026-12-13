package github.rugeovo.intermenu.javascript

import github.rugeovo.intermenu.menu.session.MenuTimings
import github.rugeovo.intermenu.menu.ChestMenu
import github.rugeovo.intermenu.menu.CustomMenuHolder
import github.rugeovo.intermenu.platform.onServerThread
import github.rugeovo.intermenu.platform.topInventory
import org.bukkit.entity.Player
import taboolib.module.kether.*
import java.util.concurrent.CompletableFuture

/** menu-js / menujs 共享 Kether 当前帧和本次菜单会话。 */
class ActionMenuJS(private val code: String) : ScriptAction<Any?>() {
    override fun run(frame: ScriptFrame): CompletableFuture<Any?> = onServerThread {
        val player = frame.script().sender?.origin as? Player ?: return@onServerThread null
        val variables = frame.deepVars().toMutableMap<String, Any?>()
        val session = variables["__chestMenu__"] as? ChestMenu
            ?: (player.topInventory().holder as? CustomMenuHolder)?.chestMenu
        if (variables["__chestMenu__"] != null && session?.scripts?.owns(frame.script()) != true) return@onServerThread null
        variables["player"] = player
        variables["chestMenu"] = session
        variables["inventory"] = session?.inventory
        variables["menu"] = session?.jsHelper()
        variables["config"] = session?.scripts?.configuration
        val start = System.nanoTime()
        try {
            JavaScriptService.engine().evaluate(code, variables)
        } finally {
            MenuTimings.record(MenuTimings.Operation.JAVASCRIPT, start)
        }
    }

    companion object {
        @KetherParser(["menu-js", "menujs"])
        fun parser() = scriptParser { ActionMenuJS(it.nextToken().trimIndent()) }
    }
}
