package github.rugeovo.intermenu.metrics

import dev.lone.itemsadder.api.CustomStack
import github.rugeovo.intermenu.metrics.ItemsUtility.stringToItemstack
import io.lumine.mythic.bukkit.MythicBukkit
import io.th0rgal.oraxen.api.OraxenItems
import net.Indyuce.mmoitems.MMOItems
import net.momirealms.craftengine.core.plugin.CraftEngine
import net.momirealms.craftengine.core.util.Key
import org.bukkit.Bukkit
import org.bukkit.Material
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack
import taboolib.common.platform.function.warning


/**
 * 物品库提供者管理器
 *
 * 支持多个物品库插件，使用前缀路由到对应的提供者。
 * 使用注册表模式，消除 if-else 堆积。
 */
object ItemBaseProviders {

    /**
     * 提供者注册表
     * 前缀 -> 提供者函数
     */
    private val providers = mutableMapOf<String, (String, Player?) -> ItemStack?>()

    /**
     * 后备提供者（用于没有前缀的标识符）
     */
    private var fallbackProvider: ((String, Player?) -> ItemStack?)? = null

    init {
        // 自动注册内置支持的插件
        registerBuiltinProviders()
    }

    /**
     * 注册内置提供者
     */
    private fun registerBuiltinProviders() {
        // 原版 Minecraft 物品支持
        registerMinecraft()

        // ItemsAdder 支持
        if (hasPlugin("ItemsAdder")) {
            registerItemsAdder()
        }

        // MMOItems 支持
        if (hasPlugin("MMOItems")) {
            registerMMOItems()
        }

        if (hasPlugin("MythicMobs")) {
            registerMythicMobs()
        }

        // Oraxen 支持
        if (hasPlugin("Oraxen")) {
            registerOraxen()
        }

        // CraftEngine 支持
        if (hasPlugin("CraftEngine")) {
            registerCraftEngine()
        }

    }
    /**
     * 注册原版 Minecraft 物品提供者
     * 格式：minecraft:stone, minecraft:black_stained_glass_pane
     */
    private fun registerMinecraft() {
        providers["minecraft"] = { identifier, _ ->
            runCatching { ItemStack(Material.valueOf(identifier.uppercase())) }.getOrNull()
        }
    }

    /**
     * 注册 CraftEngine 提供者
     * 格式：itembase: "craftengine:namespace:item_id"
     */
    private fun registerCraftEngine() {
        try {
            val engine = CraftEngine.instance()
            val itemManager = engine.itemManager<ItemStack>()

            providers["craftengine"] = { identifier, _ ->
                try {
                    // 解析格式: namespace:item_id
                    val parts = identifier.split(":", limit = 2)
                    if (parts.size == 2) {
                        val key = Key.of(parts[0], parts[1])
                        itemManager.getCustomItem(key).orElse(null)?.buildItemStack()
                    } else {
                        null
                    }
                } catch (e: Exception) {
                    null
                }
            }
        } catch (e: Exception) {
            warning("Failed to register CraftEngine provider: ${e.message}")
        }
    }

    /**
     * 注册 ItemsAdder 提供者
     * 格式：itembase: "itemsadder:namespace:item_id"
     */
    private fun registerItemsAdder() {
        try {
            providers["itemsadder"] = { identifier, _ ->
                try {
                    val stack = CustomStack.getInstance(identifier)
                    stack?.itemStack
                } catch (_: Exception) {
                    null
                }
            }
        } catch (e: Exception) {
            warning("Failed to register ItemsAdder provider: ${e.message}")
        }
    }

    /**
     * 注册 MMOItems 提供者
     * 格式：itembase: "mmoitems:TYPE:ID"
     */
    private fun registerMMOItems() {
        try {
            providers["mmoitems"] = { identifier, _ ->
                try {
                    // 解析格式: TYPE:ID
                    val parts = identifier.split(":", limit = 2)
                    if (parts.size == 2) {
                        MMOItems.plugin.getItem(MMOItems.plugin.types.get(parts[0]), parts[1])
                    } else null
                } catch (_: Exception) {
                    null
                }
            }
        } catch (e: Exception) {
            warning("Failed to register MMOItems provider: ${e.message}")
        }
    }

    /**
     * 注册 MythicMobs 提供者
     * 格式：itembase: "mythicmobs:ID"
     */
    private fun registerMythicMobs() {
        try {
            val itemManager = MythicBukkit.inst().itemManager
            providers["mythicmobs"] = { identifier, _ ->
                try {
                    // 解析格式: ID
                    itemManager.getItemStack(identifier)
                } catch (_: Exception) {
                    null
                }
            }
        } catch (e: Exception) {
            warning("Failed to register MythicMobs provider: ${e.message}")
        }
    }

    /**
     * 注册 Oraxen 提供者
     * 格式：itembase: "oraxen:item_id"
     */
    private fun registerOraxen() {
        try {
            providers["oraxen"] = { identifier, _ ->
                try {
                    OraxenItems.getItemById(identifier).build()
                } catch (_: Exception) {
                    null
                }
            }
        } catch (e: Exception) {
            warning("Failed to register Oraxen provider: ${e.message}")
        }
    }


    /**
     * 检查插件是否存在
     */
    private fun hasPlugin(name: String): Boolean {
        return Bukkit.getPluginManager().getPlugin(name) != null
    }

    /**
     * 注册自定义提供者
     *
     * @param prefix 前缀（如 "custom", "myitems"）
     * @param provider 提供者函数
     */
    fun registerProvider(prefix: String, provider: (String, Player?) -> ItemStack?) {
        providers[prefix] = provider
    }

    /**
     * 设置后备提供者（用于没有前缀的标识符）
     */
    fun setFallbackProvider(provider: (String, Player?) -> ItemStack?) {
        fallbackProvider = provider
    }

    /**
     * 从标识符获取物品
     *
     * 支持格式：
     * - "prefix:identifier" - 路由到对应的提供者
     * - "identifier" - 使用后备提供者（兼容旧版 itemBaseProvider）
     *
     * @param identifier 物品标识符
     * @param player 玩家对象（可选）
     * @return 物品实例，失败返回 null
     */
    fun getItem(identifier: String, player: Player? = null): ItemStack? {
        // 解析前缀
        val colonIndex = identifier.indexOf(':')
        if (colonIndex > 0) {
            val prefix = identifier.substring(0, colonIndex)
            val id = identifier.substring(colonIndex + 1)

            // 查找对应的提供者
            providers[prefix]?.let { provider ->
                return provider(id, player)
            }
        }

        // 没有前缀或找不到提供者，使用后备提供者
        return fallbackProvider?.invoke(identifier, player)
    }

    /**
     * 获取已注册的提供者列表
     */
    fun getRegisteredProviders(): Set<String> {
        return providers.keys
    }
}
