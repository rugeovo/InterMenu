package github.rugeovo.intermenu.kether

import github.rugeovo.intermenu.menu.ChestMenu
import taboolib.module.kether.*
import java.util.concurrent.CompletableFuture

/**
 * menu-has <key>
 *
 * 检查菜单实例变量是否存在，返回 Boolean。
 *
 * 使用示例：
 * ```yaml
 * actions:
 *   left: |-
 *     if menu-has score then [ tell "有score变量" ]
 * ```
 */
class ActionMenuHas(private val key: String) : ScriptAction<Boolean>() {

    override fun run(frame: ScriptFrame): CompletableFuture<Boolean> {
        val chestMenu = frame.deepVars()["__chestMenu__"] as? ChestMenu
            ?: return CompletableFuture.completedFuture(false)
        return CompletableFuture.completedFuture(chestMenu.vars.containsKey(key))
    }

    companion object {
        @KetherParser(["menu-has"])
        fun parser() = scriptParser {
            ActionMenuHas(it.nextToken())
        }
    }
}
