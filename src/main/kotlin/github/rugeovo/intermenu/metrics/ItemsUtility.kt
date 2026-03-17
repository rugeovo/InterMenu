package github.rugeovo.intermenu.metrics

import github.rugeovo.intermenu.menu.placeholder.PlaceholderContext
import org.bukkit.Color
import org.bukkit.Material
import org.bukkit.NamespacedKey
import org.bukkit.Tag
import org.bukkit.enchantments.Enchantment
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemFlag
import org.bukkit.inventory.ItemStack
import org.bukkit.inventory.meta.ItemMeta
import taboolib.platform.compat.replacePlaceholder
import taboolib.platform.util.*
import java.util.*

/**
 * 物品工具类
 *
 * 支持 Minecraft 1.7-1.21.x 全版本
 * 使用能力检测而非 try-catch，确保版本兼容性
 */
object ItemsUtility {

    // 存储需要后处理的 CustomModelData
    private val pendingCustomModelData = ThreadLocal<CustomModelDataValue?>()

    // 物品库钩子函数（可由外部设置，兼容旧版 API）
    @Deprecated("使用 ItemBaseProviders.setFallbackProvider() 或 registerProvider() 代替")
    var itemBaseProvider: ((String) -> ItemStack?)? = null
        set(value) {
            field = value
            // 同步到新的提供者系统
            value?.let { ItemBaseProviders.setFallbackProvider { id, _ -> it(id) } }
        }

    /**
     * 配置属性处理器注册表
     *
     * 使用 Map 而不是 when 语句，消除特殊情况堆积
     * 每个配置键对应一个处理函数
     */
    private val configAppliers: Map<String, (ItemBuilder, Any?) -> Unit> = mapOf(
        // 基础属性
        "material" to { builder, value -> applyMaterial(builder, value) },
        "name" to { builder, value -> builder.name = value as? String },
        "lore" to { builder, value -> (value as? List<String>)?.let { applyLore(builder, it) } },
        "amount" to { builder, value -> builder.amount = value.toString().toIntOrNull() ?: 1 },

        // 外观属性
        "customModelData" to { builder, value -> applyCustomModelData(builder, value) },
        "color" to { builder, value -> applyColor(builder, value) },
        "shiny" to { builder, value -> applyShiny(builder, value) },

        // 功能属性
        "unbreakable" to { builder, value -> applyUnbreakable(builder, value) },
        "damage" to { builder, value -> applyDamage(builder, value) },

        // 附魔和属性
        "enchants" to { builder, value ->
            when (value) {
                is List<*> -> applyEnchantments(builder, value)
                is Map<*, *> -> @Suppress("UNCHECKED_CAST") applyEnchantments(builder, value as Map<String, Any>)
                else -> Unit
            }
        },
        "attributeModifiers" to { builder, value -> (value as? List<*>)?.let { applyAttributeModifiers(builder, it) } },

        // 显示控制
        "itemFlags" to { builder, value -> (value as? List<*>)?.let { applyItemFlags(builder, it) } },

        // 特殊物品类型
        "texture" to { builder, value -> (value as? Map<String, Any>)?.let { applyTexture(builder, it) } },
        "potionEffects" to { builder, value -> (value as? List<*>)?.let { applyPotionEffects(builder, it) } },
        "potionColor" to { builder, value -> applyPotionColor(builder, value) },

        // 1.20.5+ 新属性
        "hideTooltip" to { builder, value -> applyHideTooltip(builder, value) },
        "maxStackSize" to { builder, value -> applyMaxStackSize(builder, value) },
        "rarity" to { builder, value -> applyRarity(builder, value) },
        "food" to { builder, value -> (value as? Map<String, Any>)?.let { applyFood(builder, it) } },
        "tool" to { builder, value -> (value as? Map<String, Any>)?.let { applyTool(builder, it) } },

        // 1.21.2+ 新属性
        "tooltipStyle" to { builder, value -> applyTooltipStyle(builder, value) },

        // 1.21.4+ 新属性
        "itemModel" to { builder, value -> applyItemModel(builder, value) }
    )

    /**
     * 构建绑定的菜单物品
     */
    fun createMenuItem(config: Map<String, Any?>): ItemStack{
        val processedConfig = replacePlaceholders(config)
        return buildItem(Material.STONE) {
            applyConfig(this, processedConfig)
            colored()
        }.also { applyPendingCustomModelData(it) }
    }

    /**
     * 创建菜单物品（基于现有物品）
     */
    fun createMenuItem(item: ItemStack, config: Map<String, Any?>): ItemStack {
        return buildItem(item) {
            applyConfig(this, config)
            colored()
        }.also { applyPendingCustomModelData(it) }
    }

