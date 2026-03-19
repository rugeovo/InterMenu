package github.rugeovo.intermenu.menu

import github.rugeovo.intermenu.config.AnvilConfig
import github.rugeovo.intermenu.config.Config.menuDefaultMaterial
import github.rugeovo.intermenu.config.Lang.send
import github.rugeovo.intermenu.javascript.CloseEventJS
import github.rugeovo.intermenu.javascript.ConfigurationJS
import github.rugeovo.intermenu.javascript.JSHelper
import github.rugeovo.intermenu.menu.placeholder.PlaceholderContext
import github.rugeovo.intermenu.menu.data.Actions
import github.rugeovo.intermenu.menu.data.Icon
import github.rugeovo.intermenu.menu.data.Menu
import github.rugeovo.intermenu.metrics.ItemsUtility.createMenuItem
import org.bukkit.Material
import org.bukkit.entity.Player
import org.bukkit.event.inventory.ClickType
import org.bukkit.event.inventory.InventoryClickEvent
import org.bukkit.event.inventory.InventoryCloseEvent
import org.bukkit.inventory.Inventory
import taboolib.common.platform.function.adaptCommandSender
import taboolib.common.platform.function.submit
import taboolib.common.platform.service.PlatformExecutor
import taboolib.library.configuration.ConfigurationSection
import taboolib.module.chat.colored
import taboolib.module.kether.KetherShell
import taboolib.module.kether.ScriptOptions
import taboolib.module.ui.buildMenu
import taboolib.module.ui.openMenu
import taboolib.module.ui.type.Anvil
import taboolib.module.ui.type.Chest
import taboolib.platform.compat.replacePlaceholder
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.locks.ReentrantLock

class ChestMenu(val player: Player, val menu: Menu) {

    private var chestBuilder: Chest? = null

    /** 为 openAnvilInput 设置：跳过 onClose 里的 vars.clear() 和 close 脚本 */
    private var suppressVarClear = false
    var inventory: Inventory? = null

    /** 定时任务引用，用于在菜单关闭时取消任务 */
    private var taskId: PlatformExecutor.PlatformTask? = null

    private val iconMap = ConcurrentHashMap<Char, Icon>()
    private val iconStateMap = ConcurrentHashMap<Char, IconState>()

    /** 每个图标的刷新锁，避免并发刷新同一图标 */
    private val iconLocks = ConcurrentHashMap<Char, ReentrantLock>()

    /** 每个图标的上次点击时间戳（毫秒），用于实现点击冷却 */
    private val iconCooldownMap = ConcurrentHashMap<Char, Long>()

    /** 菜单实例级变量存储，在 open / click / close / task 事件间共享数据 */
    val vars = ConcurrentHashMap<String, Any?>()

    /** 构建当前菜单的 JSHelper，供 ActionMenuJS 在 {kether:} 占位符上下文中使用 */
    internal fun jsHelper(): JSHelper? = chestBuilder?.let { JSHelper(it, this) }

    private data class IconState(
        val display: ConfigurationSection,
        val actions: Actions?
    )

    // 打开菜单的方法
    fun openChestMenu(initialVars: Map<String, Any?> = emptyMap()) {
        prepareState()
        vars.putAll(initialVars)
        inventory = buildMenuInventory()
        finalizeAndOpen()
    }

    /**
     * 准备状态：清理旧数据并关闭已有菜单
     */
    private fun prepareState() {
        iconMap.clear()
        iconStateMap.clear()
        iconLocks.clear()
        iconCooldownMap.clear()
        vars.clear()

        inventory?.let {
            player.closeInventory()
            inventory = null
            chestBuilder = null
        }
    }

    /**
     * 构建菜单库存界面
     */
    private fun buildMenuInventory(): Inventory {
        val processedTitle = PlaceholderContext.with(emptyMap(), menu.config, player, this) {
            PlaceholderContext.replace(menu.title.replacePlaceholder(player))
        }.colored()
        return buildMenu<Chest>(processedTitle) {
            chestBuilder = this
            holder { menu -> CustomMenuHolder(menu, this@ChestMenu) }

            setupGlobalClickHandler()
            map(*menu.layout)
            menu.icons.forEach { icon -> setupIcon(icon) }
            attachCloseHandler()
        }
    }

    /**
     * 设置全局点击事件处理器
     */
    private fun Chest.setupGlobalClickHandler() {
        onClick { clickEvent ->
            if (clickEvent.clickType == taboolib.module.ui.ClickType.CLICK){
                val script = menu.events.click ?: return@onClick
                val event = runCatching { clickEvent.clickEvent() }.getOrNull() ?: return@onClick
                executeKether(script, event)
            } else {
                clickEvent.isCancelled = true
            }
        }
    }

