package github.rugeovo.intermenu.metrics

/**
 * CustomModelData 值的抽象表示
 *
 * 支持两种格式：
 * - 旧版（1.13-1.21.3）：单个整数
 * - 新版（1.21.4+）：包含 colors, floats, flags, strings 的组件
 */
sealed class CustomModelDataValue {

    /**
     * 简单整数值（旧版 API）
     */
    data class Simple(val value: Int) : CustomModelDataValue()

    /**
     * 组件值（新版 API）
     */
    data class Component(
        val colors: List<Int> = emptyList(),
        val floats: List<Float> = emptyList(),
        val flags: List<Boolean> = emptyList(),
        val strings: List<String> = emptyList()
    ) : CustomModelDataValue()

    companion object {
        /**
         * 从配置值创建
         * 支持：
         * - Int/Number: 转换为 Simple
         * - String: 尝试解析为 Int，转换为 Simple
         * - Map: 转换为 Component
         */
        fun from(value: Any?): CustomModelDataValue? {
            return when (value) {
                is Number -> Simple(value.toInt())
                is String -> value.toIntOrNull()?.let { Simple(it) }
                is Map<*, *> -> {
                    @Suppress("UNCHECKED_CAST")
                    val map = value as Map<String, Any?>
                    Component(
                        colors = (map["colors"] as? List<*>)?.mapNotNull {
                            when (it) {
                                is Number -> it.toInt()
                                is String -> it.toIntOrNull()
                                else -> null
                            }
                        } ?: emptyList(),
                        floats = (map["floats"] as? List<*>)?.mapNotNull {
                            when (it) {
                                is Number -> it.toFloat()
                                is String -> it.toFloatOrNull()
                                else -> null
                            }
                        } ?: emptyList(),
                        flags = (map["flags"] as? List<*>)?.mapNotNull {
                            when (it) {
                                is Boolean -> it
                                is String -> it.toBooleanStrictOrNull()
                                else -> null
                            }
                        } ?: emptyList(),
                        strings = (map["strings"] as? List<*>)?.mapNotNull { it?.toString() } ?: emptyList()
                    )
                }
                else -> null
            }
        }
    }
}