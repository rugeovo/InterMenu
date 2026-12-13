package github.rugeovo.intermenu.item.provider

import org.bukkit.Bukkit
import org.bukkit.Material
import org.bukkit.inventory.ItemStack
import taboolib.common.platform.function.warning
import java.util.concurrent.ConcurrentHashMap

/** 可选依赖只在对应插件存在时使用。每个插件最多报告一次加载错误。 */
internal fun ItemProviders.registerBuiltinProviders() {
    registerProvider("minecraft") { id, _ -> Material.getMaterial(id.uppercase())?.let { ItemStack(it) } }
    optional("ItemsAdder") { itemsAdderItem(it) }
    optional("Oraxen") { oraxenItem(it) }
    optional("MythicMobs") { mythicItem(it) }
    optional("MMOItems") { mmoItem(it) }
    optional("CraftEngine") { CraftEngineProvider.getItem(it) }
}

private val reported = ConcurrentHashMap.newKeySet<String>()

private fun ItemProviders.optional(plugin: String, lookup: (String) -> ItemStack?) {
    if (Bukkit.getPluginManager().getPlugin(plugin) == null) return
    registerProvider(plugin) { id, _ ->
        try {
            lookup(id)
        } catch (error: Exception) {
            report(plugin, id, error)
            null
        } catch (error: LinkageError) {
            report(plugin, id, error)
            null
        }
    }
}

private fun report(plugin: String, id: String, error: Throwable) {
    if (reported.add(plugin)) warning("Cannot load $plugin item '$id': $error")
}
