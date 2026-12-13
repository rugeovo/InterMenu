package github.rugeovo.intermenu.item.meta

import org.bukkit.Color
import org.bukkit.inventory.meta.ItemMeta

sealed class CustomModelDataStrategy {
    abstract fun apply(meta: ItemMeta, data: CustomModelDataValue)

    object Legacy : CustomModelDataStrategy() {
        @Suppress("DEPRECATION") // 旧服务端没有组件 API。
        override fun apply(meta: ItemMeta, data: CustomModelDataValue) {
            val value = when (data) {
                is CustomModelDataValue.Simple -> data.value
                is CustomModelDataValue.Component -> data.floats.firstOrNull()?.toInt() ?: data.colors.firstOrNull()
            }
            if (value != null) meta.setCustomModelData(value)
        }
    }

    /** 新 API 返回的是组件副本，修改后必须通过 setter 写回。 */
    object Modern : CustomModelDataStrategy() {
        override fun apply(meta: ItemMeta, data: CustomModelDataValue) {
            val component = meta.customModelDataComponent
            val values = data.asComponent()
            if (values.colors.isNotEmpty()) component.colors = values.colors.map { Color.fromRGB(it) }
            if (values.floats.isNotEmpty()) component.floats = values.floats
            if (values.flags.isNotEmpty()) component.flags = values.flags
            if (values.strings.isNotEmpty()) component.strings = values.strings
            meta.setCustomModelDataComponent(component)
        }
    }

    companion object {
        val current: CustomModelDataStrategy? = when {
            ItemMetaCapabilities.SUPPORTS_ADVANCED_CUSTOM_MODEL_DATA -> Modern
            ItemMetaCapabilities.SUPPORTS_CUSTOM_MODEL_DATA -> Legacy
            else -> null
        }
    }
}
