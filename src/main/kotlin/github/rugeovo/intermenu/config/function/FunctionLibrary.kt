package github.rugeovo.intermenu.config.function

import github.rugeovo.intermenu.config.yaml.YamlDirectory
import github.rugeovo.intermenu.config.yaml.loadYaml
import github.rugeovo.intermenu.javascript.JavaScriptService
import java.io.File

/** 只处理 functions 目录中脚本的校验、增量合并和发布。 */
internal object FunctionLibrary {
    private val files = YamlDirectory({ it.absolutePath }) { file ->
        val source = requireNotNull(file.loadYaml().getString("functions")) { "Missing functions section" }
        JavaScriptService.engine().validate(source)
        source
    }

    fun reload(root: File, changed: Set<File>?, onError: (File, Exception) -> Unit) {
        val blocks = files.load(root, changed, onError)
        JavaScriptService.engine().install(blocks.values)
    }

    fun close() {
        files.clear()
        JavaScriptService.close()
    }
}
