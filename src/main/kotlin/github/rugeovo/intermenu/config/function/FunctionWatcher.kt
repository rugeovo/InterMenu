package github.rugeovo.intermenu.config.function

import github.rugeovo.intermenu.config.Config
import github.rugeovo.intermenu.config.Lang.send
import github.rugeovo.intermenu.config.util.DefaultDemoRelease
import github.rugeovo.intermenu.config.util.FileExtensions.deepRead
import github.rugeovo.intermenu.config.util.FileExtensions.unwatch
import github.rugeovo.intermenu.config.util.FileExtensions.watch
import github.rugeovo.intermenu.config.util.LanguageResources
import taboolib.common.platform.function.console
import taboolib.common.platform.function.getDataFolder
import taboolib.module.configuration.Configuration
import java.io.File
import taboolib.common5.compileJS
import java.util.concurrent.ConcurrentHashMap
import javax.script.Compilable
import javax.script.CompiledScript
import javax.script.ScriptEngine

object FunctionWatcher {

    // key: 文件名（不含扩展名），value: 该文件 functions: 键的 JS 代码块
    private val functionBlocks = ConcurrentHashMap<String, String>()
    private val watchedFiles = ConcurrentHashMap<String, File>()
    private val functionNameRegex = Regex("""(?m)^\s*function\s+(\w+)\s*\(""")

    @Volatile private var functionCode: String = ""

    // 版本号：热重载时自增，令各线程的 ThreadLocal 状态失效
    @Volatile private var version: Int = 0

    // 每个线程独立持有：版本号 + ScriptEngine + 编译缓存
    // key of cache: 用户脚本的 hashCode，版本变化时整个 ThreadState 一起丢弃
    private data class ThreadState(
        val version: Int,
        val engine: ScriptEngine,
        val cache: MutableMap<Int, CompiledScript> = mutableMapOf()
    )

    private val threadLocalState = ThreadLocal<ThreadState?>()

    private val functionsDir: File
        get() = File(getDataFolder(), "functions")

    // -------------------------------------------------------------------------
    // 公开 API
    // -------------------------------------------------------------------------

    /**
     * 返回当前线程的 [ScriptEngine]，已预加载 utils 对象。
     * 版本号变化时自动重建（惰性）。
     */
    fun getEngine(): ScriptEngine = getState().engine

    /**
     * 编译用户脚本并缓存，版本变化时缓存自动随线程状态一起失效。
     * 相同脚本在同一线程+版本内只编译一次。
     */
    fun getOrCompile(code: String): CompiledScript {
        val state = getState()
        return state.cache.getOrPut(code.hashCode()) {
            (state.engine as Compilable).compile(code)
        }
    }

    // -------------------------------------------------------------------------
    // 初始化 / 重载
    // -------------------------------------------------------------------------

    fun init() {
        ensureFunctionsDir()
        releaseDefaultFunctions()
        loadAndWatchFunctions()
    }

    /**
     * 重载所有函数配置，返回加载的文件数
     */
    fun reload(): Int {
        watchedFiles.values.forEach { it.unwatch() }
        watchedFiles.clear()
        functionBlocks.clear()
        releaseDefaultFunctions()
        loadAndWatchFunctions()
        return functionBlocks.size
    }

    // -------------------------------------------------------------------------
    // 内部实现
    // -------------------------------------------------------------------------

    private fun getState(): ThreadState {
        val current = threadLocalState.get()
        if (current?.version == version) return current
        // 版本不一致：重建 engine + 清空编译缓存
        val state = ThreadState(version, createEngine())
        threadLocalState.set(state)
        return state
    }

    /**
     * 创建 ScriptEngine 并将 utils 对象 eval 进去（仅在引擎创建时执行一次）
     */
    /**
     * 借用 TabooLib 的 compileJS() 获取兼容的 ScriptEngine 实例，
     * 避免直接调用 ScriptEngineManager 在高版本 JVM（Java 15+）上因 Nashorn 移除而失败。
     */
    private fun createEngine(): ScriptEngine {
        val engine = "0".compileJS()?.engine
            ?: error("JavaScript engine unavailable - TabooLib compileJS returned null")
        engine.eval(if (functionCode.isNotEmpty()) buildUtilsCode() else "var utils = {};")
        return engine
    }

    /**
     * 将所有函数代码块包装为 IIFE，赋值给 utils 对象
     *
     * 示例输出：
     * ```js
     * var utils = (function() {
     *   function test(num) { ... }
     *   function test2(num) { ... }
     *   return { test: test, test2: test2 };
     * })();
     * ```
     */
    private fun buildUtilsCode(): String {
        val exportedNames = functionNameRegex.findAll(functionCode)
            .map { it.groupValues[1] }
            .distinct()
            .toList()
        if (exportedNames.isEmpty()) return "var utils = {};"
        val exports = exportedNames.joinToString(", ") { "$it: $it" }
        return """
var utils = (function() {
$functionCode
  return { $exports };
})();
""".trimIndent()
    }

    private fun rebuildFunctionCode() {
        functionCode = functionBlocks.values.joinToString("\n")
        version++   // 各线程下次调用 getState() 时会惰性重建 engine
    }

    private fun ensureFunctionsDir() {
        if (!functionsDir.exists()) functionsDir.mkdirs()
    }

    private fun releaseDefaultFunctions() {
        try {
            DefaultDemoRelease.releaseDirectoryIfEmpty(
                LanguageResources.functionResourcePath(Config.language),
                functionsDir
            )
        } catch (_: Exception) {}
    }

    private fun loadAndWatchFunctions() {
        functionsDir.deepRead("yml").forEach { file ->
            loadFunctions(file)
            watchFunction(file)
        }
        rebuildFunctionCode()
    }

    private fun loadFunctions(file: File) {
        val name = file.nameWithoutExtension
        try {
            val config = Configuration.loadFromFile(file)
            val code = config.getString("functions") ?: return
            functionBlocks[name] = code
        } catch (e: Exception) {
            send("functionWatcher.load_failed", console(), "file" to file.name, "error" to (e.message ?: ""))
        }
    }

    private fun watchFunction(file: File) {
        val name = file.nameWithoutExtension
        watchedFiles[name] = file
        file.watch { changedFile ->
            if (!changedFile.exists()) handleFunctionDeleted(name, changedFile)
            else handleFunctionChanged(name, changedFile)
        }
    }

    private fun handleFunctionDeleted(name: String, file: File) {
        file.unwatch()
        watchedFiles.remove(name)
        functionBlocks.remove(name)
        rebuildFunctionCode()
        send("functionWatcher.remove_rename", console(), "file" to file.name)
    }

    private fun handleFunctionChanged(name: String, file: File) {
        try {
            val config = Configuration.loadFromFile(file)
            val code = config.getString("functions") ?: return
            functionBlocks[name] = code
            rebuildFunctionCode()
            send("functionWatcher.reload_success", console(), "file" to file.name)
        } catch (e: Exception) {
            send("functionWatcher.reload_failed", console(), "file" to file.name, "error" to (e.message ?: ""))
        }
    }
}
