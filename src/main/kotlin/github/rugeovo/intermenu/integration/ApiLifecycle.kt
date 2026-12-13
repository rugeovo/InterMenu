package github.rugeovo.intermenu.integration

import github.rugeovo.intermenu.api.InterMenuAPI
import org.bukkit.Bukkit
import org.bukkit.event.EventHandler
import org.bukkit.event.HandlerList
import org.bukkit.event.Listener
import org.bukkit.event.server.PluginDisableEvent
import org.bukkit.plugin.Plugin
import org.bukkit.plugin.ServicePriority

internal object ApiLifecycle : Listener {
    private val extensions = ExtensionRegistry()
    private var service: BukkitMenuService? = null

    fun start(plugin: Plugin) {
        val api = BukkitMenuService(extensions)
        service = api
        Bukkit.getPluginManager().registerEvents(this, plugin)
        Bukkit.getServicesManager().register(InterMenuAPI::class.java, api, plugin, ServicePriority.Normal)
    }

    @EventHandler
    fun onDisable(event: PluginDisableEvent) {
        extensions.release(event.plugin)
    }

    fun stop() {
        val api = service ?: return
        service = null
        api.disable()
        Bukkit.getServicesManager().unregister(InterMenuAPI::class.java, api)
        HandlerList.unregisterAll(this)
        extensions.clear()
    }
}
