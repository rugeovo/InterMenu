package github.rugeovo.intermenu.metrics

import org.bukkit.inventory.meta.ItemMeta

/**
 * CustomModelData 应用策略
 *
 * 根据版本选择正确的 API
 */
sealed class CustomModelDataStrategy {

    abstract fun apply(meta: ItemMeta, data: CustomModelDataValue)

    /**
     * 旧版策略（1.13-1.21.3）
     * 使用 setCustomModelData(int)
     */
    object Legacy : CustomModelDataStrategy() {
        override fun apply(meta: ItemMeta, data: CustomModelDataValue) {
            val value = when (data) {
                is CustomModelDataValue.Simple -> data.value
                is CustomModelDataValue.Component -> {
                    // 新版数据在旧版本上降级：只使用第一个整数
                    data.colors.firstOrNull() ?: return
                }
            }
            meta.setCustomModelData(value)
        }
    }

    /**
     * 新版策略（1.21.4+）
     * 使用 CustomModelDataComponent（通过反射）
     */
    object Modern : CustomModelDataStrategy() {
        private val getComponentMethod by lazy {
            ItemMeta::class.java.getDeclaredMethod("getCustomModelDataComponent")
        }

        override fun apply(meta: ItemMeta, data: CustomModelDataValue) {
            try {
                // 通过反射获取 CustomModelDataComponent
                val component = getComponentMethod.invoke(meta)
                val componentClass = component.javaClass

                when (data) {
                    is CustomModelDataValue.Simple -> {
                        // 旧版数据在新版本上升级：放入 colors 列表
                        val setColorsMethod = componentClass.getDeclaredMethod("setColors", List::class.java)
                        setColorsMethod.invoke(component, listOf(data.value))
                    }
                    is CustomModelDataValue.Component -> {
                        if (data.colors.isNotEmpty()) {
                            val setColorsMethod = componentClass.getDeclaredMethod("setColors", List::class.java)
                            setColorsMethod.invoke(component, data.colors)
                        }
                        if (data.floats.isNotEmpty()) {
                            val setFloatsMethod = componentClass.getDeclaredMethod("setFloats", List::class.java)
                            setFloatsMethod.invoke(component, data.floats)
                        }
                        if (data.flags.isNotEmpty()) {
                            val setFlagsMethod = componentClass.getDeclaredMethod("setFlags", List::class.java)
                            setFlagsMethod.invoke(component, data.flags)
                        }
                        if (data.strings.isNotEmpty()) {
                            val setStringsMethod = componentClass.getDeclaredMethod("setStrings", List::class.java)
                            setStringsMethod.invoke(component, data.strings)
                        }
                    }
                }
            } catch (e: Exception) {
                // 反射失败，静默忽略
            }
        }
    }

    companion object {
        /**
         * 根据当前版本选择策略
         */
        val current: CustomModelDataStrategy? = when {
            ItemMetaCapabilities.SUPPORTS_ADVANCED_CUSTOM_MODEL_DATA -> Modern
            ItemMetaCapabilities.SUPPORTS_CUSTOM_MODEL_DATA -> Legacy
            else -> null // 1.12 及以下不支持
        }
    }
}