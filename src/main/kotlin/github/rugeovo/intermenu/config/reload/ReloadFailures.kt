package github.rugeovo.intermenu.config.reload

import taboolib.common.platform.function.warning
import java.io.File

/** 同一轮加载内按文件报告错误，后续文件仍可继续加载。 */
internal class ReloadFailures {
    var count = 0
        private set

    fun report(file: File, error: Exception) {
        count++
        warning("InterMenu: $file: ${error.message ?: error.javaClass.simpleName}")
    }

    fun attempt(file: File, block: () -> Unit) {
        try {
            block()
        } catch (error: Exception) {
            report(file, error)
        }
    }
}
