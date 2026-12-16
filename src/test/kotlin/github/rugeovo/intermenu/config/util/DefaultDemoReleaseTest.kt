package github.rugeovo.intermenu.config.util

import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.io.File

class DefaultDemoReleaseTest {
    @Test
    fun `enabling examples after first start fills both directories without replacing edits`(@TempDir root: File) {
        val menus = root.resolve("menus")
        val functions = root.resolve("functions")
        DefaultDemoRelease.releaseDirectoryIfEmpty("starter/ch/menus", menus)
        menus.resolve("main.yml").writeText("local main")
        functions.mkdirs()
        functions.resolve("players.yml").writeText("local functions")
        fun install() {
            DefaultDemoRelease.installMissing("defaults/ch/menus", menus, byMenuId = true)
            DefaultDemoRelease.installMissing("defaults/ch/functions", functions)
        }
        install()
        val shop = menus.resolve("shop/shop.yml")
        assertTrue(shop.isFile)
        shop.writeText("local shop")
        assertTrue(menus.resolve("shop/buy.yml").delete())
        install()
        assertEquals(11, menus.walkTopDown().count { it.extension == "yml" })
        assertEquals(7, functions.walkTopDown().count { it.extension == "yml" })
        assertEquals("local main", menus.resolve("main.yml").readText())
        assertEquals("local shop", shop.readText())
        assertEquals("local functions", functions.resolve("players.yml").readText())
    }

    @Test
    fun `empty subdirectories and moved menu IDs do not block other examples`(@TempDir menus: File) {
        menus.resolve("shop").mkdirs()
        menus.resolve("shop.yml").writeText("custom")
        DefaultDemoRelease.installMissing("defaults/en/menus", menus, byMenuId = true)
        assertFalse(menus.resolve("shop/shop.yml").exists())
        assertTrue(menus.resolve("shop/buy.yml").isFile)
        assertEquals(11, menus.walkTopDown().count { it.extension == "yml" })
    }

    @Test
    fun `default release preserves an existing menu folder`(@TempDir root: File) {
        val menus = root.resolve("menus")
        DefaultDemoRelease.releaseDirectoryIfEmpty("defaults/ch/menus", menus)
        val shop = menus.resolve("shop/shop.yml")
        assertTrue(shop.isFile)
        shop.writeText("local")
        DefaultDemoRelease.releaseDirectoryIfEmpty("defaults/en/menus", menus)
        assertEquals("local", shop.readText())
        assertEquals(11, menus.walkTopDown().count { it.extension == "yml" })
    }
}
