package github.rugeovo.intermenu.menu.parser

import github.rugeovo.intermenu.menu.data.Icon
import github.rugeovo.intermenu.menu.data.IconState
import github.rugeovo.intermenu.menu.data.SubIcon

internal fun parseIcons(section: Map<String, Any?>): Map<Char, Icon> =
    section.map { (name, value) ->
        val key = name.singleOrNull() ?: error("icons.$name must be a single character")
        key to icon(key, value.asSection("icons.$name"))
    }.toMap()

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
    val lock = section["prevent-reentry"] ?: true
    require(lock is Boolean) { "$path.prevent-reentry must be a boolean" }
    return Icon(key, state(section, path), variants, (seconds * 1000).toLong(), lock, section.script("click-condition"))
}

private fun state(section: Map<String, Any?>, path: String): IconState {
    val display = section["display"].asSection("$path.display")
    val actions = section.section("actions").map { (key, value) ->
        require(key.lowercase() in clickTypes) { "$path.actions.$key is not a supported click type" }
        require(value is String && value.isNotBlank()) { "$path.actions.$key must be a script" }
        key.lowercase() to value
    }.toMap()
    return IconState(display, actions, section.script("click-condition"))
}

private val clickTypes = setOf(
    "all", "left", "right", "shift_left", "shift_right", "middle", "number_key", "double_click",
    "drop", "control_drop", "swap_offhand", "creative", "window_border_left", "window_border_right", "unknown"
)
