package github.rugeovo.intermenu.metrics

import github.rugeovo.intermenu.item.provider.ItemProviders
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack

/** 兼容旧版扩展使用的包名，所有入口共用同一份注册表。 */
object ItemBaseProviders {
    fun registerProvider(prefix: String, provider: (String, Player?) -> ItemStack?) =
        ItemProviders.registerProvider(prefix, provider)

    fun setFallbackProvider(provider: (String, Player?) -> ItemStack?) =
        ItemProviders.setFallbackProvider(provider)

    fun getItem(identifier: String, player: Player? = null): ItemStack? =
        ItemProviders.getItem(identifier, player)

    fun getRegisteredProviders(): Set<String> = ItemProviders.getRegisteredProviders()
}
