package github.rugeovo.intermenu.menu.script

import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import java.util.concurrent.CompletableFuture
import java.util.concurrent.CompletionException

class ScriptCancellationTest {
    @Test
    fun `dependent futures propagate input cancellation without silencing script failures`() {
        val source = CompletableFuture<String>()
        val dependent = source.thenApply { it.length }
        source.cancel(false)
        assertTrue(isScriptCancellation(assertThrows(CompletionException::class.java) { dependent.join() }))
        assertFalse(isScriptCancellation(CompletionException(IllegalArgumentException("invalid"))))
    }
}
