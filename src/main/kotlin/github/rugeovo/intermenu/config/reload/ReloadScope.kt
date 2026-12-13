package github.rugeovo.intermenu.config.reload

import github.rugeovo.intermenu.config.yaml.isYaml
import java.io.File

/** null 表示全量加载。配置目录本身的事件也要覆盖其所有子文件。 */
internal class ReloadScope(private val changed: Set<File>?, settings: File) {
    fun affects(file: File): Boolean = changed == null || changed.any {
        it.toPath().startsWith(file.toPath()) || file.toPath().startsWith(it.toPath())
    }

    val global = affects(settings)
    val updates = if (global) null else changed
    val refreshWatches = global || changed.orEmpty().any { it.isDirectory || !it.isYaml() }
}
