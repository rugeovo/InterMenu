package github.rugeovo.intermenu.config

import github.rugeovo.intermenu.config.yaml.isYaml
import github.rugeovo.intermenu.config.yaml.loadYaml
import github.rugeovo.intermenu.javascript.JavaScriptService
import github.rugeovo.intermenu.menu.loading.loadMenu
import taboolib.common.platform.function.getDataFolder
import java.io.File
import java.nio.file.Files

/** 用本地集合校验磁盘内容，不替换已发布的菜单、函数库或命令。 */
internal object MenuValidation {
    data class Result(val count: Int, val errors: List<String>)

    fun check(id: String? = null): Result {
        val data = getDataFolder()
        val errors = mutableListOf<String>()
        val ids = mutableSetOf<String>()
        val commands = mutableMapOf<String, String>()
        var count = 0
        fun visit(root: File, read: (File) -> Unit) {
            root.walkTopDown().onEnter { !Files.isSymbolicLink(it.toPath()) }.onFail { file, error ->
                errors += "$file: ${error.message}"
            }.filter { it.isFile && it.isYaml() }.forEach { file ->
                try {
                    read(file)
                } catch (error: Exception) {
                    errors += "${file.relativeTo(data)}: ${error.message ?: error.javaClass.simpleName}"
                }
            }
        }
        visit(data.resolve(Config.menuFolder)) { file ->
            val name = file.nameWithoutExtension
            if (id != null && name != id) return@visit
            count++
            require(ids.add(name)) { "Duplicate menu ID '$name'" }
            val menu = loadMenu(file)
            menu.bindings.commands.forEach { command ->
                val first = commands.putIfAbsent(command, name)
                require(first == null) { "/$command already bound by $first" }
            }
        }
        if (id != null && count == 0) errors += "Unknown file menu '$id'"
        if (id == null) {
            val blocks = mutableListOf<String>()
            visit(data.resolve("functions")) { file ->
                val code = requireNotNull(file.loadYaml().getString("functions")) { "Missing functions section" }
                JavaScriptService.engine().validate(code)
                blocks += code
            }
            try {
                JavaScriptService.engine().validate(blocks.joinToString("\n"))
            } catch (error: Exception) {
                errors += "functions: ${error.message}"
            }
        }
        return Result(count, errors)
    }
}
