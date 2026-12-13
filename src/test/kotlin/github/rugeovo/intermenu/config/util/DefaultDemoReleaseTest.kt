package github.rugeovo.intermenu.config.util

import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.io.File

class DefaultDemoReleaseTest {
    @Test
    fun `default release preserves an existing menu folder`(@TempDir root: File) {
        val menus = root.resolve("menus")
        DefaultDemoRelease.releaseDirectoryIfEmpty("defaults/ch/menus", menus)
        val shop = menus.resolve("shop/shop.yml")
        assertTrue(shop.isFile)
        shop.writeText("local")
        DefaultDemoRelease.releaseDirectoryIfEmpty("defaults/en/menus", menus)
        assertEquals("local", shop.readText())
        assertEquals(9, menus.walkTopDown().count { it.extension == "yml" })
    }
}
