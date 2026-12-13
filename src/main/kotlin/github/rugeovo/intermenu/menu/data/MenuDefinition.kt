package github.rugeovo.intermenu.menu.data

/** 配置解析的结果。这里不创建 Bukkit 物品，也不注册命令。 */
data class MenuDefinition(
    val title: String,
    val layout: List<String>,
    val icons: Map<Char, Icon>,
    val events: Events,
    val task: Task,
    val commands: List<String>,
    val itemDisplays: List<Display>,
    val permission: String? = null,
    val inputKeys: Set<Char> = emptySet(),
    val reload: Reload = Reload.KEEP,
    val tagBindings: Boolean = false
) {
    enum class Reload { KEEP, REOPEN, CLOSE }

    val slotsByKey: Map<Char, List<Int>> = layout.flatMapIndexed { row, line ->
        line.mapIndexed { column, key -> key to (row * 9 + column) }
    }.groupBy({ it.first }, { it.second })

    val inputSlots = inputKeys.flatMap { slotsByKey[it].orEmpty() }.toSet()

    fun keyAt(slot: Int): Char? {
        if (slot < 0) return null
        return layout.getOrNull(slot / 9)?.getOrNull(slot % 9)
    }
}
