package github.rugeovo.intermenu.config

import taboolib.module.configuration.Config
import taboolib.module.configuration.Configuration

object AnvilConfig {

    @Config("Anvil.yml", autoReload = true)
    lateinit var config: Configuration
        private set

    /** 铁砧窗口标题，支持 & 颜色符和 PlaceholderAPI */
    val title: String
        get() = config.getString("title", "&e请输入内容") ?: "&e请输入内容"

    /** 左槽物品配置，对应 input-item 节点，格式与菜单 display 节点一致 */
    val inputItemSection: Map<String, Any?>
        get() = config.getConfigurationSection("input-item")?.toMap() ?: mapOf("material" to "PAPER")
}
