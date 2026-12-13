package github.rugeovo.intermenu.item.meta

import org.bukkit.inventory.meta.ItemMeta
import taboolib.module.nms.MinecraftVersion

/** 以服务端实际提供的方法为准，兼容回移部分 API 的分支。 */
object ItemMetaCapabilities {
    private fun supports(name: String, vararg parameters: Class<*>): Boolean = try {
        ItemMeta::class.java.getMethod(name, *parameters)
        true
    } catch (_: NoSuchMethodException) {
        false
    }

    val SUPPORTS_CUSTOM_MODEL_DATA = supports("hasCustomModelData")
    val SUPPORTS_ADVANCED_CUSTOM_MODEL_DATA = supports("getCustomModelDataComponent")
    val SUPPORTS_UNBREAKABLE = supports("setUnbreakable", java.lang.Boolean.TYPE)
    val SUPPORTS_ITEM_FLAGS = supports("getItemFlags")
    val SUPPORTS_HIDE_TOOLTIP = supports("isHideTooltip")
    val SUPPORTS_TOOLTIP_STYLE = supports("getTooltipStyle")
    val SUPPORTS_ITEM_MODEL = supports("getItemModel")
    val VERSION_ID: Int get() = MinecraftVersion.versionId

    fun isVersion(min: Int, max: Int = Int.MAX_VALUE): Boolean = VERSION_ID in min..max
    fun isModern(): Boolean = VERSION_ID >= 11300
    fun isLegacy(): Boolean = !isModern()
}
