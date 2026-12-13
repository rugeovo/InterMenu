package github.rugeovo.intermenu.item

import github.rugeovo.intermenu.item.meta.CustomModelDataStrategy
import github.rugeovo.intermenu.item.meta.CustomModelDataValue
import github.rugeovo.intermenu.item.meta.ItemMetaCapabilities
import org.bukkit.Color
import org.bukkit.NamespacedKey
import org.bukkit.enchantments.Enchantment
import org.bukkit.inventory.ItemFlag
import org.bukkit.inventory.ItemStack
import org.bukkit.inventory.meta.ItemMeta
import taboolib.platform.util.ItemBuilder
import taboolib.platform.util.SkullTexture
import taboolib.platform.util.isNotAir
import taboolib.platform.util.modifyMeta
import java.util.UUID

/** 一次构建只读取本次解析好的属性。未配置的字段沿用物品库提供的值。 */
internal class ItemDisplay(private val values: Map<String, Any?>) {
    fun applyTo(builder: ItemBuilder): ItemStack = with(builder) {
        values["name"]?.let { name = it.toString() }
        (values["lore"] as? List<*>)?.let { lines ->
            lore.clear()
            lore.addAll(lines.map { it.toString() })
        }
        integer("amount")?.let { amount = it }
        integer("damage")?.takeIf { it >= 0 }?.let { damage = it }
        val rgb = values["color"]?.toString()
        if (rgb != null && rgb.length == 7 && rgb.startsWith('#')) {
            rgb.drop(1).toIntOrNull(16)?.takeIf { it >= 0 }?.let { color = Color.fromRGB(it) }
        }
        (values["texture"] as? Map<*, *>)?.let { texture ->
            texture["name"]?.let { skullOwner = it.toString() }
            texture["value"]?.let { skullTexture = SkullTexture(it.toString(), UUID.randomUUID()) }
        }
        applyEnchantments(this)
        if (boolean("shiny") == true) shiny()
        if (ItemMetaCapabilities.SUPPORTS_ITEM_FLAGS) {
            (values["itemFlags"] as? List<*>)?.forEach { flag ->
                ItemFlag.values().firstOrNull { it.name.equals(flag.toString(), true) }?.let(flags::add)
            }
        }
        if (ItemMetaCapabilities.SUPPORTS_UNBREAKABLE) boolean("unbreakable")?.let { isUnbreakable = it }
        if (ItemMetaCapabilities.SUPPORTS_HIDE_TOOLTIP) boolean("hideTooltip")?.let { isHideTooltip = it }
        if (ItemMetaCapabilities.SUPPORTS_TOOLTIP_STYLE) key("tooltipStyle")?.let { tooltipStyle = it }
        if (ItemMetaCapabilities.SUPPORTS_ITEM_MODEL) key("itemModel")?.let { itemModel = it }
        colored()
        val model = CustomModelDataValue.from(values["customModelData"])
        val strategy = CustomModelDataStrategy.current
        if (model != null && strategy != null) {
            finishing = { item ->
                if (item.isNotAir()) item.modifyMeta<ItemMeta> { strategy.apply(this, model) }
            }
        }
        build()
    }

    @Suppress("DEPRECATION") // 兼容尚未支持 Registry.ENCHANTMENT 的服务端。
    private fun applyEnchantments(builder: ItemBuilder) {
        fun add(name: String, value: Any?) {
            val level = value?.toString()?.toIntOrNull() ?: return
            val key = NamespacedKey.fromString(name.lowercase()) ?: return
            val enchantment = Enchantment.getByKey(key) ?: return
            builder.enchants[enchantment] = level
        }
        when (val enchants = values["enchants"]) {
            is Map<*, *> -> enchants.forEach { (name, value) -> add(name.toString(), value) }
            is List<*> -> enchants.forEach {
                val entry = it.toString()
                if (':' in entry) add(entry.substringBeforeLast(':'), entry.substringAfterLast(':'))
            }
        }
    }

    private fun integer(key: String) = values[key]?.toString()?.toIntOrNull()
    private fun boolean(key: String) = values[key]?.toString()?.lowercase()?.toBooleanStrictOrNull()
    private fun key(key: String) = values[key]?.toString()?.let { NamespacedKey.fromString(it) }
}
