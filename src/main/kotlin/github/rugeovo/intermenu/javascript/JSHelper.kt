package github.rugeovo.intermenu.javascript

import github.rugeovo.intermenu.config.FileWatcher.getMenu
import github.rugeovo.intermenu.menu.ChestMenu
import github.rugeovo.intermenu.menu.MenuConfig
import github.rugeovo.intermenu.menu.placeholder.PlaceholderContext
import github.rugeovo.intermenu.metrics.ItemsUtility
import github.rugeovo.intermenu.metrics.ItemsUtility.createMenuItem
import org.bukkit.Material
import org.bukkit.inventory.ItemStack
import taboolib.common.platform.function.adaptCommandSender
import taboolib.module.configuration.Configuration
import taboolib.module.kether.KetherShell
import taboolib.module.kether.ScriptOptions
import taboolib.module.ui.type.Chest

/**
 * JavaScript 辅助工具
 * 提供在 JavaScript 中调用 Kotlin 函数类型参数的便捷方法
 */
class JSHelper(private val chest: Chest, private val chestMenu: ChestMenu) {

    /**
     * 设置槽位物品（直接传入 ItemStack）
     *
     * @param char 字符 (字符串型只取第一个)
     * @param item 物品
     *
     * 使用示例：
     * ```javascript
     * var Material = Java.type('org.bukkit.Material');
     * var ItemStack = Java.type('org.bukkit.inventory.ItemStack');
     * var item = new ItemStack(Material.DIAMOND);
     * JSHelper.setSlotItem("a", item);
     * ```
     */
    fun setCharItem(char: String,item: ItemStack) {
        val inventory = chestMenu.inventory ?: return
        chest.getSlots(char[0]).forEach { slot ->
            inventory.setItem(slot, item)
        }
    }


    /**
     * 设置槽位物品（直接传入 ItemStack）
     *
     * @param slot 槽位索引
     * @param item 物品
     *
     * 使用示例：
     * ```javascript
     * var Material = Java.type('org.bukkit.Material');
     * var ItemStack = Java.type('org.bukkit.inventory.ItemStack');
     * var item = new ItemStack(Material.DIAMOND);
     * JSHelper.setSlotItem(0, item);
     * ```
     */
    fun setSlotItem(slot: Int, item: ItemStack) {
        val inventory = chestMenu.inventory ?: return
        inventory.setItem(slot, item)
    }

    /**
     * 获取指定槽位对应的字符
     *
     * @param slot 槽位索引
     * @return 该槽位在布局中对应的字符
     *
     * 使用示例：
     * ```javascript
     * var char = menu.getChar(0);
     * player.sendMessage("槽位 0 的字符是: " + char);
     * ```
     */
    fun getChar(slot: Int): Char {
        return  chest.getSlot(slot)
    }

    /**
     * 获取指定字符在布局中的所有槽位索引
     *
     * @param char 字符（字符串型只取第一个）
     * @return 槽位索引列表
     *
     * 使用示例：
     * ```javascript
     * var slots = menu.getSlots("A");
     * player.sendMessage("字符 A 的槽位数量: " + slots.size());
     *
     * // 遍历所有槽位
     * for (var i = 0; i < slots.size(); i++) {
     *     player.sendMessage("槽位 " + slots.get(i));
     * }
     * ```
     */
    fun getSlots(char: String): List<Int> {
        return chest.getSlots(char[0])
    }

    /**
     * 获取指定字符在布局中的第一个槽位索引
     *
     * @param char 字符（字符串型只取第一个）
     * @return 第一个槽位索引，如果不存在返回 -1
     *
     * 使用示例：
     * ```javascript
     * var firstSlot = menu.getFirstSlot("A");
     * if (firstSlot !== -1) {
     *     player.sendMessage("字符 A 的第一个槽位是: " + firstSlot);
     * } else {
     *     player.sendMessage("找不到字符 A");
     * }
     * ```
     */
    fun getFirstSlot(char: String): Int {
        return chest.getFirstSlot(char[0])
    }

