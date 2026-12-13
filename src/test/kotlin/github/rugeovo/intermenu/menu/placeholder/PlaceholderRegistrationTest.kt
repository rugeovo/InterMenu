package github.rugeovo.intermenu.menu.placeholder

import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test

class PlaceholderRegistrationTest {
    @Test
    fun `duplicate registration does not overwrite and stale removal cannot delete another provider`() {
        val key = "test_registration"
        val remove = PlaceholderMethods.registerOwned(key) { "original" }
        assertThrows(IllegalArgumentException::class.java) { PlaceholderMethods.registerOwned(key) { "other" } }
        assertEquals("original", PlaceholderMethods.execute(key, ""))
        remove()
        val release = PlaceholderMethods.registerOwned(key) { "replacement" }
        remove()
        assertEquals("replacement", PlaceholderMethods.execute(key, ""))
        release()
        assertFalse(PlaceholderMethods.hasMethod(key))
    }
}
