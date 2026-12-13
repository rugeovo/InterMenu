package github.rugeovo.intermenu

import github.rugeovo.intermenu.config.FileWatcher
import github.rugeovo.intermenu.config.Lang
import github.rugeovo.intermenu.integration.ApiLifecycle
import github.rugeovo.intermenu.menu.placeholder.PlaceholderMethods
import github.rugeovo.intermenu.menu.placeholder.method.KetherMethod
import github.rugeovo.intermenu.menu.placeholder.method.NodeMethod
import github.rugeovo.intermenu.menu.session.MenuSessions
import github.rugeovo.intermenu.metrics.Metrics
import org.bukkit.Bukkit
import taboolib.common.platform.Plugin
import taboolib.platform.util.bukkitPlugin

object InterMenu : Plugin() {
    private const val METRICS_ID = 29241
    private var metrics: Metrics? = null

    override fun onEnable() {
        Lang.reload()
        Lang.send("plugin.starting")
        PlaceholderMethods.register("node", NodeMethod)
        PlaceholderMethods.register("kether", KetherMethod)
        MenuSessions.start()
        FileWatcher.init()
        ApiLifecycle.start(bukkitPlugin)
        metrics = Metrics(bukkitPlugin, METRICS_ID).apply {
            addCustomChart(Metrics.SingleLineChart("players") { Bukkit.getOnlinePlayers().size })
        }
        Lang.send("plugin.enabled")
    }

    override fun onDisable() {
        try {
            MenuSessions.close()
        } finally {
            ApiLifecycle.stop()
            metrics?.shutdown()
            metrics = null
            FileWatcher.close()
        }
        Lang.send("plugin.disabled")
    }
}
