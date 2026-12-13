package github.rugeovo.intermenu.menu.placeholder

import java.util.concurrent.ConcurrentHashMap

/**
 * 占位符方法注册表
 *
 * 管理所有可用的占位符方法
 * 支持动态注册和执行
 */
object PlaceholderMethods {

    private val methods = ConcurrentHashMap<String, PlaceholderMethod>()

    /**
     * 注册占位符方法
     *
     * @param name 方法名(如 "node", "calc")
     * @param method 方法实现
     */
    fun register(name: String, method: PlaceholderMethod) {
        methods[name] = method
    }

    internal fun registerOwned(name: String, method: PlaceholderMethod): () -> Unit {
        require(methods.putIfAbsent(name, method) == null) { "Placeholder already registered: $name" }
        return { methods.remove(name, method) }
    }

    /**
     * 执行占位符方法
     *
     * @param name 方法名
     * @param args 方法参数
     * @return 执行结果,如果方法不存在或执行失败返回 null
     */
    fun execute(name: String, args: String): String? {
        return methods[name]?.execute(args)
    }

    /**
     * 检查方法是否已注册
     */
    fun hasMethod(name: String): Boolean {
        return methods.containsKey(name)
    }

    /**
     * 获取所有已注册的方法名
     */
    fun getMethodNames(): Set<String> {
        return methods.keys.toSet()
    }
}
