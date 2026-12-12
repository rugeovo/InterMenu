package github.rugeovo.intermenu.metrics

import dev.lone.itemsadder.api.CustomStack
import io.lumine.mythic.bukkit.MythicBukkit
import io.th0rgal.oraxen.api.OraxenItems
import net.Indyuce.mmoitems.MMOItems
import net.momirealms.craftengine.bukkit.api.CraftEngineItems
import net.momirealms.craftengine.core.util.Key
import org.bukkit.Bukkit
import org.bukkit.Material
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack
import taboolib.common.platform.function.warning
import java.util.concurrent.ConcurrentHashMap

private typealias Provider = (String, Player?) -> ItemStack?

/** 对外物品库注册入口。只按第一个冒号分隔前缀，保留插件自己的命名空间。 */
object ItemBaseProviders {
    private val providers = ConcurrentHashMap<String, Provider>()
    private val reported = ConcurrentHashMap.newKeySet<String>()
    @Volatile private var fallbackProvider: Provider? = null

    init {
        registerProvider("minecraft") { id, _ -> Material.getMaterial(id.uppercase())?.let { ItemStack(it) } }
        optional("ItemsAdder") { CustomStack.getInstance(it)?.itemStack }
        optional("Oraxen") { OraxenItems.getItemById(it)?.build() }
        optional("MythicMobs") { MythicBukkit.inst().itemManager.getItemStack(it) }
        optional("MMOItems") { id ->
            val parts = id.split(':', limit = 2)
            if (parts.size != 2) return@optional null
            val plugin = MMOItems.plugin
            plugin.getItem(plugin.types.get(parts[0]), parts[1])
        }
        optional("CraftEngine") { id ->
            val parts = id.split(':', limit = 2)
            if (parts.size != 2) return@optional null
            craftEngineItem(Key.of(parts[0], parts[1]))
        }
    }

    // 26.11 更改了 byId 的返回类型和构建方法名，按运行时 API 解析并缓存。
    private val lookupItem by lazy { CraftEngineItems::class.java.getMethod("byId", Key::class.java) }
    private val buildItem by lazy {
        val type = lookupItem.returnType
        try {
            type.getMethod("buildBukkitItem")
        } catch (_: NoSuchMethodException) {
            type.getMethod("buildItemStack")
        }
    }

    private fun craftEngineItem(key: Key): ItemStack? {
        val definition = lookupItem.invoke(null, key) ?: return null
        return buildItem.invoke(definition) as? ItemStack
    }

    private fun optional(plugin: String, lookup: (String) -> ItemStack?) {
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

    fun registerProvider(prefix: String, provider: Provider) {
        require(prefix.isNotBlank() && ':' !in prefix) { "Invalid item provider prefix: $prefix" }
        providers[prefix.lowercase()] = provider
    }

    fun setFallbackProvider(provider: Provider) {
        fallbackProvider = provider
    }

    fun getItem(identifier: String, player: Player? = null): ItemStack? {
        val separator = identifier.indexOf(':')
        if (separator > 0) {
            val provider = providers[identifier.substring(0, separator).lowercase()]
            if (provider != null) return provider(identifier.substring(separator + 1), player)
        }
        return fallbackProvider?.invoke(identifier, player)
    }

    fun getRegisteredProviders(): Set<String> = providers.keys.toSet()
}
