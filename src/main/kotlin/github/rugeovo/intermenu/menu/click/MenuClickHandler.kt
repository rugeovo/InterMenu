package github.rugeovo.intermenu.menu.click

import github.rugeovo.intermenu.config.Config
import github.rugeovo.intermenu.integration.MenuEvents
import github.rugeovo.intermenu.menu.ChestMenu
import github.rugeovo.intermenu.menu.render.IconRenderer
import github.rugeovo.intermenu.platform.serverThread
import org.bukkit.event.inventory.ClickType
import org.bukkit.event.inventory.InventoryAction
import org.bukkit.event.inventory.InventoryClickEvent

/** 每个窗口独立处理连续 Shift 请求、图标冷却和动作分发。 */
internal class MenuClickHandler(private val session: ChestMenu, private val renderer: IconRenderer) {
    private val cooldowns = ClickCooldowns()
    private val shiftClicks = ShiftClickSequence()

    private val running = java.util.concurrent.ConcurrentHashMap.newKeySet<Char>()

    fun handle(event: InventoryClickEvent) {
        val menu = session.menu
        val definition = menu.definition
        val slot = event.rawSlot
        val top = event.view.topInventory
        if (!session.handle.isActive || top != session.inventory ||
            definition.permission?.let { !session.player.hasPermission(it) } == true) {
            event.isCancelled = true
            return
        }
        val decision = InventoryPolicy.decide(slot, top.size, definition.inputSlots, event.action.name)
        when (decision) {
            InventoryPolicy.Decision.LOCAL -> return
            InventoryPolicy.Decision.BLOCK -> { event.isCancelled = true; return }
            InventoryPolicy.Decision.INPUT -> {
                if (!MenuEvents.allowClick(session, event, null)) event.isCancelled = true
                else session.scripts.run("click", menu.events.click, click = event)
                return
            }
            InventoryPolicy.Decision.BUTTON -> event.isCancelled = true
        }
        try {
            dispatch(event)
        } finally {
            // 旧脚本持有原始事件，不能让它解锁展示格。
            event.isCancelled = true
        }
    }

    private fun dispatch(event: InventoryClickEvent) {
        val menu = session.menu
        val scripts = session.scripts
        val slot = event.rawSlot
        val key = menu.definition.keyAt(slot)
        val icon = key?.let(menu.icons::get)
        val quickMove = icon != null && event.click == ClickType.SHIFT_LEFT &&
            event.action == InventoryAction.MOVE_TO_OTHER_INVENTORY
        if (shiftClicks.isRepeat(if (quickMove) slot else null, Config.shiftRepeatGapMillis)) return
        if (icon == null) {
            if (MenuEvents.allowClick(session, event, null)) scripts.run("click", menu.events.click, click = event)
            return
        }
        val state = renderer.stateAt(slot) ?: return
        if (icon.preventReentry && key in running) return
        if (!renderer.canClick(icon, state)) return
        val remaining = cooldowns.tryClick(key, icon.cooldownMillis)
        if (remaining != null) {
            scripts.run("cooldown", Config.cooldownScript, key, event, remaining = remaining)
            return
        }
        if (!MenuEvents.allowClick(session, event, key)) return
        if (icon.preventReentry && !running.add(key)) return
        val type = event.click.name.lowercase()
        fun action(name: String) = if (session.handle.isActive && renderer.stateAt(slot) === state) {
            scripts.run("icons.$key.$name", state.actions[name], key, event)
        } else java.util.concurrent.CompletableFuture.completedFuture<Any?>(null)
        scripts.run("click", menu.events.click, click = event)
            .thenComposeAsync({ action("all") }, serverThread)
            .thenComposeAsync({ action(type) }, serverThread)
            .whenComplete { _, _ -> if (icon.preventReentry) running.remove(key) }
    }
}