    /**
     * 更新菜单标题
     *
     * 注意：更新标题会重新构建整个菜单
     *
     * @param title 新标题（支持颜色代码）
     *
     * 使用示例：
     * ```javascript
     * menu.updateTitle("&a&l新标题");
     * player.sendMessage("§a菜单标题已更新");
     * ```
     */
    fun updateTitle(title: String) {
        chest.updateTitle(title)
    }


    /**
     * 更新指定图标的物品显示（使用当前缓存的状态）
     *
     * 此方法只更新物品的视觉显示，不会重新评估子图标的条件。
     * 如果需要重新评估条件，请使用 refresh() 方法。
     *
     * @param char 图标字符（字符串型只取第一个），null 表示更新所有图标
     *
     * 使用示例：
     * ```javascript
     * // 更新单个图标
     * menu.update("a");
     *
     * // 更新所有图标
     * menu.update(null);
     * ```
     */
    fun update(char: String?) {
        chestMenu.update(char)
    }

    /**
     * 只更新指定槽位的物品显示（使用当前缓存的状态）
     *
     * 与 update(char) 不同，此方法只刷新这一个槽位，不影响同 char 的其他槽位。
     *
     * @param slot 槽位索引
     *
     * 使用示例：
     * ```javascript
     * // 只刷新槽位 0 的物品
     * menu.update(0);
     * ```
     */
    fun update(slot: Int) {
        chestMenu.update(slot)
    }

    /**
     * 重新评估图标条件并更新显示和动作
     *
     * 此方法会重新评估子图标的条件，根据条件结果更新物品显示和点击动作。
     * 如果只需要刷新显示而不重新评估条件，请使用 update() 方法。
     *
     * @param char 图标字符（字符串型只取第一个），null 表示刷新所有图标
     *
     * 使用示例：
     * ```javascript
     * // 刷新单个图标（重新评估条件）
     * menu.refresh("a");
     *
     * // 刷新所有图标
     * menu.refresh(null);
     * ```
     */
    fun refresh(char: String?) {
        chestMenu.refresh(char)
    }

    /**
     * 重新评估图标条件并只更新指定槽位的显示
     *
     * 与 refresh(char) 不同，此方法只刷新这一个槽位，不影响同 char 的其他槽位。
     *
     * @param slot 槽位索引
     *
     * 使用示例：
     * ```javascript
     * // 只刷新槽位 13 的物品（重新评估条件）
     * menu.refresh(13);
     * ```
     */
    fun refresh(slot: Int) {
        chestMenu.refresh(slot)
    }


    /**
     * 在 js 中执行 kether 脚本
     */
    fun runKether(script: String,value: Map<String, Any>?): Any? {
        return KetherShell.eval(
            script,
            options = ScriptOptions(
                sender = adaptCommandSender(chestMenu.player),
                context = {
                    set("__chestMenu__", chestMenu)
                    value?.forEach {
                        set(it.key, it.value)
                    }
                }
            )
        ).join()
    }

    /**
     * 在 js 中执行 kether 脚本
     */
    fun runKether(scripts: List<String>,value: Map<String, Any>?): Any? {
        return KetherShell.eval(
            scripts,
            options = ScriptOptions(
                sender = adaptCommandSender(chestMenu.player),
                context = {
                    set("__chestMenu__", chestMenu)
                    value?.forEach {
                        set(it.key, it.value)
                    }
                }
            )
        ).join()
    }

    /**
     * 可以获取物品 itemstack 与菜单物品构建规则一致
     */
    fun getItemStack(path: String): ItemStack {
        val display = getMenu(chestMenu.menu.menuId)?.getConfigurationSection(path)?.toMap() ?: emptyMap()
        return PlaceholderContext.with(emptyMap(), chestMenu.menu.config, chestMenu.player, chestMenu) {
            createMenuItem(chestMenu.player, Material.STONE, display)
        }
    }

