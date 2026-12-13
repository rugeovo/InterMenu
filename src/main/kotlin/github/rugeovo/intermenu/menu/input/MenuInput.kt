package github.rugeovo.intermenu.menu.input

import github.rugeovo.intermenu.menu.ChestMenu
import github.rugeovo.intermenu.menu.session.WindowTransitions
import github.rugeovo.intermenu.platform.onServerThread
import taboolib.module.kether.ScriptContext
import java.util.concurrent.CompletableFuture

/** 只有请求铁砧输入的那条脚本可跨越窗口关闭继续执行。 */
internal class MenuInput(private val session: ChestMenu) {
    var continuation: ScriptContext? = null
        private set
    val switching get() = continuation != null

    fun request(name: String, initial: String, caller: ScriptContext): CompletableFuture<Unit> {
        val result = CompletableFuture<Unit>()
        onServerThread {
            WindowTransitions.dispatch {
                if (!session.handle.isActive || switching || !session.scripts.owns(caller)) {
                    result.cancel(false)
                    return@dispatch
                }
                continuation = caller
                try {
                    requestAnvilInput(session.player, initial).whenComplete { text, error ->
                        if (error != null || !session.player.isOnline) result.cancel(false)
                        else {
                            if (text != null) session.setVariable(name, text)
                            result.complete(Unit)
                        }
                    }
                } catch (error: Exception) {
                    result.completeExceptionally(error)
                } finally {
                    continuation = null
                }
            }
        }.whenComplete { _, error -> if (error != null) result.completeExceptionally(error) }
        return result
    }
}
