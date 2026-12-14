package github.rugeovo.intermenu.config

import github.rugeovo.intermenu.config.util.LanguageResources
import github.rugeovo.intermenu.config.yaml.loadYaml
import github.rugeovo.intermenu.platform.replacePlaceholder
import net.kyori.ansi.ColorLevel
import org.bukkit.command.ConsoleCommandSender
import org.bukkit.entity.Player
import taboolib.common.platform.ProxyCommandSender
import taboolib.common.platform.ProxyPlayer
import taboolib.common.platform.function.adaptPlayer
import taboolib.common.platform.function.console
import taboolib.common.platform.function.warning
import taboolib.module.chat.ComponentText
import taboolib.module.chat.Components
import taboolib.module.chat.colored
import taboolib.module.configuration.Configuration

object Lang {

    lateinit var lang: Configuration
        private set

    private lateinit var defaults: Configuration
    private lateinit var colors: Map<String, String>
    private lateinit var consoleColors: Map<String, String>
    private val basicColors = mapOf("text" to "&f", "muted" to "&7", "danger" to "&c")

    fun reload(language: String = Config.language) {
        LanguageResources.ensureLanguageFile(language)
        val file = LanguageResources.langFile(language)
        val resource = LanguageResources.langResourcePath(language)
        val bundled = requireNotNull(javaClass.classLoader.getResourceAsStream(resource)).use {
            Configuration.loadFromInputStream(it)
        }
        lang = try {
            file.loadYaml()
        } catch (error: Exception) {
            if (::lang.isInitialized) throw error
            warning("Cannot load $file, using bundled messages: ${error.message}")
            bundled
        }
        defaults = bundled
        colors = listOf("accent", "text", "muted", "warning", "danger").associateWith { name ->
            entry("colors.$name")
        }
        // Paper 在 16 色下会把默认的薄荷绿、冷白、浅灰都映射为亮青色。
        consoleColors = when (ColorLevel.compute()) {
            ColorLevel.INDEXED_8, ColorLevel.INDEXED_16 -> colors.mapValues { (name, color) ->
                if (color == defaults.getString("colors.$name")) basicColors[name] ?: color else color
            }
            else -> colors
        }
    }

    private fun entry(path: String): String =
        lang.getString(path) ?: defaults.getString(path) ?: "{prefix} Missing language entry: $path"

    private fun buildMessage(
        path: String,
        receiver: ProxyCommandSender?,
        replacements: Array<out Pair<String, Any>>,
        decoration: String = ""
    ): String {
        var message = decoration + entry(path).replace("{prefix}", entry("prefix"))
        val palette = if (receiver?.origin is ConsoleCommandSender) consoleColors else colors
        palette.forEach { (name, value) -> message = message.replace("{$name}", value) }

        replacements.forEach { (key, value) ->
            message = message.replace("{$key}", value.toString())
        }

        return when (receiver) {
            is ProxyPlayer -> message.replacePlaceholder(receiver.cast())
            else -> message.replacePlaceholder()
        }
    }

    internal fun consoleLine(decoration: String, path: String, vararg replacements: Pair<String, Any>) =
        buildMessage(path, console(), replacements, decoration).colored()

    fun send(
        path: String,
        receiver: ProxyCommandSender? = null,
        vararg replacements: Pair<String, Any>
    ) {
        val target = receiver ?: console()
        val message = buildMessage(path, target, replacements)
        target.sendMessage(message.colored())
    }

    fun send(path: String, player: Player, vararg replacements: Pair<String, Any>) {
        send(path, adaptPlayer(player), *replacements)
    }

    fun get(
        path: String,
        receiver: ProxyCommandSender? = null,
        vararg replacements: Pair<String, Any>
    ): ComponentText {
        return Components.text(buildMessage(path, receiver, replacements))
    }
}