    /**
     * 从列表型配置中按索引获取单个 ItemStack
     *
     * 使用示例：
     * ```javascript
     * var item = menu.getItemStack("items", 0);
     * ```
     *
     * @param path  列表在配置中的路径
     * @param index 列表索引（从 0 开始）
     */
    fun getItemStack(path: String, index: Int): ItemStack {
        val config = getMenu(chestMenu.menu.menuId) ?: return ItemStack(Material.AIR)
        val list = config.getList(path) ?: return ItemStack(Material.AIR)
        val entry = list.getOrNull(index) as? Map<*, *> ?: return ItemStack(Material.AIR)
        @Suppress("UNCHECKED_CAST")
        val display = entry["display"] as? Map<String, Any> ?: emptyMap()
        return PlaceholderContext.with(emptyMap(), chestMenu.menu.config, chestMenu.player, chestMenu) {
            createMenuItem(chestMenu.player, Material.STONE, display)
        }
    }

    /**
     * 从列表型配置中获取所有 ItemStack
     *
     * 使用示例：
     * ```javascript
     * var items = menu.getItemStacks("items");
     * for (var i = 0; i < items.size(); i++) {
     *     player.sendMessage(items.get(i).getType().name());
     * }
     * ```
     *
     * @param path 列表在配置中的路径
     */
    fun getItemStacks(path: String): List<ItemStack> {
        val config = getMenu(chestMenu.menu.menuId) ?: return emptyList()
        val list = config.getList(path) ?: return emptyList()
        return PlaceholderContext.with(emptyMap(), chestMenu.menu.config, chestMenu.player, chestMenu) {
            list.mapNotNull { entry ->
                val map = entry as? Map<*, *> ?: return@mapNotNull null
                @Suppress("UNCHECKED_CAST")
                val display = map["display"] as? Map<String, Any> ?: emptyMap()
                createMenuItem(chestMenu.player, Material.STONE, display)
            }
        }
    }

    /**
     * 直接从物品库中 获取物品的 itemStack
     */
    fun getItemFromBase(dataBase: String) : ItemStack?{
        return ItemsUtility.getItemFromBase(dataBase)
    }

    /**
     * 打开指定 ID 的菜单
     *
     * 使用示例：
     * ```javascript
     * menu.open("shop")
     * ```
     */
    fun open(menuId: String) {
        val menuData = MenuConfig.menuConfig[menuId] ?: return
        ChestMenu(chestMenu.player, menuData).openChestMenu()
    }

    /**
     * 打开指定 ID 的菜单并预设变量
     *
     * vars 接受 JS 对象字面量，Nashorn 的 ScriptObjectMirror 实现了 Map 接口可直接转换
     *
     * 使用示例：
     * ```javascript
     * menu.open("shop", { category: "weapon", page: 1 })
     * menu.open("preview", { target: menu.getVar("selected") })
     * ```
     */
    fun open(menuId: String, vars: Map<*, *>) {
        val menuData = MenuConfig.menuConfig[menuId] ?: return
        @Suppress("UNCHECKED_CAST")
        ChestMenu(chestMenu.player, menuData).openChestMenu(vars as Map<String, Any?>)
    }

    /**
     * 存入菜单实例变量，支持任意类型（数字、字符串、数组等）
     *
     * 使用示例：
     * ```javascript
     * menu.setVar("score", 100);
     * menu.setVar("items", [1, 2, 3]);
     * menu.setVar("isWin", false);
     * ```
     */
    fun setVar(key: String, value: Any?) {
        chestMenu.vars[key] = value
    }

    /**
     * 读取菜单实例变量
     *
     * 使用示例：
     * ```javascript
     * var score = menu.getVar("score");
     * var items = menu.getVar("items");
     * player.sendMessage("分数: " + score);
     * ```
     */
    fun getVar(key: String): Any? {
        return chestMenu.vars[key]
    }

    /**
     * 删除菜单实例变量
     *
     * 使用示例：
     * ```javascript
     * menu.removeVar("score");
     * ```
     */
    fun removeVar(key: String) {
        chestMenu.vars.remove(key)
    }

    /**
     * 检查菜单实例变量是否存在
     *
     * 使用示例：
     * ```javascript
     * if (menu.hasVar("score")) {
     *     player.sendMessage("score = " + menu.getVar("score"));
     * }
     * ```
     */
    fun hasVar(key: String): Boolean {
        return chestMenu.vars.containsKey(key)
    }

}