    /**
     * 设置单个图标
     *
     * 初始化时设置 AIR 占位符，避免在 inventory 不存在时评估条件
     * 菜单打开后会调用 refresh() 来评估条件并更新为真实物品
     */
    private fun Chest.setupIcon(icon: Icon) {
        iconMap[icon.key] = icon

        // 不在此时评估条件，使用 AIR 占位符
        // iconStateMap 暂不设置，等 refresh() 时再填充
        val airItem = org.bukkit.inventory.ItemStack(Material.AIR)

        set(icon.key, airItem) {
            onClick {
                // 动态获取当前状态的 actions
                val state = iconStateMap[icon.key]
                handleClick(icon.key, state?.actions, clickEvent())
            }
        }
    }

    /**
     * 解析材质类型
     * 若 material 字段为物品库格式（含冒号，如 itemsadder:ns:id），返回占位材质 STONE，
     * 实际物品由 createMenuItem 内部通过 itembase 逻辑处理。
     */
    private fun parseMaterial(display: ConfigurationSection): Material {
        val materialName = display.getString("material") ?: menuDefaultMaterial
        if (materialName.contains(':')) return Material.STONE
        return runCatching { Material.valueOf(materialName.uppercase()) }
            .getOrElse { Material.valueOf(menuDefaultMaterial) }
    }

    /**
     * 设置菜单关闭处理器
     */
    private fun Chest.attachCloseHandler() {
        onClose { event ->
            if (!suppressVarClear) {
                menu.events.close?.let { script -> executeKether(script, closeEvent = event) }
                vars.clear()
            }
            suppressVarClear = false
            stopTask()
            iconLocks.clear()
            iconCooldownMap.clear()
            inventory = null
        }
    }

    /**
     * 完成构建并打开菜单
     */
    private fun finalizeAndOpen() {
        // 等待 open 事件执行完毕，再刷新图标
        // 确保 open 事件中 menu-set 的变量在 {kether:menu-get} 解析时已就绪
        menu.events.open?.let { executeKether(it).join() }

        // 菜单打开之前刷新所有图标，此时 inventory 已存在，可以正确评估条件
        refresh()

        // post_open 在 refresh 之后执行，适合做 per-slot 的动态更新（不会被 refresh 覆盖）
        menu.events.postOpen?.let { executeKether(it).join() }

        startTask()
        inventory?.let { player.openMenu(it) }

    }

    fun update(){
        val chest = chestBuilder ?: return
        val inv = inventory ?: return
        iconStateMap.keys.forEach { iconChar ->
            updateSingleIcon(iconChar, chest, inv)
        }
    }

    /**
     * 更新指定图标的物品显示（使用当前缓存的状态）
     *
     * @param iconID 图标ID（单字符，如 "a", "b"）
     */
    /**
     * 更新指定图标的物品显示（使用当前缓存的状态）
     *
     * @param iconID 图标ID（单字符，如 "a"），null 表示更新所有图标
     */
    fun update(iconID: String) {
        val chest = chestBuilder ?: return
        val inv = inventory ?: return
        updateSingleIcon(iconID[0], chest, inv)
    }

    /**
     * 只更新指定槽位的物品显示（使用当前缓存的状态）
     *
     * 与 update(iconID) 不同，此方法只刷新这一个槽位，不影响同 char 的其他槽位。
     *
     * @param slot 槽位索引
     */
    fun update(slot: Int) {
        val chest = chestBuilder ?: return
        val inv = inventory ?: return
        val iconChar = chest.getSlot(slot)
        val state = iconStateMap[iconChar] ?: return

        PlaceholderContext.with(mapOf("icon" to iconChar.toString()), menu.config, player, this) {
            val material = parseMaterial(state.display)
            val item = createMenuItem(player, material, state.display.toMap())
            inv.setItem(slot, item)
        }
    }

    fun refresh(){
        iconMap.keys.forEach { iconChar ->
            refreshSingleIcon(iconChar)
        }
    }

    /**
     * 重新评估图标条件并更新显示和动作
     *
     * @param iconID 图标ID（单字符，如 "a"），null 表示刷新所有图标
     */
    fun refresh(iconID: String) {
        refreshSingleIcon(iconID[0])
    }

