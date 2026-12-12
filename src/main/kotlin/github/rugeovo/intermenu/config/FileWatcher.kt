package github.rugeovo.intermenu.config

import github.rugeovo.intermenu.config.function.FunctionWatcher
import github.rugeovo.intermenu.config.util.DefaultDemoRelease
import github.rugeovo.intermenu.config.util.DirectoryWatcher
import github.rugeovo.intermenu.config.util.LanguageResources
import github.rugeovo.intermenu.config.util.YamlDirectory
import github.rugeovo.intermenu.listener.DynamicCommandRegistry
import github.rugeovo.intermenu.menu.ChestMenu
import github.rugeovo.intermenu.menu.CustomMenuHolder
import github.rugeovo.intermenu.menu.MenuConfig
import github.rugeovo.intermenu.menu.data.Menu
import github.rugeovo.intermenu.menu.topInventory
import org.bukkit.Bukkit
import taboolib.common.platform.function.getDataFolder
import taboolib.common.platform.function.submit
import taboolib.common.platform.function.warning
import taboolib.common.platform.service.PlatformExecutor
import taboolib.module.configuration.Configuration
import java.io.File
import java.nio.file.FileSystems

/** 监听、手动重载共用一条加载路径。所有注册和窗口切换都在服务器线程上执行。 */
object FileWatcher : AutoCloseable {
    data class Result(val menus: Int, val failures: Int)

    private val data get() = getDataFolder().absoluteFile.normalize()
    private var menus = YamlDirectory(File::nameWithoutExtension, MenuConfig::parse)
    private var watcher: DirectoryWatcher? = null
    private var polling: PlatformExecutor.PlatformTask? = null

    fun init() {
        load(null, startup = true)
        polling = submit(period = 3) {
            try {
                val changes = watcher?.poll().orEmpty()
                if (changes.isNotEmpty()) load(changes)
            } catch (error: Exception) {
                warning("InterMenu reload failed: ${error.message}")
            }
        }
    }

    fun reload(): Result = load(null)

    fun getMenu(name: String): Configuration? = MenuConfig[name]?.config

    private fun load(changed: Set<File>?, startup: Boolean = false): Result {
        var failures = 0
        fun failed(file: File, error: Exception) {
            failures++
            warning("InterMenu: $file: ${error.message ?: error.javaClass.simpleName}")
        }
        fun attempt(file: File, block: () -> Unit) {
            try {
                block()
            } catch (error: Exception) {
                failed(file, error)
            }
        }
        fun affected(file: File): Boolean = changed == null || changed.any {
            it.toPath().startsWith(file.toPath()) || file.toPath().startsWith(it.toPath())
        }

        val settings = data.resolve("config.yml")
        val anvil = data.resolve("Anvil.yml")
        val global = affected(settings)
        if (global && !startup) attempt(settings) {
            Config.config = settings.bufferedReader().use { Configuration.loadFromReader(it) }
        }
        if (affected(anvil) && !startup) attempt(anvil) {
            AnvilConfig.config = anvil.bufferedReader().use { Configuration.loadFromReader(it) }
        }

        val language = Config.language
        val langFile = LanguageResources.langFile(language).absoluteFile.normalize()
        if (!startup && (global || affected(langFile))) attempt(langFile) { Lang.reload(language) }

        val menuDir = data.resolve(Config.menuFolder).normalize()
        val functionDir = data.resolve("functions")
        if (startup) {
            attempt(menuDir) {
                DefaultDemoRelease.releaseDirectoryIfEmpty(LanguageResources.menuResourcePath(language), menuDir)
            }
            attempt(functionDir) {
                DefaultDemoRelease.releaseDirectoryIfEmpty(LanguageResources.functionResourcePath(language), functionDir)
            }
        }

        if (global || changed.anyDirectory()) {
            attempt(data) { watch(menuDir, functionDir, langFile.parentFile) }
        }
        val updates = if (global) null else changed
        if (global || affected(functionDir)) attempt(functionDir) {
            FunctionWatcher.reload(functionDir, updates, ::failed)
        }
        if (global || affected(menuDir)) attempt(menuDir) {
            val previous = MenuConfig.menuConfig
            val next = menus.load(menuDir, updates, ::failed)
            MenuConfig.publish(next)
            DynamicCommandRegistry.sync()
            if (!startup) refreshViewers(previous, next)
        }
        return Result(MenuConfig.menuConfig.size, failures)
    }

    private fun Set<File>?.anyDirectory() = this?.any { it.isDirectory || !it.extension.equals("yml", true) } == true

    private fun watch(menuDir: File, functionDir: File, langDir: File) {
        val next = DirectoryWatcher(FileSystems.getDefault().newWatchService())
        try {
            next.watch(data, recursive = false)
            next.watch(langDir, recursive = false)
            for (dir in listOf(menuDir, functionDir)) {
                check(dir.isDirectory || dir.mkdirs()) { "Cannot create directory $dir" }
                next.watch(dir)
            }
        } catch (error: Exception) {
            next.close()
            throw error
        }
        watcher?.close()
        watcher = next
    }

    private fun refreshViewers(previous: Map<String, Menu>, next: Map<String, Menu>) {
        if (previous.isEmpty()) return
        for (player in Bukkit.getOnlinePlayers()) {
            val holder = player.topInventory().holder as? CustomMenuHolder ?: continue
            val session = holder.chestMenu
            val id = session.menu.menuId
            val replacement = next[id]
            if (previous[id] === replacement) continue
            submit(delay = 1) {
                // 等待期间玩家可能已经关闭或切换窗口，也可能又发生了一次重载。
                if (!player.isOnline || player.topInventory().holder !== holder) return@submit
                if (MenuConfig[id] !== replacement) return@submit
                if (replacement == null) player.closeInventory()
                else ChestMenu(player, replacement).openChestMenu(session.vars.toMap())
            }
        }
    }

    override fun close() {
        polling?.cancel()
        polling = null
        watcher?.close()
        watcher = null
        menus = YamlDirectory(File::nameWithoutExtension, MenuConfig::parse)
        MenuConfig.publish(emptyMap())
        DynamicCommandRegistry.clear()
        FunctionWatcher.close()
    }
}
