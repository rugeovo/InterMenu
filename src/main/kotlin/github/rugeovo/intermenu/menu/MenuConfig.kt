package github.rugeovo.intermenu.menu

import github.rugeovo.intermenu.config.Config.taskMinPeriod
import github.rugeovo.intermenu.listener.DynamicCommandRegistry
import github.rugeovo.intermenu.menu.data.*
import github.rugeovo.intermenu.metrics.ItemsUtility.createMenuItem
import taboolib.library.configuration.ConfigurationSection
import taboolib.module.configuration.Configuration
import java.util.concurrent.ConcurrentHashMap

object MenuConfig {

    // 存储菜单配置
    val menuConfig : ConcurrentHashMap<String,Menu> = ConcurrentHashMap()

    // 重载菜单配置
    fun loadMenuConfig(menuId: String, config: Configuration) {

        // 解析基本信息
        val title = config.getString("title") ?: ""
        val layout = config.getStringList("layout").toTypedArray()

        // 解析图标列表
        val icons = parseIcons(config)

        // 解析事件脚本
        val events = parseEvents(config.getConfigurationSection("events"))
        val task = parseTask(config.getConfigurationSection("task"))

        val bindings = parseBindings(config.getConfigurationSection("bindings"))

        // 创建 Menu 对象并存储(传递原始配置对象用于占位符方法)
        val menu = Menu(menuId, title, layout, bindings,events,task,icons, config)

        // 检查命令是否已注册（通过 commandToMenu 映射判断）
        val commandsAlreadyRegistered = DynamicCommandRegistry.isMenuCommandsRegistered(menuId, menu)

        menuConfig[menuId] = menu

        // 只在命令未注册时注册，避免并发修改 Brigadier 命令树
        // 命令执行时会从 menuConfig 动态获取最新的菜单数据
        if (!commandsAlreadyRegistered) {
            DynamicCommandRegistry.registerMenuCommands(menuId, menu)
        }
    }

    /**
     * 解析图标配置
     */
    private fun parseIcons(config: Configuration): List<Icon> {
        val iconsSection = config.getConfigurationSection("icons") ?: return emptyList()

        return iconsSection.getKeys(false).mapNotNull { key ->
            parseIcon(key, iconsSection.getConfigurationSection(key) ?: return@mapNotNull null)
        }
    }

    /**
     * 解析单个图标
     */
    private fun parseIcon(key: String, section: ConfigurationSection): Icon? {

        // 获取 display 配置
        val display = section.getConfigurationSection("display") ?: return null

        // 解析 actions（可选）
        val actions = parseActions(section.getConfigurationSection("actions"))

        // 解析子图标
        val subIcons = parseSubIcons(section.getConfigurationSection("icons"))

        // 解析冷却时间（秒，默认 0 表示无冷却）
        val cooldown = section.getDouble("cooldown", 0.0)

        return Icon(key.first(), display, actions, subIcons, cooldown)
    }

    /**
     * 解析动作配置
     */
    private fun parseActions(section: ConfigurationSection?): Actions? {
        if (section == null) return null

        val actions = section.getKeys(false)
            .mapNotNull { key ->
                section.getString(key)?.let { value ->
                    key to value
                }
            }
            .toMap()

        return actions.ifEmpty { null }
    }

    /**
     * 解析子图标列表
     */
    private fun parseSubIcons(section: ConfigurationSection?): List<SubIcon> {
        if (section == null) return emptyList()

        return section.getKeys(false).mapNotNull { priorityKey ->
            val priority = priorityKey.toIntOrNull() ?: return@mapNotNull null
            val subIconSection = section.getConfigurationSection(priorityKey) ?: return@mapNotNull null
            parseSubIcon(priority, subIconSection)
        }.sortedByDescending { it.priority } // 按优先级降序排序
    }

    /**
     * 解析单个子图标
     */
    private fun parseSubIcon(priority: Int, section: ConfigurationSection): SubIcon? {
        // 获取必需字段
        val condition = section.getString("condition") ?: return null
        val display = section.getConfigurationSection("display") ?: return null

        // 解析 actions（可选）
        val actions = parseActions(section.getConfigurationSection("actions"))

        return SubIcon(priority, condition, display, actions)
    }

    /**
     * 解析事件脚本
     */
    private fun parseEvents(section: ConfigurationSection?) : Events {
        val open = section?.getString("open")
        val postOpen = section?.getString("post_open")
        val close = section?.getString("close")
        val click = section?.getString("click")
        return Events(open, postOpen, close, click)
    }

    private fun parseTask(section: ConfigurationSection?) : Task {
        val period = section?.getLong("period")
        val script = section?.getString("script")
        // 校验最小周期
        if (period != null && period > 0 && period < taskMinPeriod) {
            github.rugeovo.intermenu.config.Lang.send(
                "task.period_adjusted",
                taboolib.common.platform.function.console(),
                "period" to period,
                "minPeriod" to taskMinPeriod
            )
            return Task(taskMinPeriod, script)
        }

        return Task(period, script)
    }

    private fun parseBindings(section: ConfigurationSection?): Bindings {
        val commands = section?.getStringList("commands") ?: emptyList()
        val items = section?.getMapList("items")?.mapNotNull { itemMap ->
            val item = itemMap["display"] as? Map<String, Any?>
            item?.let {
                createMenuItem(it)
            }
        } ?: emptyList()

        return Bindings(commands, items)
    }

}