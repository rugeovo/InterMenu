package github.rugeovo.intermenu.config.util

import java.io.File
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.StandardWatchEventKinds.ENTRY_CREATE
import java.nio.file.StandardWatchEventKinds.ENTRY_DELETE
import java.nio.file.StandardWatchEventKinds.ENTRY_MODIFY
import java.nio.file.StandardWatchEventKinds.OVERFLOW
import java.nio.file.WatchKey
import java.nio.file.WatchService

/**
 * 由 TabooLib 主线程定时非阻塞轮询，不额外创建插件线程。
 * 编辑器的删除、重建、写入通常会产生多条事件，等待一次安静的轮询再交付。
 */
internal class DirectoryWatcher(private val service: WatchService) : AutoCloseable {
    private val directories = mutableMapOf<Path, WatchKey>()
    private val pending = linkedSetOf<File>()
    private var batches = 0

    fun watch(root: File, recursive: Boolean = true) {
        val path = root.absoluteFile.normalize().toPath()
        if (!recursive) {
            register(path)
            return
        }
        Files.walk(path).use { paths ->
            paths.filter { Files.isDirectory(it) && !Files.isSymbolicLink(it) }.forEach(::register)
        }
    }

    private fun register(path: Path) {
        if (directories[path]?.isValid == true) return
        directories[path] = path.register(service, ENTRY_CREATE, ENTRY_DELETE, ENTRY_MODIFY)
    }

    fun poll(): Set<File> {
        var received = false
        while (true) {
            val key = service.poll() ?: break
            val directory = key.watchable() as Path
            for (event in key.pollEvents()) {
                val path = if (event.kind() == OVERFLOW) directory else directory.resolve(event.context() as Path)
                if (Files.isDirectory(path) || directories.containsKey(path) || path.toFile().isYaml()) {
                    pending.add(path.toFile())
                    received = true
                }
            }
            if (!key.reset()) {
                directories.remove(directory, key)
                pending.add(directory.toFile())
                received = true
            }
        }
        if (received && ++batches < 4) return emptySet()
        if (pending.isEmpty()) return emptySet()
        batches = 0
        return pending.toSet().also { pending.clear() }
    }

    override fun close() {
        service.close()
        directories.clear()
        pending.clear()
    }
}

internal fun File.isYaml() = extension.equals("yml", ignoreCase = true)
