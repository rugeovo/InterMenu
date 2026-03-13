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
