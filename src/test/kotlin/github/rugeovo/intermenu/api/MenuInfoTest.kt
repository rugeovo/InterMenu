package github.rugeovo.intermenu.api

import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test

class MenuInfoTest {
    @Test
    fun `metadata does not expose live menu lists`() {
        val layout = mutableListOf("S")
        val commands = mutableListOf("demo")
        val info = MenuInfo("example", "Title", layout, commands)
        layout.clear()
        commands.clear()
        assertEquals(listOf("S"), info.layout)
        assertEquals(listOf("demo"), info.commands)
        assertThrows(UnsupportedOperationException::class.java) { info.commands.clear() }
        assertThrows(UnsupportedOperationException::class.java) { info.layout.add("T") }
    }
}
