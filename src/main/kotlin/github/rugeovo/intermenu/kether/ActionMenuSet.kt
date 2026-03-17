package github.rugeovo.intermenu.kether

import github.rugeovo.intermenu.menu.ChestMenu
import taboolib.library.kether.ParsedAction
import taboolib.module.kether.*
import java.util.concurrent.CompletableFuture

/**
 * menu-set <key> to <value>
 *
 * 将 Kether 表达式的结果存入菜单实例变量，跨事件持久有效。
 *
 * 使用示例：
 * ```yaml
 * events:
 *   open: |-
 *     menu-set score to 0
 *     menu-set luckyNum to random2 1 to 10
 * ```
 */
class ActionMenuSet(
    private val key: String,
    private val valueAction: ParsedAction<*>
) : ScriptAction<Any>() {

    @Suppress("UNCHECKED_CAST")
    override fun run(frame: ScriptFrame): CompletableFuture<Any> {
        val chestMenu = frame.deepVars()["__chestMenu__"] as? ChestMenu
            ?: return CompletableFuture.completedFuture(Unit)
        val future = CompletableFuture<Any>()
        frame.run(valueAction).whenComplete { value, error ->
            if (error != null) future.completeExceptionally(error)
            else {
                chestMenu.vars[key] = value
                future.complete(value ?: Unit)
            }
        }
        return future
    }

    companion object {
        @KetherParser(["menu-set"])
        fun parser() = scriptParser {
            val key = it.nextToken()
            it.expect("to")
            ActionMenuSet(key, it.nextParsedAction())
        }
    }
}
