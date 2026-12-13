package github.rugeovo.intermenu.menu.render

import github.rugeovo.intermenu.menu.data.IconState

/** 刷新时同时提交显示和动作，更新时保留每个槽位自己已选中的状态。 */
internal class SlotStates {
    private val states = mutableMapOf<Int, IconState>()

    operator fun get(slot: Int): IconState? = states[slot]

    fun forget(slots: List<Int>) {
        slots.forEach(states::remove)
    }

    fun <T> draw(
        slots: List<Int>,
        selected: IconState?,
        build: (IconState) -> T,
        write: (Int, T) -> Unit
    ) {
        for ((state, targets) in slots.groupBy { selected ?: states[it] }) {
            if (state == null) continue
            val item = build(state)
            for (slot in targets) {
                write(slot, item)
                states[slot] = state
            }
        }
    }
}
