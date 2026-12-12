package github.rugeovo.intermenu.command

/** /im open <menu> [player] [with <key> <value>]... 的可选部分。 */
internal data class OpenArguments(val target: String?, val variables: Map<String, String>) {
    companion object {
        private val whitespace = Regex("\\s+")

        fun parse(tail: String): OpenArguments? {
            val tokens = tail.trim().split(whitespace).filter(String::isNotEmpty)
            val target = tokens.firstOrNull()?.takeUnless { it.equals("with", ignoreCase = true) }
            var index = if (target == null) 0 else 1
            val vars = linkedMapOf<String, String>()
            while (index < tokens.size) {
                if (!tokens[index].equals("with", ignoreCase = true) || index + 2 >= tokens.size) return null
                vars[tokens[index + 1]] = tokens[index + 2]
                index += 3
            }
            return OpenArguments(target, vars)
        }
    }
}
