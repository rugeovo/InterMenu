package github.rugeovo.intermenu.menu.placeholder

/**
 * 占位符方法接口
 *
 * 用于实现可扩展的占位符方法系统
 * 格式: {method:arguments}
 *
 * 示例:
 * - {node:icons.a.display.material} - 从配置获取值
 * - {calc:1+1} - 计算表达式(未来扩展)
 * - {format:text:upper} - 格式化字符串(未来扩展)
 */
fun interface PlaceholderMethod {
    /**
     * 执行占位符方法
     *
     * @param args 方法参数(冒号后面的部分)
     * @return 替换后的字符串,如果无法处理返回 null
     */
    fun execute(args: String): String?
}
