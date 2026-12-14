package github.rugeovo.intermenu

import github.rugeovo.intermenu.config.FileWatcher
import github.rugeovo.intermenu.config.Lang
import org.bukkit.Bukkit
import taboolib.common.platform.function.console
import taboolib.platform.util.bukkitPlugin

/** 每行 14 列，半高方块保留标志左上角的留白和中央折角。 */
internal fun showStartupBanner(loaded: FileWatcher.Result, elapsedMs: Long) {
    val plugin = bukkitPlugin.description
    val status = if (loaded.failures == 0) "plugin.enabled" else "plugin.enabled_partial"
    val lines = mutableListOf<String>()

    fun line(logo: String, path: String, vararg values: Pair<String, Any>) {
        lines += Lang.consoleLine("  $logo    {text}", path, *values)
    }

    line("{accent}███        {text}███", "plugin.banner.title", "name" to plugin.name, "version" to plugin.version)
    line("{accent}▀▀▀        {text}███", "plugin.banner.description")
    line("{text}████▄▄  ▄▄████", "plugin.banner.authors", "authors" to plugin.authors.joinToString(", "))
    line(
        "{text}███▀▀████▀▀███", "plugin.banner.runtime",
        "server" to Bukkit.getName(),
        "minecraft" to Bukkit.getBukkitVersion().substringBefore('-'),
        "java" to System.getProperty("java.version")
    )
    line("{text}███  ▀▀▀▀  ███", "plugin.banner.summary", "count" to loaded.menus, "elapsed" to elapsedMs)
    line("{text}███        ███", status, "errors" to loaded.failures)
    // 整块作为一条日志，避免每行重复时间戳或被其他插件的消息隔开。
    console().sendMessage(lines.joinToString("\n", prefix = "\n"))
}
