package github.rugeovo.intermenu.config

import github.rugeovo.intermenu.config.util.LanguageResources
import github.rugeovo.intermenu.config.yaml.loadYaml
import github.rugeovo.intermenu.platform.replacePlaceholder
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
    }

    private fun buildMessage(
        path: String,
        receiver: ProxyCommandSender?,
        replacements: Array<out Pair<String, Any>>
    ): String {
        val raw = lang.getString(path) ?: defaults.getString(path) ?: "{prefix} Missing language entry: $path"
        val prefix = lang.getString("prefix") ?: "&3[InterMenu]"
        var message = raw.replace("{prefix}", prefix)

        replacements.forEach { (key, value) ->
            message = message.replace("{$key}", value.toString())
        }

        message = when (receiver) {
            is ProxyPlayer -> message.replacePlaceholder(receiver.cast())
            else -> message.replacePlaceholder()
        }

        return message
    }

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
