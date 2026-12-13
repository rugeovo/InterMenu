package github.rugeovo.intermenu.menu.placeholder

import org.bukkit.entity.Player
import taboolib.module.configuration.Configuration

/** 每次脚本执行独占当前线程的上下文。嵌套执行结束时恢复外层状态。 */
object PlaceholderContext {
    private val context = ThreadLocal<Context>()

    data class Context(
        val placeholders: Map<String, String>,
        val config: Configuration?,
        val player: Player? = null,
        val menuInstance: Any? = null
    )

    fun set(
        placeholders: Map<String, String>,
        config: Configuration? = null,
        player: Player? = null,
        menuInstance: Any? = null
    ) {
        context.set(Context(placeholders, config, player, menuInstance))
    }

    fun getPlaceholders(): Map<String, String> = context.get()?.placeholders.orEmpty()
    fun getConfig(): Configuration? = context.get()?.config
    fun getPlayer(): Player? = context.get()?.player
    fun getMenuInstance(): Any? = context.get()?.menuInstance

    fun clear() = context.remove()

    fun <T> with(
        placeholders: Map<String, String>,
        config: Configuration? = null,
        player: Player? = null,
        menuInstance: Any? = null,
        block: () -> T
    ): T {
        val previous = context.get()
        set(placeholders, config, player, menuInstance)
        return try {
            block()
        } finally {
            if (previous == null) clear() else context.set(previous)
        }
    }

    /** PAPI 仅替换模板中的文字段，返回值不会再交给任何表达式解析器。 */
    internal fun display(text: String, literal: (String) -> String): String =
        PlaceholderRenderer.replace(text, getPlaceholders(), literal = literal)

    internal fun script(text: String): String =
        PlaceholderRenderer.replace(text, getPlaceholders(), script = true)

    fun replace(text: String): String = PlaceholderRenderer.replace(text, getPlaceholders())
}