    /**
     * 重新评估图标条件并只更新指定槽位的显示
     *
     * 与 refresh(iconID) 不同，此方法只刷新这一个槽位，不影响同 char 的其他槽位。
     * iconStateMap 仍按 char 粒度更新（条件评估结果是共享的）。
     *
     * @param slot 槽位索引
     */
    fun refresh(slot: Int) {
        val chest = chestBuilder ?: return
        val iconChar = chest.getSlot(slot)
        val lock = iconLocks.computeIfAbsent(iconChar) { ReentrantLock() }

        if (!lock.tryLock()) {
            return
        }

        try {
            val icon = iconMap[iconChar] ?: return
            val (newDisplay, newActions) = resolveIconDisplay(icon)
            iconStateMap[iconChar] = IconState(newDisplay, newActions)
            update(slot)
        } finally {
            lock.unlock()
        }
    }

    private fun updateSingleIcon(iconChar: Char, chest: Chest, inv: Inventory) {
        val state = iconStateMap[iconChar] ?: return

        PlaceholderContext.with(mapOf("icon" to iconChar.toString()), menu.config, player, this) {
            val material = parseMaterial(state.display)
            val item = createMenuItem(player, material, state.display.toMap())

            chest.getSlots(iconChar).forEach { slot ->
                inv.setItem(slot, item)
            }
        }
    }

    private fun refreshSingleIcon(iconChar: Char) {
        // 获取或创建该图标的专属锁
        val lock = iconLocks.computeIfAbsent(iconChar) { ReentrantLock() }

        // 尝试获取锁，如果已被占用则直接返回（避免重复刷新）
        if (!lock.tryLock()) {
            // 已经有线程在刷新这个图标，跳过本次刷新
            return
        }

        try {
            // 双重检查：确保图标仍然存在
            val icon = iconMap[iconChar] ?: return

            // 耗时操作：评估条件
            val (newDisplay, newActions) = resolveIconDisplay(icon)

            // 原子更新状态
            iconStateMap[iconChar] = IconState(newDisplay, newActions)

            // 更新显示
            update(iconChar.toString())
        } finally {
            lock.unlock()
        }
    }

    /**
     * 解析图标显示内容
     * 根据子图标条件确定使用哪个 display 和 actions
     *
     * @return Pair<显示配置, 动作配置>
     */
    private fun resolveIconDisplay(icon: Icon): Pair<ConfigurationSection, Actions?> {
        // 设置占位符上下文(传递配置对象)
        PlaceholderContext.set(mapOf("icon" to icon.key.toString()), menu.config, player, this)

        try {
            // 遍历子图标（已按优先级降序排序）
            for (subIcon in icon.subIcons) {
                // 评估条件
                try {
                    // 替换条件中的占位符
                    val processedCondition = PlaceholderContext.replace(subIcon.condition)

                    val result = KetherShell.eval(
                        processedCondition,
                        options = ScriptOptions(
                            sender = adaptCommandSender(player),
                            context = {
                                set("__chestMenu__", this@ChestMenu)
                                chestBuilder?.let { chest ->
                                    set("menu", JSHelper(chest, this@ChestMenu))
                                }
                            }
                        )
                    ).join() // 同步等待结果

                    // 如果条件满足，使用该子图标
                    if (result == true || (result is String && result == "true")) {
                        return subIcon.display to subIcon.actions
                    }
                } catch (e: Exception) {
                    // 条件评估失败，记录日志并跳过该子图标
                    send(
                        "icon.condition_failed",
                        taboolib.common.platform.function.console(),
                        "condition" to subIcon.condition,
                        "error" to (e.message ?: "Unknown error")
                    )
                    continue
                }
            }

            // 没有满足条件的子图标，使用主图标
            return icon.display to icon.actions
        } finally {
            // 清除占位符上下文
            PlaceholderContext.clear()
        }
    }

    /**
     * 处理点击事件
     *
     * @param iconKey 图标 key
     * @param actions 动作配置
     * @param clickEvent 点击事件
     */
    private fun handleClick(iconKey: Char, actions: Actions?, clickEvent: InventoryClickEvent) {
        if (actions == null) return

        // 检查点击冷却
        val icon = iconMap[iconKey]
        val cooldownMs = ((icon?.cooldown ?: 0.0) * 1000).toLong()
        if (cooldownMs > 0) {
            val now = System.currentTimeMillis()
            val lastClick = iconCooldownMap[iconKey] ?: 0L
            if (now - lastClick < cooldownMs) {
                val remaining = ((cooldownMs - (now - lastClick)) / 100).toDouble() / 10.0
                val script = github.rugeovo.intermenu.config.Config.cooldownScript
                if (script.isNotBlank()) {
                    PlaceholderContext.with(mapOf("icon" to iconKey.toString()), menu.config, player, this) {
                        executeKether(script, clickEvent, extraVars = mapOf("remaining" to remaining))
                    }
                }
                return
            }
            iconCooldownMap[iconKey] = now
        }

        // 设置占位符上下文(传递配置对象)
        PlaceholderContext.with(mapOf("icon" to iconKey.toString()), menu.config, player, this) {
            // 执行 all 动作（无论什么点击类型都执行）
            actions["all"]?.let { executeKether(it,clickEvent) }

            // 根据点击类型执行对应动作
            actions[clickEvent.click.toActionKey()]?.let { executeKether(it, clickEvent) }
        }
    }

