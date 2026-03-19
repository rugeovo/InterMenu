package github.rugeovo.intermenu.menu.data

import github.rugeovo.intermenu.config.Lang
import taboolib.library.configuration.ConfigurationSection

/**
 * 菜单图标配置
 *
 * @property key 图标标识符，对应 YAML 配置中的键（如 "#"）
 * @property display 显示属性配置
 * @property actions 点击动作配置，可选
 * @property subIcons 子图标列表，根据条件和优先级动态显示
 */
data class Icon(
    val key: Char,
    val display: ConfigurationSection,
    val actions: Actions? = null,
    val subIcons: List<SubIcon> = emptyList(),
    val cooldown: Double = 0.0
)