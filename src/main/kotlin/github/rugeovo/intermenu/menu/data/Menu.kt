package github.rugeovo.intermenu.menu.data

import taboolib.module.configuration.Configuration

data class Menu (
    val menuId : String,
    val title: String,
    val layout: Array<String>,
    val bindings: Bindings = Bindings(),
    val events: Events = Events(),
    val task: Task = Task(),
    val icons : List<Icon> = emptyList(),
    val config: Configuration   // 原始配置对象,用于占位符方法
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as Menu

        if (menuId != other.menuId) return false
        if (title != other.title) return false
        if (!layout.contentEquals(other.layout)) return false
        if (bindings != other.bindings) return false
        if (events != other.events) return false
        if (task != other.task) return false
        if (icons != other.icons) return false
        if (config != other.config) return false

        return true
    }

    override fun hashCode(): Int {
        var result = menuId.hashCode()
        result = 31 * result + title.hashCode()
        result = 31 * result + layout.contentHashCode()
        result = 31 * result + bindings.hashCode()
        result = 31 * result + events.hashCode()
        result = 31 * result + task.hashCode()
        result = 31 * result + icons.hashCode()
        result = 31 * result + (config.hashCode() ?: 0)
        return result
    }
}