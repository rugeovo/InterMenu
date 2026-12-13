package github.rugeovo.intermenu.platform

import github.rugeovo.intermenu.menu.session.MenuTimings
import java.lang.reflect.Method
import java.lang.ref.WeakReference
import org.bukkit.Bukkit
import org.bukkit.OfflinePlayer
import taboolib.common.platform.function.warning

@Volatile private var cachedMethod = WeakReference<Method>(null)

/** 共享核无法直接链接可选插件。仅从已启用的 PAPI 实例解析入口。 */
internal fun String.replacePlaceholder(player: OfflinePlayer? = null): String {
    if ('%' !in this) return this
    val plugin = Bukkit.getPluginManager().getPlugin("PlaceholderAPI")?.takeIf { it.isEnabled } ?: return this
    val start = System.nanoTime()
    return try {
        val loader = plugin.javaClass.classLoader
        val replace = cachedMethod.get()?.takeIf { it.declaringClass.classLoader === loader }
            ?: loader.loadClass("me.clip.placeholderapi.PlaceholderAPI")
                .getMethod("setPlaceholders", OfflinePlayer::class.java, String::class.java)
                .also { cachedMethod = WeakReference(it) }
        replace.invoke(null, player, this) as? String ?: this
    } catch (failure: ReflectiveOperationException) {
        warning("PlaceholderAPI: ${failure.cause ?: failure}")
        this
    } finally {
        MenuTimings.record(MenuTimings.Operation.PAPI, start)
    }
}
