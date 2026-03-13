package github.rugeovo.intermenu.config

import org.bukkit.entity.Player
import taboolib.common.platform.ProxyCommandSender
import taboolib.common.platform.ProxyPlayer
import taboolib.common.platform.function.adaptPlayer
import taboolib.common.platform.function.console
import taboolib.module.chat.ComponentText
import taboolib.module.chat.Components
import taboolib.module.chat.colored
import taboolib.module.configuration.Config
import taboolib.module.configuration.Configuration
import taboolib.platform.compat.replacePlaceholder

object Lang {

    @Config("lang.yml", autoReload = true)
    lateinit var lang: Configuration

    private fun buildMessage(
        path: String,
        receiver: ProxyCommandSender?,
        replacements: Array<out Pair<String, Any>>
    ): String {
        val raw = lang.getString(path) ?: "{prefix} 未能在 $path 获取到配置项"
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