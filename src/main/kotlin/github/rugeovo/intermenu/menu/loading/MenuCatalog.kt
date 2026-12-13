package github.rugeovo.intermenu.menu.loading

import github.rugeovo.intermenu.command.DynamicCommandRegistry
import github.rugeovo.intermenu.integration.MenuEvents
import github.rugeovo.intermenu.menu.MenuConfig
import github.rugeovo.intermenu.menu.data.Menu
import github.rugeovo.intermenu.menu.session.MenuSessions
import github.rugeovo.intermenu.menu.session.refreshViewers
import taboolib.common.platform.function.warning

/** 文件和注册菜单分别保存，每次变更只发布一个合并后的快照。 */
internal object MenuCatalog {
    private var files = emptyMap<String, Menu>()
    private val registered = linkedMapOf<String, Menu>()

    fun replaceFiles(next: Map<String, Menu>) {
        val previous = files
        files = next
        for (id in registered.keys.intersect(files.keys)) {
            warning("InterMenu: file menu '$id' is hidden by a registered menu")
        }
        publish()
        MenuEvents.reloaded(previous, next)
    }

    fun register(menu: Menu): () -> Unit {
        val id = menu.menuId
        require(MenuConfig[id] == null) { "Menu already registered: $id" }
        registered[id] = menu
        try {
            publish()
        } catch (error: Exception) {
            registered.remove(id)
            publish()
            throw error
        }
        return {
            if (registered[id] === menu) {
                registered.remove(id)
                if (MenuSessions.running) publish()
            }
        }
    }

    private fun publish() {
        val previous = MenuConfig.menuConfig
        val next = files + registered
        MenuConfig.publish(next)
        DynamicCommandRegistry.sync()
        MenuSessions.invalidate(previous, next)
        refreshViewers(previous, next)
    }

    fun clear() {
        registered.clear()
        files = emptyMap()
        MenuConfig.publish(emptyMap())
        DynamicCommandRegistry.clear()
    }
}
