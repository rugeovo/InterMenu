package github.rugeovo.intermenu.menu

import github.rugeovo.intermenu.menu.data.Events
import github.rugeovo.intermenu.menu.data.Icon
import github.rugeovo.intermenu.menu.data.IconState
import github.rugeovo.intermenu.menu.data.MenuDefinition
import github.rugeovo.intermenu.menu.data.SubIcon
import github.rugeovo.intermenu.menu.data.Task

/** 将 YAML 数据转换为可复用的定义。加载失败时由仓库决定保留哪一个版本。 */
internal class MenuParser(
    private val minPeriod: Long,
    private val onPeriodAdjusted: (Long, Long) -> Unit = { _, _ -> }
) {
    fun parse(root: Map<*, *>): MenuDefinition {
        val layout = root.list("layout").mapIndexed { index, line ->
            require(line is String || line is Number) { "layout[$index] must be a row of characters" }
            line.toString()
        }
        require(layout.size in 1..6) { "layout must contain 1 to 6 rows" }
        layout.forEachIndexed { row, line ->
            require(line.length <= 9) { "layout[$row] exceeds 9 columns" }
        }

        val icons = root.section("icons").map { (name, value) ->
            val key = name.singleOrNull() ?: error("icons.$name must be a single character")
            key to icon(key, value.asSection("icons.$name"))
        }.toMap()
        val events = root.section("events")
        val bindings = root.section("bindings")
        val commands = bindings.list("commands").map {
            require(it is String) { "bindings.commands must contain command names" }
            val name = it.trim().removePrefix("/").lowercase()
            require(name.isNotBlank() && name.none { char -> char.isWhitespace() || char == '/' || char == ':' } &&
                name != "im" && name != "intermenu") {
                "Invalid or reserved bindings.commands entry '$it'"
            }
            name
        }.distinct()
        val items = bindings.list("items").mapIndexed { index, item ->
            val path = "bindings.items[$index]"
            item.asSection(path)["display"].asSection("$path.display")
        }
        return MenuDefinition(
            title = root["title"]?.toString().orEmpty(),
            layout = layout,
            icons = icons,
            events = Events(events.script("open"), events.script("post_open"), events.script("close"), events.script("click")),
            task = task(root.section("task")),
            commands = commands,
            itemDisplays = items
        )
    }

    private fun icon(key: Char, section: Map<String, Any?>): Icon {
        val path = "icons.$key"
        val seconds = section["cooldown"]?.let { it.toString().toDoubleOrNull() ?: Double.NaN } ?: 0.0
        require(seconds.isFinite() && seconds >= 0) { "$path.cooldown must be a non-negative number" }
        val variants = section.section("icons").map { (name, value) ->
            val childPath = "$path.icons.$name"
            val priority = name.toIntOrNull() ?: error("$childPath must have an integer priority")
            val child = value.asSection(childPath)
            val condition = child.script("condition") ?: error("$childPath.condition is required")
            SubIcon(priority, condition, state(child, childPath))
        }.sortedByDescending { it.priority }
        return Icon(key, state(section, path), variants, (seconds * 1000).toLong())
    }

    private fun state(section: Map<String, Any?>, path: String): IconState {
        val display = section["display"].asSection("$path.display")
        val actions = section.section("actions").mapNotNull { (key, value) ->
            value?.let { key.lowercase() to it.toString() }
        }.toMap()
        return IconState(display, actions)
    }

    private fun task(section: Map<String, Any?>): Task {
        val requested = section["period"]?.let {
            it.toString().toLongOrNull() ?: error("task.period must be an integer")
        } ?: 0L
        val period = if (requested > 0) requested.coerceAtLeast(minPeriod) else 0L
        if (period > requested && requested > 0) onPeriodAdjusted(requested, period)
        return Task(period, section.script("script").orEmpty())
    }

    private fun Map<*, *>.script(key: String) = this[key]?.toString()?.takeIf(String::isNotBlank)

    private fun Map<*, *>.list(key: String): List<*> {
        val value = this[key] ?: return emptyList<Any>()
        return value as? List<*> ?: listOf(value)
    }

    private fun Map<*, *>.section(key: String) = this[key]?.asSection(key).orEmpty()

    private fun Any?.asSection(path: String): Map<String, Any?> {
        require(this is Map<*, *>) { "$path must be a configuration section" }
        return entries.associate { (key, value) -> key.toString() to value }
    }
}
