package github.rugeovo.intermenu.integration

import github.rugeovo.intermenu.api.extension.ItemProvider
import github.rugeovo.intermenu.api.extension.PlaceholderRequest
import github.rugeovo.intermenu.api.extension.PlaceholderResolver
import github.rugeovo.intermenu.item.provider.ItemProviders
import github.rugeovo.intermenu.menu.ChestMenu
import github.rugeovo.intermenu.menu.placeholder.PlaceholderContext
import github.rugeovo.intermenu.menu.placeholder.PlaceholderMethods
import org.bukkit.plugin.Plugin
import java.util.logging.Level

/** 接入方异常仅影响本次返回值，避免单个物品或占位符破坏整个菜单。 */
internal object ExtensionAdapters {
    fun item(owner: Plugin, prefix: String, provider: ItemProvider): () -> Unit =
        ItemProviders.registerOwned(prefix) { id, player ->
            invoke(owner, prefix) { provider.getItem(id, player)?.clone() }
        }

    fun placeholder(owner: Plugin, name: String, resolver: PlaceholderResolver): () -> Unit =
        PlaceholderMethods.registerOwned(name) { args ->
            invoke(owner, name) {
                val session = PlaceholderContext.getMenuInstance() as? ChestMenu
                val request = PlaceholderRequest(
                    args, PlaceholderContext.getPlayer(), session?.menu?.menuId,
                    PlaceholderContext.getPlaceholders()["icon"]?.singleOrNull(), session?.vars.orEmpty()
                )
                resolver.resolve(request)
            }
        }

    private inline fun <T> invoke(owner: Plugin, name: String, resolve: () -> T): T? {
        if (!owner.isEnabled) return null
        return try {
            resolve()
        } catch (error: Exception) {
            owner.logger.log(Level.WARNING, "InterMenu extension '$name' failed", error)
            null
        } catch (error: LinkageError) {
            owner.logger.log(Level.WARNING, "InterMenu extension '$name' could not be linked", error)
            null
        }
    }
}
