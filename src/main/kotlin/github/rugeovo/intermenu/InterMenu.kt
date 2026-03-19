package github.rugeovo.intermenu

import github.rugeovo.intermenu.config.FileWatcher
import github.rugeovo.intermenu.config.Lang
import github.rugeovo.intermenu.config.function.FunctionWatcher
import github.rugeovo.intermenu.config.Lang.send
import github.rugeovo.intermenu.menu.placeholder.method.KetherMethod
import github.rugeovo.intermenu.menu.placeholder.method.NodeMethod
import github.rugeovo.intermenu.menu.placeholder.PlaceholderMethods
import github.rugeovo.intermenu.metrics.Metrics
import org.bukkit.Bukkit
import org.bukkit.inventory.Inventory
import org.bukkit.inventory.ItemStack
import taboolib.common.platform.Plugin
import taboolib.common.platform.function.console
import taboolib.module.configuration.Configuration
import taboolib.platform.util.bukkitPlugin

object InterMenu : Plugin() {

    override fun onEnable() {
        Lang.init()
        send("plugin.starting", console())

        // 注册占位符方法
        PlaceholderMethods.register("node", NodeMethod)
        PlaceholderMethods.register("kether", KetherMethod)

        // 初始化全局函数
        FunctionWatcher.init()

        // 初始化菜单配置
        FileWatcher.init()

        send("plugin.enabled", console())
        val pluginId = 29241

        val metrics = Metrics( bukkitPlugin, pluginId)

        metrics.addCustomChart(Metrics.SingleLineChart("players", { Bukkit.getOnlinePlayers().size }))

    }

    override fun onActive() {

    }

    override fun onDisable() {
        send("plugin.disabled", console())
    }

    fun test(item: ItemStack,inventory: Inventory,configuration: Configuration){
        configuration.getConfigurationSection("item-skin")?.getKeys(false)

    }

}
