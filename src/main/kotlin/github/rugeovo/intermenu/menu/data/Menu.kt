package github.rugeovo.intermenu.menu.data

import taboolib.module.configuration.Configuration

/** 同一版本的菜单定义和原始配置，供所有打开它的会话只读共享。 */
data class Menu(
    val menuId: String,
    val definition: MenuDefinition,
    val bindings: Bindings,
    val config: Configuration
) {
    val title get() = definition.title
    val layout get() = definition.layout
    val events get() = definition.events
    val task get() = definition.task
    val icons get() = definition.icons
}
