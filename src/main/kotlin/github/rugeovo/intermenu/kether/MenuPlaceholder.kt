package github.rugeovo.intermenu.kether

import org.bukkit.Bukkit
import org.bukkit.OfflinePlayer
import taboolib.common.platform.function.warning
import taboolib.module.kether.*

/** 共享核无法直接链接可选插件。仅从已启用的 PAPI 实例解析入口。 */
internal fun String.replacePlaceholder(player: OfflinePlayer? = null): String {
    if ('%' !in this) return this
    val plugin = Bukkit.getPluginManager().getPlugin("PlaceholderAPI")?.takeIf { it.isEnabled } ?: return this
    return try {
        val api = plugin.javaClass.classLoader.loadClass("me.clip.placeholderapi.PlaceholderAPI")
        val replace = api.getMethod("setPlaceholders", OfflinePlayer::class.java, String::class.java)
        replace.invoke(null, player, this) as? String ?: this
    } catch (failure: ReflectiveOperationException) {
        warning("PlaceholderAPI: ${failure.cause ?: failure}")
        this
    }
}

object MenuPlaceholder {
    @KetherParser(["papi", "placeholder"], namespace = "intermenu")
    fun parser() = scriptParser {
        val input = it.nextParsedAction()
        actionTake { run(input).str { text -> text.replacePlaceholder(player().cast()) } }
    }
}
