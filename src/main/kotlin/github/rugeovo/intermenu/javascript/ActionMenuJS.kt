package github.rugeovo.intermenu.javascript

import github.rugeovo.intermenu.config.function.FunctionWatcher
import github.rugeovo.intermenu.menu.ChestMenu
import github.rugeovo.intermenu.menu.CustomMenuHolder
import org.bukkit.Bukkit
import org.bukkit.entity.Player
import taboolib.module.kether.*
import java.util.concurrent.CompletableFuture

/**
 * Kether 动作：menu-js <javascript code>
 *
 * 在 JavaScript 中自动注入菜单相关变量：
 * - player: 当前玩家
 * - menu: 菜单配置对象（Menu）
 * - inventory: 菜单的 Inventory 对象
 * - chestMenu: ChestMenu 对象
 * - utils: 全局函数命名空间（来自 functions/ 目录）
 *
 * 使用示例：
 * ```yaml
 * actions:
 *   left: |
 *     menu-js """
 *       utils.test(1)
 *       utils.test2(player, 2)
 *     """
 * ```
 */
class ActionMenuJS(val code: String) : ScriptAction<Any>() {

    override fun run(frame: ScriptFrame): CompletableFuture<Any> {
        val future = CompletableFuture<Any>()

        try {
            val player = frame.script().sender?.castSafely<Player>()
            if (player == null) {
                future.complete(null)
                return future
            }

            val engine = FunctionWatcher.getEngine()

            // 注入 Kether 上下文变量（含 __chestMenu__、clickEvent 等）
            frame.deepVars().forEach { (k, v) -> engine.put(k, v) }
            engine.put("player", player)

            // 从上下文或玩家当前菜单解析 chestMenu、menu、config、inventory
            val chestMenuFromContext = frame.deepVars()["__chestMenu__"] as? ChestMenu
            if (chestMenuFromContext != null) {
                engine.put("inventory", chestMenuFromContext.inventory)
                engine.put("menu", chestMenuFromContext.jsHelper())
                engine.put("config", ConfigurationJS(chestMenuFromContext.menu.config))
            } else {
                val inventory = player.openInventory.topInventory
                val holder = inventory.holder
                if (holder is CustomMenuHolder) {
                    engine.put("inventory", holder.chestMenu.inventory)
                    engine.put("menu", JSHelper(holder.menu, holder.chestMenu))
                    engine.put("config", ConfigurationJS(holder.chestMenu.menu.config))
                } else {
                    engine.put("inventory", null)
                }
            }

            val result = FunctionWatcher.getOrCompile(code).eval()
            future.complete(result)

        } catch (e: Throwable) {
            github.rugeovo.intermenu.config.Lang.send(
                "error.javascript_execution",
                taboolib.common.platform.function.console()
            )
            e.printStackTrace()
            future.completeExceptionally(e)
        }

        return future
    }

    companion object {

        @KetherParser(["menu-js", "menujs"])
        fun parser() = scriptParser {
            val code = it.nextToken().trimIndent()
            ActionMenuJS(code)
        }
    }
}
