package github.rugeovo.intermenu.config.reload

import java.io.File
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test

class ReloadScopeTest {
    private val data = File("data")
    private val settings = data.resolve("config.yml")
    private val menus = data.resolve("menus")

    @Test
    fun `manual reload and global configuration changes refresh all roots`() {
        for (changes in listOf(null, setOf(settings), setOf(data))) {
            val scope = ReloadScope(changes, settings)
            assertTrue(scope.global)
            assertTrue(scope.refreshWatches)
            assertNull(scope.updates)
        }
    }

    @Test
    fun `one menu save leaves sibling roots and registrations alone`() {
        val changes = setOf(menus.resolve("shop/buy.YML"))
        val scope = ReloadScope(changes, settings)
        assertFalse(scope.global)
        assertFalse(scope.refreshWatches)
        assertTrue(scope.affects(menus))
        assertFalse(scope.affects(data.resolve("menus-backup")))
        assertFalse(scope.affects(data.resolve("functions")))
        assertEquals(changes, scope.updates)
    }

    @Test
    fun `removed directory also invalidates nested watches`() {
        val scope = ReloadScope(setOf(menus), settings)
        assertTrue(scope.refreshWatches)
        assertTrue(scope.affects(menus.resolve("shop/buy.yml")))
        assertFalse(scope.affects(settings))
    }
}
