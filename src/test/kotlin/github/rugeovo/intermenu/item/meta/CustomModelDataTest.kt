package github.rugeovo.intermenu.item.meta

import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test

class CustomModelDataTest {
    @Test
    fun `legacy numbers occupy the first float channel`() {
        val value = requireNotNull(CustomModelDataValue.from("1001")).asComponent()
        assertEquals(listOf(1001f), value.floats)
        assertTrue(value.colors.isEmpty())
    }

    @Test
    fun `component channels keep types and discard invalid values`() {
        val value = CustomModelDataValue.from(mapOf(
            "colors" to listOf(0xFF0000, "65280", -1, 0x1000000),
            "floats" to listOf(1, "0.5", "NaN"),
            "flags" to listOf(true, "false", "unknown"),
            "strings" to listOf("sword", 4)
        ))
        assertEquals(CustomModelDataValue.Component(
            listOf(0xFF0000, 65280), listOf(1f, 0.5f), listOf(true, false), listOf("sword", "4")
        ), value)
    }
}
