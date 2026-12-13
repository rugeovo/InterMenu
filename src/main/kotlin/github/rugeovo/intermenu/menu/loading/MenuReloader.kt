package github.rugeovo.intermenu.menu.loading

import github.rugeovo.intermenu.config.yaml.YamlDirectory
import java.io.File

internal class MenuReloader {
    private val files = YamlDirectory(File::nameWithoutExtension, ::loadMenu)

    fun reload(root: File, changed: Set<File>?, onError: (File, Exception) -> Unit) {
        val next = files.load(root, changed, onError)
        MenuCatalog.replaceFiles(next)
    }

    fun close() {
        files.clear()
        MenuCatalog.clear()
    }
}
