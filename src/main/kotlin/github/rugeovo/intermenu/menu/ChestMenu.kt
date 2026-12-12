package github.rugeovo.intermenu.menu

import github.rugeovo.intermenu.config.Config
import github.rugeovo.intermenu.javascript.JSHelper
import github.rugeovo.intermenu.menu.data.Menu
import github.rugeovo.intermenu.menu.placeholder.PlaceholderContext
import org.bukkit.entity.Player
import org.bukkit.event.inventory.ClickType as BukkitClickType
import org.bukkit.event.inventory.InventoryAction
import org.bukkit.event.inventory.InventoryClickEvent
import org.bukkit.event.inventory.InventoryCloseEvent
import org.bukkit.inventory.Inventory
import taboolib.common.platform.function.submit
import taboolib.common.platform.service.PlatformExecutor
import taboolib.module.chat.colored
import taboolib.module.ui.ClickType
import taboolib.module.ui.buildMenu
import taboolib.module.ui.type.Chest
import github.rugeovo.intermenu.kether.replacePlaceholder
import java.util.concurrent.CompletableFuture
import java.util.concurrent.ConcurrentHashMap

/** 每次打开创建独立会话。定义可共享，变量、槽位状态、冷却和任务仅属于该玩家。 */
class ChestMenu(val player: Player, val menu: Menu) {
    val vars = ConcurrentHashMap<String, Any>()
    var inventory: Inventory? = null
        private set

    internal val scripts = MenuScripts(this)
    private var helper: JSHelper? = null
    private val renderer = IconRenderer(this, scripts)
    private val cooldowns = ClickCooldowns()
    private val shiftClicks = ShiftClickSequence()
    private var task: PlatformExecutor.PlatformTask? = null
    private var awaitingInput = false
    private var started = false

    internal fun jsHelper(): JSHelper? = helper

    internal fun setVariable(key: String, value: Any?) {
        if (value == null) vars.remove(key) else vars[key] = value
    }

    fun openChestMenu(initialVars: Map<String, Any?> = emptyMap()) {
        onServerThread {
            if (!MenuSessions.running || !player.isOnline) return@onServerThread
            if (started) ChestMenu(player, menu).openChestMenu(initialVars) else beginOpen(initialVars)
        }.exceptionally { scripts.report("open", it) }
    }

    private fun beginOpen(initialVars: Map<String, Any?>) {
        started = true
        val previous = player.topInventory()
        val registered = MenuConfig[menu.menuId] === menu
        fun canOpen() = MenuSessions.pending(this) && player.isOnline && player.topInventory() == previous &&
            (!registered || MenuConfig[menu.menuId] === menu)

        initialVars.forEach(::setVariable)
        MenuSessions.begin(this)
        // open → 初次渲染 → post_open → 展示。延时脚本不能阻塞主线程。
        onServerThread {
            inventory = buildInventory()
        }.thenCompose {
            scripts.run("open", menu.events.open)
        }.thenComposeAsync({
            if (!canOpen()) return@thenComposeAsync CompletableFuture.completedFuture(null)
            refresh()
            scripts.run("post_open", menu.events.postOpen)
        }, serverThread).whenCompleteAsync({ _, error ->
            try {
                if (error == null && canOpen()) showInventory() else discard()
            } finally {
                MenuSessions.finish(this)
            }
        }, serverThread).exceptionally {
            scripts.report("open", it)
            null
        }
    }

    private fun showInventory() {
        val target = inventory ?: return
        if (player.openInventory(target) == null || (player.topInventory().holder as? CustomMenuHolder)?.chestMenu !== this) {
            discard()
            return
        }
        startTask()
    }

    private fun discard() {
        inventory = null
        helper = null
        vars.clear()
    }

    private fun buildInventory(): Inventory {
        val title = scripts.scoped(null) {
            PlaceholderContext.replace(menu.title.replacePlaceholder(player)).colored()
        }
        return buildMenu<Chest>(title) {
            helper = JSHelper(this, this@ChestMenu)
            holder { CustomMenuHolder(it, this@ChestMenu) }
            map(*menu.layout.toTypedArray())
            onClick { event ->
                if (event.clickType != ClickType.CLICK) {
                    event.isCancelled = true
                    return@onClick
                }
                handleClick(event.clickEvent())
            }
            onClose { close(it) }
        }
    }

    private fun handleClick(event: InventoryClickEvent) {
        val key = menu.definition.keyAt(event.rawSlot)
        val icon = key?.let { menu.icons[it] }
        val quickMove = icon != null && event.click == BukkitClickType.SHIFT_LEFT &&
            event.action == InventoryAction.MOVE_TO_OTHER_INVENTORY
        if (shiftClicks.isRepeat(if (quickMove) event.rawSlot else null, Config.shiftRepeatGapMillis)) {
            event.isCancelled = true
            return
        }
        scripts.run("click", menu.events.click, click = event)
        if (key == null || icon == null) return
        // 未配置图标的槽位可用作输入格（回收、合成等），仅锁定已配置的图标。
        event.isCancelled = true
        if (inventory == null) return
        val actions = renderer.stateAt(event.rawSlot)?.actions ?: return
        val type = event.click.name.lowercase()
        if ("all" !in actions && type !in actions) return
        val remaining = cooldowns.tryClick(key, icon.cooldownMillis)
        if (remaining != null) {
            scripts.run("cooldown", Config.cooldownScript, key, event, remaining = remaining)
            return
        }
        scripts.run("icons.$key.all", actions["all"], key, event)
        scripts.run("icons.$key.$type", actions[type], key, event)
    }

    private fun close(event: InventoryCloseEvent) {
        task?.cancel()
        task = null
        if (!awaitingInput) {
            scripts.run("close", menu.events.close, close = event).whenComplete { _, _ -> vars.clear() }
        }
        inventory = null
    }

    internal fun openAnvilInput(varName: String, defaultText: String): CompletableFuture<Unit> {
        return onServerThread {
            if (inventory == null || awaitingInput) return@onServerThread CompletableFuture.completedFuture(Unit)
            awaitingInput = true
            try {
                requestAnvilInput(player, defaultText).thenApply { text ->
                    if (text != null) setVariable(varName, text)
                }
            } finally {
                // Bukkit 同步触发原箱子的关闭回调。
                awaitingInput = false
            }
        }.thenCompose { it }
    }

    internal fun updateTitle(chest: Chest, title: String) {
        val current = inventory ?: return
        val contents = current.contents
        chest.updateTitle(title)
        val next = player.topInventory()
        if ((next.holder as? CustomMenuHolder)?.chestMenu === this) {
            inventory = next
            next.contents = contents
        }
    }

    fun update() = renderer.renderAll(refresh = false)
    fun update(iconID: String) { iconID.firstOrNull()?.let { renderer.render(it, refresh = false) } }
    fun update(slot: Int) = renderer.renderSlot(slot, refresh = false)

    fun refresh() = renderer.renderAll(refresh = true)
    fun refresh(iconID: String) { iconID.firstOrNull()?.let { renderer.render(it, refresh = true) } }
    fun refresh(slot: Int) = renderer.renderSlot(slot, refresh = true)

    private fun startTask() {
        if (!menu.task.isValid) return
        var previous: CompletableFuture<*>? = null
        task = submit(period = menu.task.period) {
            if (!player.isOnline || inventory == null || !MenuSessions.running) {
                cancel()
            } else if (previous?.isDone != false) {
                previous = scripts.run("task", menu.task.script)
            }
        }
    }
}
