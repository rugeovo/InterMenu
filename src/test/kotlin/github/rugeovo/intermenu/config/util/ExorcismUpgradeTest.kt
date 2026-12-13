package github.rugeovo.intermenu.config.util

import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.io.File

class ExorcismUpgradeTest {
    @Test
    fun `missing and customized functions stay untouched`(@TempDir root: File) {
        assertFalse(ExorcismUpgrade.apply(root))
        val file = root.resolve("Exorcism/ExorcismFun.yml")
        file.parentFile.mkdirs()
        val custom = "functions: |-\n  function extractEnchantments() { return false; }\n"
        file.writeText(custom)
        assertFalse(ExorcismUpgrade.apply(root))
        assertEquals(custom, file.readText())
        assertFalse(root.resolve("Exorcism/ExorcismFun.yml.bak").exists())
    }
}
