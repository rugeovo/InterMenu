package github.rugeovo.intermenu.menu.script

import java.util.concurrent.CompletableFuture
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test

class ImmediateValueTest {
    @Test
    fun `synchronous expression never waits for an unfinished future`() {
        val pending = CompletableFuture<Any?>()
        assertThrows(IllegalStateException::class.java) { pending.immediateValue() }
        pending.complete("ready")
        assertEquals("ready", pending.immediateValue())
    }
}
