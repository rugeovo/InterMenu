package github.rugeovo.intermenu.item.provider

import org.bukkit.Bukkit
import org.bukkit.inventory.ItemStack

internal object CraftEngineProvider {
    // 26.11 更改了 byId 的返回类型和构建方法名，按运行时 API 解析并缓存。
    private val loader by lazy { requireNotNull(Bukkit.getPluginManager().getPlugin("CraftEngine")).javaClass.classLoader }
    private val keyType by lazy { loader.loadClass("net.momirealms.craftengine.core.util.Key") }
    private val createKey by lazy { keyType.getMethod("of", String::class.java, String::class.java) }
    private val lookupItem by lazy {
        loader.loadClass("net.momirealms.craftengine.bukkit.api.CraftEngineItems").getMethod("byId", keyType)
    }
    private val buildItem by lazy {
        val type = lookupItem.returnType
        try {
            type.getMethod("buildBukkitItem")
        } catch (_: NoSuchMethodException) {
            type.getMethod("buildItemStack")
        }
    }

    fun getItem(id: String): ItemStack? {
        val parts = id.split(':', limit = 2)
        if (parts.size != 2) return null
        val key = createKey.invoke(null, parts[0], parts[1])
        val definition = lookupItem.invoke(null, key) ?: return null
        return buildItem.invoke(definition) as? ItemStack
    }
}
