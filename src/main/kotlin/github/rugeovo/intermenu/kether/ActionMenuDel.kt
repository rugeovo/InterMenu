package github.rugeovo.intermenu.kether

import github.rugeovo.intermenu.menu.ChestMenu
import taboolib.module.kether.*
import java.util.concurrent.CompletableFuture

/**
 * menu-del <key>
 *
 * 删除指定的菜单实例变量。
 *
 * 使用示例：
 * ```yaml
 * actions:
 *   left: |-
 *     menu-del score
 * ```
 */
class ActionMenuDel(private val key: String) : ScriptAction<Any?>() {

    override fun run(frame: ScriptFrame): CompletableFuture<Any?> {
        val chestMenu = frame.deepVars()["__chestMenu__"] as? ChestMenu
            ?: return CompletableFuture.completedFuture(null)
        chestMenu.vars.remove(key)
        return CompletableFuture.completedFuture(null)
    }

    companion object {
        @KetherParser(["menu-del"])
        fun parser() = scriptParser {
            ActionMenuDel(it.nextToken())
        }
    }
}
