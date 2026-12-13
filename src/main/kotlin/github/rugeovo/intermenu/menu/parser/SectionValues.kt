package github.rugeovo.intermenu.menu.parser

internal fun Map<*, *>.script(key: String): String? {
    val raw = this[key] ?: return null
    require(raw is String && raw.isNotBlank()) { "$key must be a non-empty script" }
    return raw
}

internal fun Map<*, *>.list(key: String): List<*> {
    val value = this[key] ?: return emptyList<Any>()
    return value as? List<*> ?: listOf(value)
}

internal fun Map<*, *>.section(key: String) = this[key]?.asSection(key).orEmpty()

internal fun Any?.asSection(path: String): Map<String, Any?> {
    require(this is Map<*, *>) { "$path must be a configuration section" }
    return entries.associate { (key, value) -> key.toString() to value }
}