    /**
     * 创建菜单物品（基于材质和配置）
     */
    fun createMenuItem(player: Player, material: Material, config: Map<String, Any?>): ItemStack {
        val processedConfig = replacePlaceholders(config, player)

        // itembase 字段优先；其次检查 material 字段是否为物品库格式（含冒号）
        val itemBase = processedConfig["itembase"]?.toString()
            ?: processedConfig["material"]?.toString()?.takeIf { it.contains(':') }

        if (itemBase != null) {
            val baseItem = getItemFromBase(itemBase, player)
            if (baseItem != null) {
                return createMenuItem(baseItem, processedConfig)
            }
        }

        // 没有 itembase 或获取失败，使用默认方式
        return buildItem(material) {
            applyConfig(this, processedConfig)
            colored()
        }.also { applyPendingCustomModelData(it) }
    }

    /**
     * 从物品库获取物品
     *
     * 支持多种物品库插件（自动检测）：
     * - itemsadder:namespace:item_id - ItemsAdder
     * - mmoitems:TYPE:ID - MMOItems
     * - oraxen:item_id - Oraxen
     * - ecoitems:item_id - EcoItems
     * - serialized:base64 - 内置序列化
     * - 自定义前缀 - 通过 ItemBaseProviders.registerProvider() 注册
     * - 无前缀 - 使用后备提供者（兼容旧版 itemBaseProvider）
     *
     * @param identifier 物品标识符
     * @param player 玩家对象（可选）
     * @return 物品实例，失败返回 null
     */
    fun getItemFromBase(identifier: String, player: Player? = null): ItemStack? {
        return ItemBaseProviders.getItem(identifier, player)
    }

    /**
     * 应用配置到物品构建器
     *
     * 使用注册表模式而不是 when 语句，消除特殊情况堆积
     */
    @Suppress("UNCHECKED_CAST")
    private fun applyConfig(builder: ItemBuilder, config: Map<String, Any?>) {
        config.forEach { (key, value) ->
            // 从注册表中查找并执行对应的处理器
            configAppliers[key]?.invoke(builder, value)
        }
    }

    /**
     * 应用材质
     *
     * 支持字符串和直接值，例如：
     * - material: DIAMOND_SWORD
     * - material: "DIAMOND_SWORD"
     * - material: "%custom_material%"
     */
    private fun applyMaterial(builder: ItemBuilder, value: Any?) {
        val materialName = value?.toString()?.uppercase(Locale.getDefault()) ?: return
        if (materialName.isEmpty() || materialName.contains(':')) return // 空值或 itembase 格式，跳过
        try {
            builder.material = Material.valueOf(materialName)
        } catch (e: IllegalArgumentException) {
            // 忽略无效材质
        }
    }

    /**
     * 应用 Lore
     */
    private fun applyLore(builder: ItemBuilder, lore: List<String>) {
        builder.lore.clear()
        builder.lore.addAll(lore)
    }

    /**
     * 应用 CustomModelData（版本兼容）
     *
     * 支持：
     * - 1.7-1.12：不支持，静默忽略
     * - 1.13-1.21.3：使用 setCustomModelData(int)
     * - 1.21.4+：使用 CustomModelDataComponent
     */
    private fun applyCustomModelData(builder: ItemBuilder, value: Any?) {

        // 检查版本支持
        if (!ItemMetaCapabilities.SUPPORTS_CUSTOM_MODEL_DATA) return

        // 解析配置值
        val data = CustomModelDataValue.from(value) ?: return

        // 对于旧版 API，直接使用 builder.customModelData
        if (!ItemMetaCapabilities.SUPPORTS_ADVANCED_CUSTOM_MODEL_DATA) {
            when (data) {
                is CustomModelDataValue.Simple -> builder.customModelData = data.value
                is CustomModelDataValue.Component -> {
                    // 降级：只使用第一个 color 值
                    data.colors.firstOrNull()?.let { builder.customModelData = it }
                }
            }
            return
        }

        // 对于新版 API，存储数据以便后处理
        pendingCustomModelData.set(data)
    }

    /**
     * 应用待处理的 CustomModelData（新版 API）
     */
    private fun applyPendingCustomModelData(item: ItemStack) {
        val data = pendingCustomModelData.get() ?: return
        pendingCustomModelData.remove()

        val strategy = CustomModelDataStrategy.Companion.current ?: return
        item.modifyMeta<ItemMeta> {
            strategy.apply(this, data)
        }
    }

