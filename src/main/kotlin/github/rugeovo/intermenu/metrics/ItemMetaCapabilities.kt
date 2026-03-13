package github.rugeovo.intermenu.metrics

import org.bukkit.inventory.meta.ItemMeta
import taboolib.module.nms.MinecraftVersion

/**
 * 物品元数据能力检测
 *
 * 在类加载时检测一次，避免运行时重复检测或 try-catch
 * 这是正确的版本兼容做法 - 参考 XSeries 的实现
 */
object ItemMetaCapabilities {

    /**
     * 是否支持 CustomModelData（1.13+）
     */
    val SUPPORTS_CUSTOM_MODEL_DATA: Boolean

    /**
     * 是否支持高级 CustomModelData 组件（1.21.4+）
     * 新 API 包含 colors, floats, flags, strings
     */
    val SUPPORTS_ADVANCED_CUSTOM_MODEL_DATA: Boolean

    /**
     * 是否支持 Unbreakable（1.11+）
     */
    val SUPPORTS_UNBREAKABLE: Boolean

    /**
     * 是否支持 ItemFlags（1.8+）
     */
    val SUPPORTS_ITEM_FLAGS: Boolean

    /**
     * 是否支持 HideTooltip（1.20.5+）
     */
    val SUPPORTS_HIDE_TOOLTIP: Boolean

    /**
     * 是否支持 TooltipStyle（1.21.2+）
     */
    val SUPPORTS_TOOLTIP_STYLE: Boolean

    /**
     * 是否支持 ItemModel（1.21.4+）
     */
    val SUPPORTS_ITEM_MODEL: Boolean

    /**
     * 当前 Minecraft 版本 ID
     * 格式：1.21.1 -> 12101
     */
    val VERSION_ID: Int = MinecraftVersion.versionId

    init {
        // 检测 CustomModelData 支持
        var supportsCustomModelData = false
        var supportsAdvancedCustomModelData = false

        try {
            ItemMeta::class.java.getDeclaredMethod("hasCustomModelData")
            supportsCustomModelData = true
        } catch (e: NoSuchMethodException) {
            // 1.12 及以下不支持
        }

        try {
            ItemMeta::class.java.getDeclaredMethod("getCustomModelDataComponent")
            supportsAdvancedCustomModelData = true
        } catch (e: NoSuchMethodException) {
            // 1.21.3 及以下不支持
        }

        SUPPORTS_CUSTOM_MODEL_DATA = supportsCustomModelData
        SUPPORTS_ADVANCED_CUSTOM_MODEL_DATA = supportsAdvancedCustomModelData

        // 检测 Unbreakable 支持（1.11+）
        var supportsUnbreakable = false
        try {
            ItemMeta::class.java.getDeclaredMethod("setUnbreakable", Boolean::class.java)
            supportsUnbreakable = true
        } catch (e: NoSuchMethodException) {
            // 1.10 及以下不支持
        }
        SUPPORTS_UNBREAKABLE = supportsUnbreakable

        // 检测 ItemFlags 支持（1.8+）
        var supportsItemFlags = false
        try {
            Class.forName("org.bukkit.inventory.ItemFlag")
            supportsItemFlags = true
        } catch (e: ClassNotFoundException) {
            // 1.7 及以下不支持
        }
        SUPPORTS_ITEM_FLAGS = supportsItemFlags

        // 检测 HideTooltip 支持（1.20.5+）
        var supportsHideTooltip = false
        try {
            ItemMeta::class.java.getDeclaredMethod("isHideTooltip")
            supportsHideTooltip = true
        } catch (e: NoSuchMethodException) {
            // 1.20.4 及以下不支持
        }
        SUPPORTS_HIDE_TOOLTIP = supportsHideTooltip

        // 检测 TooltipStyle 支持（1.21.2+）
        var supportsTooltipStyle = false
        try {
            ItemMeta::class.java.getDeclaredMethod("getTooltipStyle")
            supportsTooltipStyle = true
        } catch (e: NoSuchMethodException) {
            // 1.21.1 及以下不支持
        }
        SUPPORTS_TOOLTIP_STYLE = supportsTooltipStyle

        // 检测 ItemModel 支持（1.21.4+）
        var supportsItemModel = false
        try {
            ItemMeta::class.java.getDeclaredMethod("getItemModel")
            supportsItemModel = true
        } catch (e: NoSuchMethodException) {
            // 1.21.3 及以下不支持
        }
        SUPPORTS_ITEM_MODEL = supportsItemModel
    }

    /**
     * 版本范围检查
     */
    fun isVersion(min: Int, max: Int = Int.MAX_VALUE): Boolean {
        return VERSION_ID in min..max
    }

    /**
     * 是否为高版本（1.13+）
     */
    fun isModern(): Boolean = VERSION_ID >= 11300

    /**
     * 是否为旧版本（1.12-）
     */
    fun isLegacy(): Boolean = VERSION_ID < 11300
}