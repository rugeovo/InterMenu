package github.rugeovo.intermenu.kether

import github.rugeovo.intermenu.menu.ChestMenu
import taboolib.library.kether.ParsedAction
import taboolib.module.kether.*
import java.util.concurrent.CompletableFuture

/**
 * menu-input <varName> [default <expr>]
 *
 * 关闭当前菜单，打开铁砧界面让玩家输入文字，
 * 输入结果存入菜单变量后自动重新打开菜单。
 *
 * 使用示例：
 * ```yaml
 * actions:
 *   all: |-
 *     menu-input itemName
 *     menu-input itemName default "默认名称"
 *     menu-input itemName default (menu-get currentName)
 * ```
 */
class ActionMenuInput(
    private val varName: String,
    private val defaultAction: ParsedAction<*>? = null
) : ScriptAction<Any?>() {

    override fun run(frame: ScriptFrame): CompletableFuture<Any?> {
        val chestMenu = frame.deepVars()["__chestMenu__"] as? ChestMenu
            ?: return CompletableFuture.completedFuture(null)

        if (defaultAction == null) {
            return chestMenu.openAnvilInput(varName, "").thenApply { null }
        }

        return frame.run(defaultAction).thenCompose { defaultText ->
            chestMenu.openAnvilInput(varName, defaultText?.toString() ?: "").thenApply { null }
        }
    }

    companion object {
        @KetherParser(["menu-input"])
        fun parser() = scriptParser {
            val varName = it.nextToken()
            val defaultAction = try {
                it.mark()
                if (it.nextToken() == "default") {
                    it.nextParsedAction()
                } else {
                    it.reset()
                    null
                }
            } catch (e: Exception) {
                null
            }
            ActionMenuInput(varName, defaultAction)
        }
    }
}
