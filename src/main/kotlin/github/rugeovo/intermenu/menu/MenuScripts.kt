package github.rugeovo.intermenu.menu

import github.rugeovo.intermenu.javascript.CloseEventJS
import github.rugeovo.intermenu.javascript.ConfigurationJS
import github.rugeovo.intermenu.menu.placeholder.PlaceholderContext
import org.bukkit.event.inventory.InventoryClickEvent
import org.bukkit.event.inventory.InventoryCloseEvent
import taboolib.common.platform.function.adaptCommandSender
import taboolib.common.platform.function.warning
import taboolib.module.kether.KetherShell
import taboolib.module.kether.ScriptOptions
import java.util.concurrent.CompletableFuture

/** 只读表达式需要立即返回。等待下一 tick 的 Future 会在服务器主线程造成死锁。 */
internal fun CompletableFuture<Any?>.immediateValue(): Any? {
    check(isDone) { "Expected a synchronous Kether expression" }
    return getNow(null)
}

internal class MenuScripts(private val session: ChestMenu) {
    val configuration = ConfigurationJS(session.menu.config)

    fun <T> scoped(icon: Char?, block: () -> T): T {
        val tokens = if (icon == null) emptyMap() else mapOf("icon" to icon.toString())
        return PlaceholderContext.with(tokens, session.menu.config, session.player, session, block)
    }

    fun evaluate(
        source: String,
        variables: Map<String, Any?> = emptyMap()
    ): CompletableFuture<Any?> {
        val options = ScriptOptions(
            namespace = listOf("intermenu"),
            sender = adaptCommandSender(session.player),
            context = {
                set("__chestMenu__", session)
                session.jsHelper()?.let { set("menu", it) }
                set("config", configuration)
                session.inventory?.let { set("inventory", it) }
                variables.forEach { (key, value) -> set(key, value) }
            }
        )
        return KetherShell.eval(source, options)
    }

    fun run(
        event: String,
        source: String?,
        icon: Char? = null,
        click: InventoryClickEvent? = null,
        close: InventoryCloseEvent? = null,
        remaining: Double? = null
    ): CompletableFuture<Any?> {
        if (source.isNullOrBlank()) return CompletableFuture.completedFuture(null)
        val variables = buildMap {
            click?.let { put("clickEvent", it) }
            close?.let { put("closeEvent", CloseEventJS(it)) }
            remaining?.let { put("remaining", it) }
        }
        val result = try {
            scoped(icon) { evaluate(PlaceholderContext.replace(source), variables) }
        } catch (error: Exception) {
            CompletableFuture<Any?>().apply { completeExceptionally(error) }
        }
        return result.whenComplete { _, error ->
            if (error != null && event != "open" && event != "post_open") report(event, error)
        }
    }

    fun report(event: String, error: Throwable) {
        val cause = error.cause ?: error
        warning("InterMenu [${session.menu.menuId}/$event] ${session.player.name}: $cause")
    }
}
