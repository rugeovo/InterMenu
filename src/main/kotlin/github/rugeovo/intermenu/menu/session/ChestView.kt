package github.rugeovo.intermenu.menu.session

import github.rugeovo.intermenu.javascript.JSHelper
import github.rugeovo.intermenu.menu.ChestMenu
import github.rugeovo.intermenu.menu.CustomMenuHolder
import github.rugeovo.intermenu.menu.placeholder.PlaceholderContext
import github.rugeovo.intermenu.platform.replacePlaceholder
import github.rugeovo.intermenu.platform.topInventory
import org.bukkit.event.inventory.InventoryClickEvent
import org.bukkit.event.inventory.InventoryCloseEvent
import org.bukkit.inventory.Inventory
import taboolib.module.chat.colored
import taboolib.module.ui.ClickType
import taboolib.module.ui.buildMenu
import taboolib.module.ui.type.Chest

/** 封装 TabooLib 箱子窗口。更新标题后需要重新取得 Bukkit 实际展示的库存。 */
internal class ChestView(private val session: ChestMenu) {
    private val player get() = session.player
    var inventory: Inventory? = null
        private set
    var helper: JSHelper? = null
        private set

    fun build(handleClick: (InventoryClickEvent) -> Unit, handleClose: (InventoryCloseEvent) -> Unit) {
        val title = session.scripts.scoped(null) {
            PlaceholderContext.display(session.menu.title) { it.replacePlaceholder(player) }.colored()
        }
        inventory = buildMenu<Chest>(title) {
            handLocked(false)
            helper = JSHelper(this, session)
            holder { CustomMenuHolder(it, session) }
            map(*session.menu.layout.toTypedArray())
            onClick { event ->
                if (event.clickType == ClickType.CLICK) WindowTransitions.event { handleClick(event.clickEvent()) }
                else event.isCancelled = true
            }
            onClose { event -> WindowTransitions.event(close = true) { handleClose(event) } }
        }
    }

    fun show(): Boolean {
        val target = inventory ?: return false
        return player.openInventory(target) != null && owns(player.topInventory())
    }

    fun detach() {
        inventory = null
    }

    fun discard() {
        detach()
        helper = null
    }

    private fun owns(target: Inventory) = (target.holder as? CustomMenuHolder)?.chestMenu === session

    fun updateTitle(chest: Chest, title: String) {
        val current = inventory ?: return
        val contents = current.contents
        chest.updateTitle(title)
        val next = player.topInventory()
        if (owns(next)) {
            inventory = next
            next.contents = contents
        }
    }
}
