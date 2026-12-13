package github.rugeovo.intermenu.item

import github.rugeovo.intermenu.menu.placeholder.PlaceholderContext

internal fun resolveDisplay(config: Map<String, Any?>, literal: (String) -> String = { it }): Map<String, Any?> =
    config.mapValues { resolve(it.value, literal) }

private fun resolve(value: Any?, literal: (String) -> String): Any? = when (value) {
    is String -> PlaceholderContext.display(value, literal)
    is Map<*, *> -> value.mapValues { resolve(it.value, literal) }
    is List<*> -> value.map { resolve(it, literal) }
    else -> value
}
