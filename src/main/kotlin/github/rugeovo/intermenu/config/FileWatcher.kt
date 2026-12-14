package github.rugeovo.intermenu.config

import github.rugeovo.intermenu.config.reload.ConfigReloader
import github.rugeovo.intermenu.config.watch.DirectoryWatcher
import github.rugeovo.intermenu.menu.MenuConfig
import taboolib.common.platform.function.getDataFolder
import taboolib.common.platform.function.submit
import taboolib.common.platform.function.warning
import taboolib.common.platform.service.PlatformExecutor
import taboolib.module.configuration.Configuration
import java.io.File
import java.nio.file.FileSystems

/** 只管理目录监听和轮询。手动重载和监听事件共用同一个加载入口。 */
object FileWatcher : AutoCloseable {
    data class Result(val menus: Int, val failures: Int)

    private val data get() = getDataFolder().absoluteFile.normalize()
    private val reloader = ConfigReloader(::watch)
    private var watcher: DirectoryWatcher? = null
    private var polling: PlatformExecutor.PlatformTask? = null

    fun init(): Result {
        val result = reloader.load(data, null, startup = true)
        polling = submit(period = 3) {
            try {
                val changes = watcher?.poll().orEmpty()
                if (changes.isNotEmpty()) reloader.load(data, changes)
            } catch (error: Exception) {
                warning("InterMenu reload failed: ${error.message}")
            }
        }
        return result
    }

    fun reload(): Result = reloader.load(data, null)

    fun getMenu(name: String): Configuration? = MenuConfig[name]?.config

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

    override fun close() {
        polling?.cancel()
        polling = null
        watcher?.close()
        watcher = null
        reloader.close()
    }
}
