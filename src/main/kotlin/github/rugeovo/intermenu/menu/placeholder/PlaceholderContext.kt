package github.rugeovo.intermenu.menu.placeholder

import org.bukkit.entity.Player
import taboolib.module.configuration.Configuration

/**
 * 占位符上下文管理器
 *
 * 使用 ThreadLocal 存储当前菜单的占位符上下文
 * 支持在配置解析和物品创建时访问动态占位符
 *
 * 支持的占位符格式:
 * 1. 简单占位符: @key@ (如 @icon@)
 * 2. 方法占位符: {method:args} (如 {node:icons.@icon@.display.material})
 *
 * 替换顺序:
 * 1. 先替换简单占位符 @key@
 * 2. 再替换方法占位符 {method:args}
 */
object PlaceholderContext {

    private val context = ThreadLocal<Context>()

    /**
     * 占位符上下文数据
     *
     * @property placeholders 简单占位符映射
     * @property config 菜单配置对象(用于 node 方法)
     * @property player 当前玩家(用于 kether 方法)
     */
    data class Context(
        val placeholders: Map<String, String>,
        val config: Configuration?,
        val player: Player? = null,
        val menuInstance: Any? = null
    )

    /**
     * 设置占位符上下文
     */
    fun set(placeholders: Map<String, String>, config: Configuration? = null, player: Player? = null, menuInstance: Any? = null) {
        context.set(Context(placeholders, config, player, menuInstance))
    }

    /**
     * 获取占位符映射
     */
    fun getPlaceholders(): Map<String, String> {
        return context.get()?.placeholders ?: emptyMap()
    }

    /**
     * 获取配置对象
     */
    fun getConfig(): Configuration? {
        return context.get()?.config
    }

    /**
     * 获取当前玩家
     */
    fun getPlayer(): Player? {
        return context.get()?.player
    }

    /**
     * 获取菜单实例（ChestMenu），以 Any? 存储避免循环依赖
     */
    fun getMenuInstance(): Any? {
        return context.get()?.menuInstance
    }

    /**
     * 清除占位符上下文
     */
    fun clear() {
        context.remove()
    }

    /**
     * 在指定上下文中执行代码块
     */
    fun <T> with(placeholders: Map<String, String>, config: Configuration? = null, player: Player? = null, menuInstance: Any? = null, block: () -> T): T {
        val previous = context.get()
        set(placeholders, config, player, menuInstance)
        return try {
            block()
        } finally {
            if (previous == null) clear() else context.set(previous)
        }
    }

    /**
     * 替换字符串中的占位符
     *
     * 支持两种格式:
     * 1. 简单占位符: @key@ → value
     * 2. 方法占位符: {method:args} → method.execute(args)
     *
     * 替换顺序:
     * 1. 先替换简单占位符(因为方法参数中可能包含简单占位符)
     * 2. 再替换方法占位符
     */
    fun replace(text: String): String {
        // 第一步: 替换简单占位符 @key@
        var result = replaceSimplePlaceholders(text)

        // 第二步: 替换方法占位符 {method:args}
        result = replaceMethodPlaceholders(result)

        return result
    }

    /**
     * 替换简单占位符 @key@
     */
    private fun replaceSimplePlaceholders(text: String): String {
        var result = text
        getPlaceholders().forEach { (key, value) ->
            result = result.replace("@$key@", value)
        }
        return result
    }

    /**
     * 替换方法占位符 {method:args}
     *
     * 使用字符级解析代替正则，正确处理 args 中的嵌套大括号
     * （例如 Kether if-else 块使用 { } 作为代码块边界）
     */
    private fun replaceMethodPlaceholders(text: String): String {
        if ('{' !in text) return text
        val result = StringBuilder()
        var i = 0
        while (i < text.length) {
            val placeholder = parseMethodPlaceholder(text, i)
            if (placeholder != null) {
                val (methodName, args, endIndex) = placeholder
                result.append(PlaceholderMethods.execute(methodName, args) ?: "")
                i = endIndex
            } else {
                result.append(text[i])
                i++
            }
        }
        return result.toString()
    }

    /**
     * 从 start 位置尝试解析一个 {method:args} 占位符
     *
     * @return Triple(方法名, 参数, 结束位置（不含）)，解析失败返回 null
     */
    private fun parseMethodPlaceholder(text: String, start: Int): Triple<String, String, Int>? {
        if (start >= text.length || text[start] != '{') return null

        // 解析方法名
        var i = start + 1
        val nameStart = i
        while (i < text.length && (text[i].isLetterOrDigit() || text[i] == '_')) i++
        if (i == nameStart) return null
        val methodName = text.substring(nameStart, i)
        if (!methodName[0].isLetter() && methodName[0] != '_') return null

        // 未注册的名称可能是 JavaScript 对象字面量，必须保留原文。
        if (!PlaceholderMethods.hasMethod(methodName)) return null

        // 期望 ':'
        if (i >= text.length || text[i] != ':') return null
        i++

        // 解析 args，计数嵌套大括号深度
        val argsStart = i
        var depth = 1
        var quote: Char? = null
        while (i < text.length && depth > 0) {
            val char = text[i++]
            if (quote != null) {
                if (char == '\\' && i < text.length) i++
                else if (char == quote) quote = null
            } else {
                when (char) {
                    '"', '\'' -> quote = char
                    '{' -> depth++
                    '}' -> depth--
                }
            }
        }
        if (depth != 0) return null

        // i 现在指向 closing '}' 之后的位置
        val args = text.substring(argsStart, i - 1)
        return Triple(methodName, args, i)
    }
}
