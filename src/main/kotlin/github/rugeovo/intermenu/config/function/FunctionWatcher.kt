package github.rugeovo.intermenu.config.function

import github.rugeovo.intermenu.config.util.YamlDirectory
import github.rugeovo.intermenu.javascript.JavaScriptRuntime
import taboolib.common5.scriptEngineFactory
import taboolib.module.configuration.Configuration
import java.io.File
import javax.script.ScriptEngine

internal object FunctionWatcher {
    private fun directory() = YamlDirectory({ it.absolutePath }) { file ->
        val config = file.bufferedReader().use { Configuration.loadFromReader(it) }
        requireNotNull(config.getString("functions")) { "Missing functions section" }.also { engine().validate(it) }
    }
    private var files = directory()
    private var runtime: JavaScriptRuntime? = null

    private fun engine(): JavaScriptRuntime {
        runtime?.let { return it }
        // 跟随 TabooLib 选择 JDK 内置或独立 Nashorn，保留插件类加载器对 Java.type 的可见性。
        val factory = scriptEngineFactory
        val create = factory.javaClass.getMethod("getScriptEngine", ClassLoader::class.java)
        val engine = create.invoke(factory, javaClass.classLoader) as ScriptEngine
        return JavaScriptRuntime(engine).also { runtime = it }
    }

    fun reload(root: File, changed: Set<File>?, onError: (File, Exception) -> Unit) {
        val blocks = files.load(root, changed, onError)
        engine().install(blocks.values)
    }

    fun evaluate(code: String, variables: Map<String, Any?>) = engine().evaluate(code, variables)

    fun close() {
        files = directory()
        runtime = null
    }
}
