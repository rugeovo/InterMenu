package github.rugeovo.intermenu.item.meta

sealed class CustomModelDataValue {
    data class Simple(val value: Int) : CustomModelDataValue()

    data class Component(
        val colors: List<Int> = emptyList(),
        val floats: List<Float> = emptyList(),
        val flags: List<Boolean> = emptyList(),
        val strings: List<String> = emptyList()
    ) : CustomModelDataValue()

    internal fun asComponent(): Component = when (this) {
        is Simple -> Component(floats = listOf(value.toFloat()))
        is Component -> this
    }

    companion object {
        fun from(value: Any?): CustomModelDataValue? = when (value) {
            is Number -> Simple(value.toInt())
            is String -> value.toIntOrNull()?.let(::Simple)
            is Map<*, *> -> Component(
                colors = value.list("colors").mapNotNull {
                    val color = if (it is Number) it.toInt() else it.toString().toIntOrNull()
                    color?.takeIf { rgb -> rgb in 0..0xFFFFFF }
                },
                floats = value.list("floats").mapNotNull { it.toString().toFloatOrNull()?.takeIf(Float::isFinite) },
                flags = value.list("flags").mapNotNull { it.toString().toBooleanStrictOrNull() },
                strings = value.list("strings").mapNotNull { it?.toString() }
            )
            else -> null
        }

        private fun Map<*, *>.list(key: String) = (this[key] as? List<*>).orEmpty()
    }
}
