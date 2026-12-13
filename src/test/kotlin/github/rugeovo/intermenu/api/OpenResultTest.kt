package github.rugeovo.intermenu.api

import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test

class OpenResultTest {
    @Test
    fun `a rejected open has no session and cannot advertise success`() {
        for (status in OpenResult.Status.values()) {
            if (status == OpenResult.Status.OPENED) {
                assertThrows(IllegalArgumentException::class.java) { OpenResult.rejected(status) }
            } else {
                val result = OpenResult.rejected(status)
                assertEquals(status, result.status)
                assertFalse(result.isOpened)
                assertFalse(result.session.isPresent)
            }
        }
    }
}
