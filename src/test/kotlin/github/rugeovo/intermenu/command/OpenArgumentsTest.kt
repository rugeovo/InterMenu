package github.rugeovo.intermenu.command

import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test

class OpenArgumentsTest {
    @Test
    fun `self or explicit player with repeated arguments`() {
        assertEquals(OpenArguments(null, emptyMap()), OpenArguments.parse(""))
        assertEquals(OpenArguments("Steve", emptyMap()), OpenArguments.parse("Steve"))
        assertEquals(OpenArguments(null, mapOf("page" to "2")), OpenArguments.parse("with page 1 with page 2"))
        assertEquals(OpenArguments("Alex", mapOf("key" to "with", "page" to "2")),
            OpenArguments.parse("Alex   with key with WITH page 2"))
    }

    @Test
    fun `incomplete and stray arguments are rejected`() {
        for (tail in listOf("with", "with key", "Alex junk", "Alex with page 1 extra", "with x a with b")) {
            assertNull(OpenArguments.parse(tail), tail)
        }
    }
}
