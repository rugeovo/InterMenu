package github.rugeovo.intermenu.menu

import github.rugeovo.intermenu.api.OpenResult
import github.rugeovo.intermenu.integration.MenuEvents
import github.rugeovo.intermenu.integration.SessionHandle
import github.rugeovo.intermenu.javascript.JSHelper
import github.rugeovo.intermenu.menu.click.MenuClickHandler
import github.rugeovo.intermenu.menu.data.Menu
import github.rugeovo.intermenu.menu.input.MenuInput
import github.rugeovo.intermenu.menu.render.IconRenderer
import github.rugeovo.intermenu.menu.script.MenuScripts
import github.rugeovo.intermenu.menu.session.ChestView
import github.rugeovo.intermenu.menu.session.MenuOpening
import github.rugeovo.intermenu.menu.session.MenuSessions
import github.rugeovo.intermenu.menu.session.MenuTask
import github.rugeovo.intermenu.menu.session.WindowTransitions
import github.rugeovo.intermenu.platform.onServerThread
import org.bukkit.entity.Player
import org.bukkit.event.inventory.InventoryCloseEvent
import org.bukkit.inventory.Inventory
import taboolib.module.ui.type.Chest
import java.util.concurrent.CompletableFuture
import java.util.concurrent.ConcurrentHashMap

/** 每次打开创建独立会话。定义可共享，变量、槽位状态、冷却和任务仅属于该玩家。 */
class ChestMenu(val player: Player, val menu: Menu) {
    val vars = ConcurrentHashMap<String, Any>()
    val inventory: Inventory? get() = view.inventory

    internal val scripts = MenuScripts(this)
    internal val handle by lazy(LazyThreadSafetyMode.NONE) { SessionHandle(this) }
    private val view = ChestView(this)
    private val renderer = IconRenderer(this, scripts)
    private val clicks = MenuClickHandler(this, renderer)
    private val task = MenuTask(this)
    private val input = MenuInput(this)
    private var started = false
    private var closed = false

    internal fun requestClose() = WindowTransitions.dispatch {
        if (handle.isActive) player.closeInventory()
    }

    internal fun jsHelper(): JSHelper? = view.helper

    internal fun setVariable(key: String, value: Any?) {
        if (value == null) vars.remove(key) else vars[key] = value
    }

    fun openChestMenu(initialVars: Map<String, Any?> = emptyMap()) {
        onServerThread { openForResult(initialVars) }.exceptionally {
            scripts.report("open", it)
            null
        }
    }

    internal fun openForResult(initialVars: Map<String, Any?>): CompletableFuture<OpenResult> {
        if (!MenuSessions.running) return CompletableFuture.completedFuture(OpenResult.rejected(OpenResult.Status.DISABLED))
        if (!player.isOnline) return CompletableFuture.completedFuture(OpenResult.rejected(OpenResult.Status.PLAYER_OFFLINE))
        if (started) return ChestMenu(player, menu).openForResult(initialVars)
        started = true
        initialVars.forEach(::setVariable)
        return MenuOpening(this).start()
    }

    internal fun prepareView() = view.build(clicks::handle, ::close)

    internal fun showView(): Boolean {
        if (!view.show()) return false
        task.start()
        return true
    }

    internal fun discardView() {
        closed = true
        task.stop()
        view.discard()
        scripts.cancel()
        vars.clear()
    }

    private fun close(event: InventoryCloseEvent) {
        if (closed) return
        closed = true
        task.stop()
        val notification = MenuEvents.captureClose(this, input.switching)
        try {
            scripts.cancel(input.continuation)
            if (!input.switching) scripts.run("close", menu.events.close, close = event)
        } finally {
            // 返回辅助方法先取走再发还，同一输入槽只会归还一次。
            try {
                github.rugeovo.intermenu.javascript.CloseEventJS(event).returnRemaining(menu.definition.inputSlots)
            } finally {
                view.discard()
                if (!input.switching) {
                    scripts.cancel()
                    vars.clear()
                }
                MenuEvents.closed(notification)
            }
        }
    }

    internal fun openAnvilInput(varName: String, defaultText: String, caller: taboolib.module.kether.ScriptContext) =
        input.request(varName, defaultText, caller)

    internal fun updateTitle(chest: Chest, title: String) = WindowTransitions.dispatch {
        if (handle.isActive) view.updateTitle(chest, title)
    }

    fun update() = renderer.renderAll(refresh = false)
    fun update(iconID: String) { iconID.firstOrNull()?.let { renderer.render(it, refresh = false) } }
    fun update(slot: Int) = renderer.renderSlot(slot, refresh = false)

    fun refresh() = renderer.renderAll(refresh = true)
    fun refresh(iconID: String) { iconID.firstOrNull()?.let { renderer.render(it, refresh = true) } }
    fun refresh(slot: Int) = renderer.renderSlot(slot, refresh = true)
}
