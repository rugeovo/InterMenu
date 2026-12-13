package github.rugeovo.intermenu.menu.click

/** 将原版物品移动权限和图标动作分开。跨库存收集和自动填充不能由落点单独判断。 */
internal object InventoryPolicy {
    enum class Decision { BLOCK, LOCAL, INPUT, BUTTON }

    fun decide(rawSlot: Int, size: Int, inputSlots: Set<Int>, action: String): Decision {
        if (rawSlot < 0 || action == "UNKNOWN" || action == "COLLECT_TO_CURSOR") return Decision.BLOCK
        if (rawSlot >= size) return if (action == "MOVE_TO_OTHER_INVENTORY") Decision.BLOCK else Decision.LOCAL
        if (rawSlot !in inputSlots) return Decision.BUTTON
        return when (action) {
            "PICKUP_ALL", "PICKUP_HALF", "PICKUP_ONE", "PICKUP_SOME",
            "PLACE_ALL", "PLACE_ONE", "PLACE_SOME", "SWAP_WITH_CURSOR", "MOVE_TO_OTHER_INVENTORY",
            "NOTHING" -> Decision.INPUT
            else -> Decision.BLOCK
        }
    }
}