    /**
     * 将 ClickType 转换为配置中的 key
     */
    private fun ClickType.toActionKey(): String = when (this) {
        ClickType.LEFT -> "left"
        ClickType.RIGHT -> "right"
        ClickType.SHIFT_LEFT -> "shift_left"
        ClickType.SHIFT_RIGHT -> "shift_right"
        ClickType.MIDDLE -> "middle"
        else -> this.name.lowercase()
    }

    /**
     * 执行 Kether 脚本，返回 Future 供需要等待的调用方使用
     *
     * @param script Kether 脚本内容
     */
    private fun executeKether(
        script: String,
        clickEvent: InventoryClickEvent? = null,
        closeEvent: InventoryCloseEvent? = null,
        dragEvent: org.bukkit.event.inventory.InventoryDragEvent? = null,
        extraVars: Map<String, Any?> = emptyMap()
    ): java.util.concurrent.CompletableFuture<*> {
        // 替换脚本中的占位符
        val processedScript = PlaceholderContext.replace(script)

        return KetherShell.eval(
            processedScript,
            options = ScriptOptions(
                sender = adaptCommandSender(player),
                context = {
                    set("__chestMenu__", this@ChestMenu)
                    chestBuilder?.let { chest ->
                        set("menu", JSHelper(chest, this@ChestMenu))
                        set("config", ConfigurationJS(menu.config))
                        inventory?.let { set("inventory", it) }
                    }
                    clickEvent?.let {
                        set("clickEvent", it)
                    }
                    closeEvent?.let {
                        set("closeEvent", CloseEventJS(it))
                    }
                    extraVars.forEach { (k, v) -> set(k, v) }
                }
            )
        )
    }

    /**
     * 打开铁砧输入界面，让玩家输入一段文字，结果存入菜单变量后重新打开菜单。
     *
     * 用法（Kether）：
     * ```yaml
     * menu-input itemName
     * menu-input itemName default "默认名称"
     * ```
     */
    internal fun openAnvilInput(varName: String, defaultText: String): java.util.concurrent.CompletableFuture<Unit> {
        if (inventory == null) return java.util.concurrent.CompletableFuture.completedFuture(Unit)

        val future = java.util.concurrent.CompletableFuture<Unit>()
        var confirmed = false

        suppressVarClear = true

        val title = AnvilConfig.title.replacePlaceholder(player).colored()

        val anvilInv = buildMenu<Anvil>(title) {
            val itemConfig = AnvilConfig.inputItemSection.toMutableMap()
            val displayName = defaultText.ifBlank { itemConfig["name"]?.toString() ?: " " }
            itemConfig["name"] = displayName
            set(0, createMenuItem(player, Material.STONE, itemConfig))

            var latestText = defaultText

            onRename { _, text, _ -> latestText = text }

            onClick { event ->
                val clickEvent = event.clickEvent()
                if (clickEvent.rawSlot == 2) {
                    confirmed = true
                    clickEvent.isCancelled = true
                    vars[varName] = latestText
                    player.closeInventory()
                    future.complete(Unit)
                } else {
                    event.isCancelled = true
                }
            }

            onClose {
                if (!confirmed) {
                    future.complete(Unit)
                }
            }
        }

        player.openMenu(anvilInv)
        return future
    }

    /**
     * 启动定时任务
     */
    private fun startTask() {
        // 检查任务是否有效
        if (!menu.task.isValid) {
            return
        }

        val task = menu.task
        // 启动定时任务
        taskId = submit(period = task.period!!) {
            try {
                executeKether(task.script!!)
            } catch (e: Exception) {
                send(
                    "error.task_execution",
                    taboolib.common.platform.function.console()
                )
                e.printStackTrace()
            }
        }
    }

    /**
     * 停止定时任务
     */
    private fun stopTask() {
        taskId?.cancel()
        taskId = null
    }
}