package github.rugeovo.intermenu.menu.parser

import github.rugeovo.intermenu.menu.data.Events
import github.rugeovo.intermenu.menu.data.MenuDefinition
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

        val icons = parseIcons(root.section("icons"))
        val interaction = root.section("interaction")
        val inputs = interaction.list("input-slots").map { raw ->
            val key = raw?.toString()?.singleOrNull()
            require(key != null && !key.isWhitespace() && layout.any { key in it } && key !in icons) {
                "interaction.input-slots: '$raw' must be a non-icon character in layout"
            }
            key
        }.toSet()
        val mode = interaction["mode"] ?: if (inputs.isEmpty()) "locked" else "input"
        require((mode == "locked" && inputs.isEmpty()) || (mode == "input" && inputs.isNotEmpty())) {
            "interaction.mode must be locked or input with input-slots"
        }
        val policy = root["on-reload"]?.toString() ?: "keep"
        val reload = MenuDefinition.Reload.entries.firstOrNull { it.name.equals(policy, true) }
            ?: error("on-reload must be keep, close or reopen")
        val permission = root["permission"]
        require(permission == null || permission is String && permission.isNotBlank() && permission.none { it.isWhitespace() }) {
            "permission must be a non-empty permission node"
        }
        val events = root.section("events")
        val unknown = events.keys - setOf("open", "post_open", "close", "click")
        require(unknown.isEmpty()) { "events.${unknown.first()} is not a supported event" }
        val bindings = root.section("bindings")
        val tag = bindings["require-tag"] ?: false
        require(tag is Boolean) { "bindings.require-tag must be a boolean" }
        return MenuDefinition(
            title = root["title"]?.toString().orEmpty(),
            layout = layout,
            icons = icons,
            events = Events(events.script("open"), events.script("post_open"), events.script("close"), events.script("click")),
            task = task(root.section("task")),
            commands = parseCommands(bindings),
            itemDisplays = parseItemDisplays(bindings),
            permission = permission,
            inputKeys = inputs,
            reload = reload,
            tagBindings = tag
        )
    }

    private fun task(section: Map<String, Any?>): Task {
        val requested = section["period"]?.let {
            it.toString().toLongOrNull() ?: error("task.period must be an integer")
        } ?: 0L
        val period = if (requested > 0) requested.coerceAtLeast(minPeriod) else 0L
        if (period > requested && requested > 0) onPeriodAdjusted(requested, period)
        return Task(period, section.script("script").orEmpty())
    }
}
