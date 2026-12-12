package github.rugeovo.intermenu.javascript

import github.rugeovo.intermenu.config.function.FunctionWatcher
import github.rugeovo.intermenu.menu.ChestMenu
import github.rugeovo.intermenu.menu.CustomMenuHolder
import github.rugeovo.intermenu.menu.onServerThread
import github.rugeovo.intermenu.menu.topInventory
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
        variables["player"] = player
        variables["chestMenu"] = session
        variables["inventory"] = session?.inventory
        variables["menu"] = session?.jsHelper()
        variables["config"] = session?.scripts?.configuration
        FunctionWatcher.evaluate(code, variables)
    }

    companion object {
        @KetherParser(["menu-js", "menujs"])
        fun parser() = scriptParser { ActionMenuJS(it.nextToken().trimIndent()) }
    }
}
