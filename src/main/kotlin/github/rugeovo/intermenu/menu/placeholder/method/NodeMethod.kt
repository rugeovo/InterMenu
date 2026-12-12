package github.rugeovo.intermenu.menu.placeholder.method

import github.rugeovo.intermenu.menu.placeholder.PlaceholderContext
import github.rugeovo.intermenu.menu.placeholder.PlaceholderMethod

/**
 * Node 占位符方法
 *
 * 从配置中获取指定路径的值
 *
 * 用法: {node:path.to.value}
 * 示例: {node:icons.@icon@.display.material}
 *
 * 支持的路径格式:
 * - 点号分隔: icons.a.display.material
 * - 支持嵌套占位符: icons.@icon@.display.name
 */
object NodeMethod : PlaceholderMethod {

    override fun execute(args: String): String? {
        if (args.isBlank()) return null

        val value = PlaceholderContext.getConfig()?.get(args) ?: return null
        return if (value is List<*>) value.joinToString(", ") else value.toString()
    }
}
