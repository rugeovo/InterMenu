package github.rugeovo.intermenu.config.util

import taboolib.common5.FileWatcher
import java.io.File
import java.util.concurrent.ConcurrentHashMap


object FileExtensions {

    private val fileWatcher = FileWatcher.INSTANCE
    private val watchedFiles = ConcurrentHashMap.newKeySet<File>()

    /**
     * 监听文件改动
     *
     * @throws IllegalStateException 如果文件已经在监听中
     */
    fun File.watch(callback: (File) -> Unit) {
        require(this !in watchedFiles) {
            "File $absolutePath is already being watched"
        }

        fileWatcher.addSimpleListener(this) { callback(this) }
        watchedFiles.add(this)
    }

    /**
     * 取消监听
     */
    fun File.unwatch() {
        if (watchedFiles.remove(this)) {
            fileWatcher.removeListener(this)
        }
    }

    /**
     * 递归读取文件夹内所有指定后缀名的文件
     */
    fun File.deepRead(extension: String): List<File> =
        walkTopDown()
            .filter { it.isFile && it.extension == extension }
            .toList()
}
