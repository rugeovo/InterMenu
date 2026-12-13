package github.rugeovo.intermenu.menu.render

import github.rugeovo.intermenu.menu.session.MenuTimings
import github.rugeovo.intermenu.config.Config
import github.rugeovo.intermenu.item.MenuItemFactory
import github.rugeovo.intermenu.menu.ChestMenu
import github.rugeovo.intermenu.menu.data.Icon
import github.rugeovo.intermenu.menu.data.IconState
import github.rugeovo.intermenu.menu.placeholder.PlaceholderContext
import github.rugeovo.intermenu.menu.script.MenuScripts
import github.rugeovo.intermenu.menu.script.immediateValue
import org.bukkit.Material
import org.bukkit.inventory.ItemStack

/** 刷新单个槽位时不得改变其他同字符槽位的点击行为，例如分页菜单的空白格。 */
internal class IconRenderer(private val session: ChestMenu, private val scripts: MenuScripts) {
    private val definition = session.menu.definition
    private val states = SlotStates()
    private val rendering = mutableSetOf<Char>()

    fun stateAt(slot: Int): IconState? = states[slot]

    fun renderAll(refresh: Boolean) {
        definition.icons.keys.forEach { render(it, refresh) }
    }

    fun renderSlot(slot: Int, refresh: Boolean) {
        val key = definition.keyAt(slot) ?: return
        render(key, refresh, listOf(slot))
    }

    fun render(key: Char, refresh: Boolean, slots: List<Int> = definition.slotsByKey[key].orEmpty()) {
        val inventory = session.inventory ?: return
        val icon = definition.icons[key] ?: return
        if (slots.isEmpty() || !rendering.add(key)) return
        val start = System.nanoTime()
        try {
            scripts.scoped(key) {
                val selected = if (refresh) resolve(icon) else null
                val fallback = Material.getMaterial(Config.menuDefaultMaterial.uppercase()) ?: Material.STONE
                states.draw(slots, selected, { state ->
                    MenuItemFactory.createMenuItem(session.player, fallback, state.display)
                }, inventory::setItem)
            }
        } catch (error: Exception) {
            states.forget(slots)
            scripts.report("icons.$key.display", error)
            slots.forEach { inventory.setItem(it, ItemStack(Material.BARRIER)) }
        } finally {
            rendering.remove(key)
            MenuTimings.record(MenuTimings.Operation.RENDER, start)
        }
    }

    fun canClick(icon: Icon, state: IconState) = scripts.scoped(icon.key) {
        listOfNotNull(icon.clickCondition, state.clickCondition).distinct().all { matches(icon, it) }
    }

    private fun resolve(icon: Icon): IconState = icon.resolve { matches(icon, it) }

    private fun matches(icon: Icon, condition: String): Boolean = try {
        val result = scripts.evaluate(PlaceholderContext.script(condition)).immediateValue()
        result == true || result == "true"
    } catch (error: Exception) {
        scripts.report("icons.${icon.key}.condition", error)
        false
    }
}
