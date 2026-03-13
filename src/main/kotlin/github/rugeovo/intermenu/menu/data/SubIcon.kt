package github.rugeovo.intermenu.menu.data

import taboolib.library.configuration.ConfigurationSection

/**
 * 子图标配置
 *
 * 子图标根据条件动态显示，优先级高的子图标会优先匹配
 * 注意：子图标下无法再嵌套子图标
 *
 * @property priority 优先级，数值越大优先级越高
 * @property condition Kether 条件表达式，返回 true 时该子图标生效
 * @property display 显示属性配置
 * @property actions 点击动作配置，可选
 */
data class SubIcon(
    val priority: Int,
    val condition: String,
    val display: ConfigurationSection,
    val actions: Actions? = null
)