    /**
     * 应用 Unbreakable（版本兼容）
     *
     * 1.10 及以下不支持，静默忽略
     * 支持字符串类型：unbreakable: "true" 或 unbreakable: true
     */
    private fun applyUnbreakable(builder: ItemBuilder, value: Any?) {
        if (!ItemMetaCapabilities.SUPPORTS_UNBREAKABLE) return

        val unbreakable = when (value) {
            is Boolean -> value
            is String -> value.toBooleanStrictOrNull() ?: return
            else -> return
        }
        builder.isUnbreakable = unbreakable
    }

    /**
     * 应用附魔（列表格式）
     *
     * 支持格式：
     * enchants:
     *   - "sharpness:5"
     *   - "unbreaking:3"
     */
    private fun applyEnchantments(builder: ItemBuilder, enchantments: List<*>) {
        enchantments.forEach { entry ->
            val str = entry?.toString() ?: return@forEach
            val colon = str.lastIndexOf(':')
            if (colon < 1) return@forEach
            val name = str.substring(0, colon)
            val level = str.substring(colon + 1).toIntOrNull() ?: return@forEach
            val enchantment = Enchantment.getByKey(NamespacedKey.minecraft(name)) ?: return@forEach
            builder.enchants[enchantment] = level
        }
    }

    /**
     * 应用附魔（Map 格式，向后兼容）
     */
    private fun applyEnchantments(builder: ItemBuilder, enchantments: Map<String, Any>) {
        enchantments.forEach { (name, level) ->
            val enchantment = Enchantment.getByKey(NamespacedKey.minecraft(name)) ?: return@forEach
            val enchantLevel = level.toString().toIntOrNull() ?: return@forEach
            builder.enchants[enchantment] = enchantLevel
        }
    }

    /**
     * 应用头颅材质
     */
    private fun applyTexture(builder: ItemBuilder, texture: Map<String, Any>) {
        texture.forEach { (key, value) ->
            when (key) {
                "name" -> builder.skullOwner = value as? String ?: return@forEach
                "value" -> builder.skullTexture = SkullTexture(value.toString(), UUID.randomUUID())
            }
        }
    }

    /**
     * 应用颜色（16进制转RGB，用于皮革装备）
     */
    private fun applyColor(builder: ItemBuilder, value: Any?) {
        val colorStr = value?.toString() ?: return
        if (!colorStr.startsWith("#") || colorStr.length != 7) return

        try {
            val r = colorStr.substring(1, 3).toInt(16)
            val g = colorStr.substring(3, 5).toInt(16)
            val b = colorStr.substring(5, 7).toInt(16)
            builder.color = Color.fromRGB(r, g, b)
        } catch (e: NumberFormatException) {
            // 忽略无效颜色
        }
    }

    /**
     * 应用发光效果
     */
    private fun applyShiny(builder: ItemBuilder, value: Any?) {
        if (value?.toString()?.toBoolean() == true) {
            builder.shiny()
        }
    }

    /**
     * 应用物品标志（隐藏信息）
     *
     * 支持：1.8+
     */
    private fun applyItemFlags(builder: ItemBuilder, flags: List<*>) {
        if (!ItemMetaCapabilities.SUPPORTS_ITEM_FLAGS) return

        flags.forEach { flag ->
            val flagName = flag.toString().uppercase(Locale.getDefault())
            try {
                val itemFlag = ItemFlag.valueOf(flagName)
                builder.flags.add(itemFlag)
            } catch (e: IllegalArgumentException) {
                // 忽略无效标志
            }
        }
    }

    /**
     * 应用耐久度损坏值
     *
     * 支持：1.7+
     */
    private fun applyDamage(builder: ItemBuilder, value: Any?) {
        val damage = value.toString().toIntOrNull() ?: return
        if (damage < 0) return

        builder.damage = damage
    }

    /**
     * 应用属性修饰符
     *
     * 支持：1.9+
     * TODO: 需要后处理实现
     */
    private fun applyAttributeModifiers(builder: ItemBuilder, modifiers: List<*>) {
        // 暂不支持，需要在 ItemStack 上后处理
    }

    /**
     * 应用药水效果
     *
     * 支持：1.7+
     * TODO: 需要后处理实现
     */
    private fun applyPotionEffects(builder: ItemBuilder, effects: List<*>) {
        // 暂不支持，需要在 ItemStack 上后处理
    }

    /**
     * 应用药水颜色
     *
     * 支持：1.11+
     * TODO: 需要后处理实现
     */
    private fun applyPotionColor(builder: ItemBuilder, value: Any?) {
        // 暂不支持，需要在 ItemStack 上后处理
    }

