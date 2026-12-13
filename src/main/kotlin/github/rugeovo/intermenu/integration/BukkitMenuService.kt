package github.rugeovo.intermenu.integration

import github.rugeovo.intermenu.api.InterMenuAPI
import github.rugeovo.intermenu.api.MenuInfo
import github.rugeovo.intermenu.api.MenuSession
import github.rugeovo.intermenu.api.OpenResult
import github.rugeovo.intermenu.api.extension.ItemProvider
import github.rugeovo.intermenu.api.extension.PlaceholderResolver
import github.rugeovo.intermenu.api.extension.Registration
import github.rugeovo.intermenu.item.provider.ItemProviders
import github.rugeovo.intermenu.menu.ChestMenu
import github.rugeovo.intermenu.menu.CustomMenuHolder
import github.rugeovo.intermenu.menu.MenuConfig
import github.rugeovo.intermenu.menu.loading.MenuCatalog
import github.rugeovo.intermenu.menu.loading.loadMenu
import github.rugeovo.intermenu.menu.session.MenuSessions
import github.rugeovo.intermenu.platform.topInventory
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack
import org.bukkit.plugin.Plugin
import java.util.Collections
import java.util.Optional
import java.util.concurrent.CompletableFuture

internal class BukkitMenuService(private val extensions: ExtensionRegistry) : InterMenuAPI {
    private var enabled = true
    private val keyPattern = Regex("[a-z0-9_.-]+")
    private val placeholderPattern = Regex("[A-Za-z_][A-Za-z_0-9]*")

    override fun getApiVersion() = 1

    private fun checkReady() {
        requireMainThread()
        check(enabled && MenuSessions.running) { "InterMenu service is disabled" }
    }

    override fun getMenuIds(): Set<String> {
        checkReady()
        return Collections.unmodifiableSet(LinkedHashSet(MenuConfig.menuConfig.keys))
    }

    override fun getMenu(menuId: String): Optional<MenuInfo> {
        checkReady()
        return Optional.ofNullable(MenuConfig[menuId]?.let {
            MenuInfo(it.menuId, it.title, it.layout, it.bindings.commands)
        })
    }

    override fun getSession(player: Player): Optional<MenuSession> {
        checkReady()
        if (!player.isOnline) return Optional.empty()
        val session = (player.topInventory().holder as? CustomMenuHolder)?.chestMenu
        return Optional.ofNullable(session?.handle?.takeIf { it.isActive })
    }

    override fun openMenu(player: Player, menuId: String, variables: Map<String, *>): CompletableFuture<OpenResult> {
        requireMainThread()
        if (!enabled || !MenuSessions.running) return rejected(OpenResult.Status.DISABLED)
        if (!player.isOnline) return rejected(OpenResult.Status.PLAYER_OFFLINE)
        val menu = MenuConfig[menuId] ?: return rejected(OpenResult.Status.MENU_NOT_FOUND)
        return ChestMenu(player, menu).openForResult(variables)
    }

    private fun rejected(reason: OpenResult.Status) = CompletableFuture.completedFuture(OpenResult.rejected(reason))

    override fun registerMenu(owner: Plugin, key: String, yaml: String): Registration {
        checkReady()
        require(keyPattern.matches(key)) { "Invalid menu key: $key" }
        val id = "${owner.name.lowercase()}:$key"
        return extensions.register(owner, id) { MenuCatalog.register(loadMenu(id, yaml)) }
    }

    override fun registerItemProvider(owner: Plugin, prefix: String, provider: ItemProvider): Registration {
        checkReady()
        val key = prefix.lowercase()
        require(keyPattern.matches(key)) { "Invalid item prefix: $prefix" }
        return extensions.register(owner, key) { ExtensionAdapters.item(owner, key, provider) }
    }

    override fun registerPlaceholder(owner: Plugin, name: String, resolver: PlaceholderResolver): Registration {
        checkReady()
        require(placeholderPattern.matches(name)) { "Invalid placeholder name: $name" }
        return extensions.register(owner, name) { ExtensionAdapters.placeholder(owner, name, resolver) }
    }

    override fun getItem(identifier: String, player: Player?): Optional<ItemStack> {
        checkReady()
        return Optional.ofNullable(ItemProviders.getItem(identifier, player)?.clone())
    }

    fun disable() {
        enabled = false
    }
}
