package github.rugeovo.intermenu.kether

import github.rugeovo.intermenu.menu.ChestMenu
import taboolib.module.kether.*
import java.util.concurrent.CompletableFuture

/**
 * menu-get <key>
 *
 * 读取菜单实例变量的值，可直接用于条件判断或 tell 输出。
 *
 * 使用示例：
 * ```yaml
 * actions:
 *   left: |-
 *     tell menu-get score
 *     if menu-get isWin == true then [ tell "恭喜中奖！" ]
 * ```
 */
class ActionMenuGet(private val key: String) : ScriptAction<Any?>() {

    override fun run(frame: ScriptFrame): CompletableFuture<Any?> {
        val chestMenu = frame.deepVars()["__chestMenu__"] as? ChestMenu
            ?: return CompletableFuture.completedFuture(null)
        return CompletableFuture.completedFuture(chestMenu.vars[key])
    }

    companion object {
        @KetherParser(["menu-get"])
        fun parser() = scriptParser {
            ActionMenuGet(it.nextToken())
        }
    }
}
