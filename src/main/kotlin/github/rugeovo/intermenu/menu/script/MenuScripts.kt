package github.rugeovo.intermenu.menu.script

import github.rugeovo.intermenu.javascript.CloseEventJS
import github.rugeovo.intermenu.javascript.ConfigurationJS
import github.rugeovo.intermenu.menu.ChestMenu
import github.rugeovo.intermenu.menu.placeholder.PlaceholderContext
import org.bukkit.event.inventory.InventoryClickEvent
import org.bukkit.event.inventory.InventoryCloseEvent
import taboolib.common.platform.function.adaptCommandSender
import taboolib.common.platform.function.warning
import taboolib.module.kether.KetherShell
import taboolib.module.kether.ScriptOptions
import taboolib.module.kether.ScriptContext
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.CompletableFuture

internal class MenuScripts(private val session: ChestMenu) {
    private val contexts = ConcurrentHashMap.newKeySet<ScriptContext>()

    fun cancel(except: ScriptContext? = null) {
        for (context in contexts.toList()) {
            if (context === except || !contexts.remove(context)) continue
            try {
                context.terminate()
            } catch (error: Exception) {
                report("cancel", error)
            }
        }
    }

    fun owns(context: ScriptContext) = context in contexts

    val configuration = ConfigurationJS(session.menu.config)

    fun <T> scoped(icon: Char?, block: () -> T): T {
        val tokens = if (icon == null) emptyMap() else mapOf("icon" to icon.toString())
        return PlaceholderContext.with(tokens, session.menu.config, session.player, session, block)
    }

    fun evaluate(
        source: String,
        variables: Map<String, Any?> = emptyMap()
    ): CompletableFuture<Any?> {
        var running: ScriptContext? = null
        val options = ScriptOptions(
            namespace = listOf("intermenu"),
            sender = adaptCommandSender(session.player),
            context = {
                running = this
                contexts.add(this)
                set("__chestMenu__", session)
                session.jsHelper()?.let { set("menu", it) }
                set("config", configuration)
                session.inventory?.let { set("inventory", it) }
                variables.forEach { (key, value) -> set(key, value) }
            }
        )
        return try {
            KetherShell.eval(source, options).whenComplete { _, _ -> running?.let(contexts::remove) }
        } catch (error: Exception) {
            running?.let(contexts::remove)
            throw error
        }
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
            scoped(icon) { evaluate(PlaceholderContext.script(source), variables) }
        } catch (error: Exception) {
            CompletableFuture<Any?>().apply { completeExceptionally(error) }
        }
        return result.whenComplete { _, error ->
            if (error != null && event != "open" && event != "post_open" && !isScriptCancellation(error)) {
                report(event, error)
            }
        }
    }

    fun report(event: String, error: Throwable) {
        val cause = error.cause ?: error
        warning("InterMenu [${session.menu.menuId}/$event] ${session.player.name}: $cause")
    }
}
