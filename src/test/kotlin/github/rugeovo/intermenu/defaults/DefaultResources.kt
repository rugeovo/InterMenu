package github.rugeovo.intermenu.defaults

import github.rugeovo.intermenu.javascript.JavaScriptRuntime
import org.openjdk.nashorn.api.scripting.NashornScriptEngineFactory
import org.yaml.snakeyaml.Yaml
import java.io.File

internal fun loadDefaults(language: String, folder: String, pack: String = "defaults"): List<Map<*, *>> {
    val root = File("src/main/resources/$pack/$language/$folder")
    return root.walkTopDown().filter { it.extension == "yml" }.sortedBy { it.path }.map { file ->
        file.reader().use { Yaml().load<Map<*, *>>(it) }
    }.toList()
}

internal fun defaultFunctions(language: String): JavaScriptRuntime {
    val functions = loadDefaults(language, "functions").map { requireNotNull(it["functions"]).toString() }
    require(functions.size == 7)
    return JavaScriptRuntime(NashornScriptEngineFactory().scriptEngine).apply { install(functions) }
}
