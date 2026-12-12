package github.rugeovo.intermenu.javascript

import javax.script.Compilable
import javax.script.CompiledScript
import javax.script.ScriptEngine

/**
 * 只缓存编译结果。每次执行使用独立的全局对象，在同一作用域中定义 utils 和用户脚本，
 * 让函数能看到本次的 player/menu/clickEvent，嵌套调用也不会覆盖外层上下文。
 */
internal class JavaScriptRuntime(private val engine: ScriptEngine, private val capacity: Int = 256) {
    private val compiler = engine as Compilable
    private val scripts = object : LinkedHashMap<String, CompiledScript>(16, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, CompiledScript>): Boolean =
            size > capacity
    }
    private var functions = compiler.compile("var utils = {};")

    @Synchronized
    fun validate(block: String) {
        compiler.compile("(function() {\n$block\n});")
    }

    @Synchronized
    fun install(blocks: Collection<String>) {
        val source = blocks.joinToString("\n")
        val names = declaration.findAll(source).map { it.groupValues[1] }.distinct()
        val exports = names.joinToString(", ") { "$it: typeof $it === 'function' ? $it : undefined" }
        // 仅在完整函数库编译成功后替换，不能让半写入的文件破坏正在使用的库。
        functions = compiler.compile("var utils = (function() {\n$source\nreturn { $exports };\n})();")
        scripts.clear()
    }

    @Synchronized
    fun evaluate(code: String, variables: Map<String, Any?>): Any? {
        val bindings = engine.createBindings()
        variables.forEach { (name, value) -> if (name.isNotEmpty()) bindings[name] = value }
        functions.eval(bindings)
        return scripts.getOrPut(code) { compiler.compile(code) }.eval(bindings)
    }

    companion object {
        private val declaration = Regex("""(?m)^\s*function\s+([\w$]+)\s*\(""")
    }
}
