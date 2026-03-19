package github.rugeovo.intermenu.config

import github.rugeovo.intermenu.config.Lang.send
import github.rugeovo.intermenu.config.util.DefaultDemoRelease
import github.rugeovo.intermenu.config.util.FileExtensions.deepRead
import github.rugeovo.intermenu.config.util.FileExtensions.unwatch
import github.rugeovo.intermenu.config.util.FileExtensions.watch
import github.rugeovo.intermenu.config.util.LanguageResources
import github.rugeovo.intermenu.menu.ChestMenu
import github.rugeovo.intermenu.menu.CustomMenuHolder
import github.rugeovo.intermenu.menu.MenuConfig.loadMenuConfig
import github.rugeovo.intermenu.menu.MenuConfig.menuConfig
import org.bukkit.Bukkit
import taboolib.common.platform.function.*
import taboolib.module.configuration.Configuration
import java.io.File
import java.util.concurrent.ConcurrentHashMap

object FileWatcher {

    private val menus = ConcurrentHashMap<String, Configuration>()
    private val watchedFiles = ConcurrentHashMap<String, File>()  // 跟踪已监听的文件

    private val menusDir: File
        get() = File(getDataFolder(), Config.menuFolder)

    fun init() {
        ensureMenusDir()
        releaseDefaultMenus()
        loadAndWatchMenus()
    }

    /**
     * 重载所有菜单配置
     *
     * 注意：此方法不会注销/重新注册已存在的动态命令，以避免并发修改 Brigadier 命令树。
     * 已注册的命令会自动使用最新的菜单数据。
     * 如果需要改变命令绑定（添加/删除命令），请重启服务器。
     *
     * @return 加载的菜单数量
     */
    fun reload(): Int {
        // 1. 取消所有旧的监听器
        watchedFiles.values.forEach { it.unwatch() }
        watchedFiles.clear()

        // 2. 清理旧的菜单数据
        menus.clear()
        menuConfig.clear()

        releaseDefaultMenus()

        // 3. 重新加载所有菜单
        loadAndWatchMenus()

        return menus.size
    }

    fun getMenu(name: String): Configuration? = menus[name]

    private fun ensureMenusDir() {
        if (!menusDir.exists()) {
            menusDir.mkdirs()
        }
    }

    private fun releaseDefaultMenus() {
        try {
            DefaultDemoRelease.releaseDirectoryIfEmpty(
                LanguageResources.menuResourcePath(Config.language),
                menusDir
            )
        } catch (e: Exception) {
            info("&clogs.default_menus_release_failed", "error" to (e.message ?: ""))
        }
    }

    private fun loadAndWatchMenus() {
        menusDir.deepRead("yml").forEach { file ->
            loadMenu(file)
            watchMenu(file)
        }
    }

    private fun loadMenu(file: File) {
        val name = file.nameWithoutExtension
        try {
            val config = Configuration.loadFromFile(file)
            menus[name] = config
            loadMenuConfig(name, config)
        } catch (e: Exception) {
            send("fileWatcher.load_failed", console(),
                "file" to file.name, "error" to (e.message ?: ""))
        }
    }

    private fun watchMenu(file: File) {
        val name = file.nameWithoutExtension
        watchedFiles[name] = file  // 记录已监听的文件
        file.watch { changedFile ->
            if (!changedFile.exists()) {
                handleMenuDeleted(name, changedFile)

            } else {
                handleMenuChanged(name, changedFile)
                menus[name]?.let { config ->
                    loadMenuConfig(name, config)
                    // 在 loadMenuConfig 之后刷新已打开的菜单
                    refreshOpenMenus(name)
                }
            }
        }
    }

    private fun handleMenuDeleted(name: String, file: File) {
        file.unwatch()
        watchedFiles.remove(name)  // 从跟踪列表中移除
        menus.remove(name)
        menuConfig.remove(name)
        send("fileWatcher.remove_rename", console(), "file" to file.name)
    }

    private fun handleMenuChanged(name: String, file: File) {
        try {
            menus[name] = Configuration.loadFromFile(file)
            send("fileWatcher.reload_success", console(), "file" to file.name)
        } catch (e: Exception) {
            send("fileWatcher.reload_failed", console(),
                "file" to file.name, "error" to (e.message ?: ""))
        }
    }

    /**
     * 刷新所有已打开的指定菜单
     *
     * @param menuId 菜单 ID（文件名）
     */
    private fun refreshOpenMenus(menuId: String) {
        // 获取最新的菜单配置
        val newMenu = menuConfig[menuId] ?: return

        // 遍历所有在线玩家
        Bukkit.getOnlinePlayers().forEach { player ->
            val holder = player.openInventory.topInventory.holder
            // 检查是否是我们的自定义菜单
            if (holder is CustomMenuHolder) {
                val chestMenu = holder.chestMenu
                // 检查是否是目标菜单
                if (chestMenu.menu.menuId == menuId) {
                    // 延迟 1 tick 重新打开菜单，避免并发问题
                    // 使用新的 Menu 对象创建新的 ChestMenu 实例
                    submit(delay = 1) {
                        ChestMenu(player, newMenu).openChestMenu()
                    }
                }
            }
        }
    }
}