    /**
     * 替换配置中的占位符（递归处理嵌套结构）
     *
     * 支持：
     * - String: 直接替换
     * - List: 递归处理每个元素
     * - Map: 递归处理每个值
     * - 其他类型: 保持不变
     *
     * 优势：
     * - 保持原始类型（Int 保持为 Int，Boolean 保持为 Boolean）
     * - 处理任意深度的嵌套结构
     * - 无需序列化/反序列化，性能更好
     */
    @Suppress("UNCHECKED_CAST")
    private fun replacePlaceholders(config: Map<String, Any?>, player: Player): Map<String, Any?> {
        return config.mapValues { (_, value) -> replacePlaceholderValue(value, player) }
    }

    @Suppress("UNCHECKED_CAST")
    private fun replacePlaceholders(config: Map<String, Any?>): Map<String, Any?> {
        return config.mapValues { (_, value) -> replacePlaceholderValue(value) }
    }

    @Suppress("UNCHECKED_CAST")
    private fun replacePlaceholderValue(value: Any?): Any? {
        return when (value) {
            is String -> PlaceholderContext.replace(value.replacePlaceholder())
            is Map<*, *> -> (value as Map<String, Any?>).mapValues { (_, v) ->
                replacePlaceholderValue(v)
            }
            is List<*> -> value.map { replacePlaceholderValue(it) }
            else -> value
        }
    }

    /**
     * 递归替换单个值中的占位符
     */
    @Suppress("UNCHECKED_CAST")
    private fun replacePlaceholderValue(value: Any?, player: Player): Any? {
        return when (value) {
            is String -> PlaceholderContext.replace(value.replacePlaceholder(player))
            is Map<*, *> -> (value as Map<String, Any?>).mapValues { (_, v) ->
                replacePlaceholderValue(v, player)
            }
            is List<*> -> value.map { replacePlaceholderValue(it, player) }
            else -> value
        }
    }

    /**
     * 应用隐藏工具提示（1.20.5+）
     */
    private fun applyHideTooltip(builder: ItemBuilder, value: Any?) {
        if (!ItemMetaCapabilities.SUPPORTS_HIDE_TOOLTIP) return

        val hide = when (value) {
            is Boolean -> value
            is String -> value.toBooleanStrictOrNull() ?: return
            else -> return
        }
        builder.isHideTooltip = hide
    }

    /**
     * 应用最大堆叠数量（1.20.5+）
     * TODO: 需要后处理实现
     */
    private fun applyMaxStackSize(builder: ItemBuilder, value: Any?) {
        // 暂不支持，需要在 ItemStack 上后处理
    }

    /**
     * 应用稀有度（1.20.5+）
     * TODO: 需要后处理实现
     */
    private fun applyRarity(builder: ItemBuilder, value: Any?) {
        // 暂不支持，需要在 ItemStack 上后处理
    }

    /**
     * 应用食物属性（1.20.5+）
     * TODO: 需要后处理实现
     */
    private fun applyFood(builder: ItemBuilder, foodData: Map<String, Any>) {
        // 暂不支持，需要在 ItemStack 上后处理
    }

    /**
     * 应用工具属性（1.20.5+）
     * TODO: 需要后处理实现
     */
    private fun applyTool(builder: ItemBuilder, toolData: Map<String, Any>) {
        // 暂不支持，需要在 ItemStack 上后处理
    }

    /**
     * 应用工具提示样式（1.21.2+）
     *
     * 支持格式：
     * - tooltipStyle: "minecraft:default"
     * - tooltipStyle: "custom:style"
     */
    private fun applyTooltipStyle(builder: ItemBuilder, value: Any?) {
        if (!ItemMetaCapabilities.SUPPORTS_TOOLTIP_STYLE) return

        val styleStr = value?.toString() ?: return
        val key = NamespacedKey.fromString(styleStr) ?: return
        builder.tooltipStyle = key
    }

    /**
     * 应用物品模型（1.21.4+）
     *
     * 支持格式：
     * - itemModel: "minecraft:diamond_sword"
     * - itemModel: "mypack:custom_sword"
     *
     * 引用资源包中的模型文件：/assets/<namespace>/items/<path>.json
     */
    private fun applyItemModel(builder: ItemBuilder, value: Any?) {
        if (!ItemMetaCapabilities.SUPPORTS_ITEM_MODEL) return

        val modelStr = value?.toString() ?: return
        val key = NamespacedKey.fromString(modelStr) ?: return
        builder.itemModel = key
    }

    /**
     * 序列化物品到 Base64 字符串
     */
    fun ItemStack.itemstackToString(): String {
        this.type.name
        return Base64.getEncoder().encodeToString(serializeToByteArray())
    }

    /**
     * 从 Base64 字符串反序列化物品
     */
    fun String.stringToItemstack(): ItemStack {
        return Base64.getDecoder().decode(this).deserializeToItemStack()
    }

}