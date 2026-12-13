package github.rugeovo.intermenu.menu.placeholder

/** 先展开 @icon@ 等变量，再解析方法。只识别已注册名称，保留 JS 对象字面量。 */
internal object PlaceholderRenderer {
    fun replace(
        text: String,
        variables: Map<String, String>,
        script: Boolean = false,
        literal: (String) -> String = { it }
    ): String {
        var expanded = text
        if ('@' in text) {
            for ((key, value) in variables) expanded = expanded.replace("@$key@", value)
        }
        var start = expanded.indexOf('{')
        if (start == -1) return literal(expanded)

        val result = StringBuilder(expanded.length)
        var copied = 0
        while (start >= 0) {
            val colon = methodSeparator(expanded, start + 1)
            if (colon != -1) {
                val name = expanded.substring(start + 1, colon)
                if (PlaceholderMethods.hasMethod(name)) {
                    val end = closingBrace(expanded, colon + 1)
                    if (end != -1) {
                        // 仅配置自身的 node 可以生成脚本片段。外部方法和动态求值不能拼入源码。
                        require(!script || name == "node") { "Use variables instead of {$name:...} in script source" }
                        result.append(literal(expanded.substring(copied, start)))
                        val args = expanded.substring(colon + 1, end)
                        result.append(PlaceholderMethods.execute(name, args).orEmpty())
                        copied = end + 1
                        start = end
                    }
                }
            }
            start = expanded.indexOf('{', start + 1)
        }
        return if (copied == 0) literal(expanded) else result.append(literal(expanded.substring(copied))).toString()
    }

    private fun methodSeparator(text: String, start: Int): Int {
        if (start >= text.length || (!text[start].isLetter() && text[start] != '_')) return -1
        var i = start + 1
        while (i < text.length && (text[i].isLetterOrDigit() || text[i] == '_')) i++
        return if (text.getOrNull(i) == ':') i else -1
    }

    /** Kether 代码块允许嵌套，字符串中的转义引号和大括号不参与配对。 */
    private fun closingBrace(text: String, start: Int): Int {
        var i = start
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
        return if (depth == 0) i - 1 else -1
    }
}
