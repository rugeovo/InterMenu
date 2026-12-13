package github.rugeovo.intermenu.javascript

import taboolib.common5.scriptEngineFactory
import javax.script.ScriptEngine

/** 共享函数加载和菜单执行使用同一个运行时，插件停用时释放引用。 */
internal object JavaScriptService {
    private var runtime: JavaScriptRuntime? = null

    fun engine(): JavaScriptRuntime {
        runtime?.let { return it }
        // 跟随 TabooLib 选择 JDK 内置或独立 Nashorn，保留插件类加载器对 Java.type 的可见性。
        val factory = scriptEngineFactory
        val create = factory.javaClass.getMethod("getScriptEngine", ClassLoader::class.java)
        val engine = create.invoke(factory, javaClass.classLoader) as ScriptEngine
        return JavaScriptRuntime(engine).also { runtime = it }
    }

    fun close() {
        runtime = null
    }
}
