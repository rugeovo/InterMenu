package github.rugeovo.intermenu.config

import github.rugeovo.intermenu.config.util.FileExtensions.unwatch
import github.rugeovo.intermenu.config.util.FileExtensions.watch
import github.rugeovo.intermenu.config.util.LanguageResources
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
import taboolib.platform.compat.replacePlaceholder
import java.io.File

object Lang {

    lateinit var lang: Configuration
        private set

    private var watchedLangFile: File? = null

    fun init(language: String = Config.language) {
        loadLanguage(language)
    }

    fun reload(language: String = Config.language) {
        loadLanguage(language)
    }

    private fun loadLanguage(language: String) {
        val normalizedLanguage = LanguageResources.normalizeLanguage(language)
        LanguageResources.ensureLanguageFile(normalizedLanguage)
        val languageFile = LanguageResources.langFile(normalizedLanguage)

        watchedLangFile?.takeIf { it != languageFile }?.unwatch()
        loadFromFile(languageFile)

        if (watchedLangFile != languageFile) {
            languageFile.watch { changedFile ->
                if (!changedFile.exists()) {
                    return@watch
                }
                runCatching {
                    loadFromFile(changedFile)
                }.onFailure { ex ->
                    warning("Failed to reload language file ${changedFile.name}: ${ex.message ?: ""}")
                }
            }
            watchedLangFile = languageFile
        }
    }

    private fun loadFromFile(file: File) {
        lang = Configuration.loadFromFile(file)
    }

    private fun buildMessage(
        path: String,
        receiver: ProxyCommandSender?,
        replacements: Array<out Pair<String, Any>>
    ): String {
        val raw = lang.getString(path) ?: "{prefix} Missing language entry: $path"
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
