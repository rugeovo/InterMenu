package github.rugeovo.intermenu.item.provider

import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack
import java.util.concurrent.ConcurrentHashMap

private typealias Provider = (String, Player?) -> ItemStack?

/** 对外物品库注册入口。只按第一个冒号分隔前缀，保留插件自己的命名空间。 */
object ItemProviders {
    private val providers = ConcurrentHashMap<String, Provider>()
    @Volatile private var fallbackProvider: Provider? = null

    init {
        registerBuiltinProviders()
    }

    fun registerProvider(prefix: String, provider: Provider) {
        require(prefix.isNotBlank() && ':' !in prefix) { "Invalid item provider prefix: $prefix" }
        providers[prefix.lowercase()] = provider
    }

    internal fun registerOwned(prefix: String, provider: Provider): () -> Unit {
        require(providers.putIfAbsent(prefix, provider) == null) { "Item prefix already registered: $prefix" }
        return { providers.remove(prefix, provider) }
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
