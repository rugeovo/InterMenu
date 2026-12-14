package github.rugeovo.intermenu.defaults

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.yaml.snakeyaml.Yaml
import java.io.File

class BundledLanguageTest {
    private fun messages(language: String): Map<String, String> {
        val file = File("src/main/resources/defaults/$language/lang.yml")
        val root = file.reader().use { Yaml().load<Map<*, *>>(it) }
        val entries = mutableMapOf<String, String>()
        fun collect(section: Map<*, *>, prefix: String) {
            section.forEach { (name, value) ->
                if (value is Map<*, *>) collect(value, "$prefix$name.")
                else entries["$prefix$name"] = value as String
            }
        }
        collect(root, "")
        return entries
    }

    @Test
    fun `both languages share the logo palette and message parameters`() {
        val ch = messages("ch")
        val en = messages("en")
        val palette = ch.filterKeys { it.startsWith("colors.") }
        assertEquals("&{#36E6B2}", palette["colors.accent"])
        assertEquals("&{#EFF5F4}", palette["colors.text"])
        assertEquals(palette, en.filterKeys { it.startsWith("colors.") })
        val colors = palette.keys.map { it.substringAfter('.') }.toSet()
        val token = Regex("""\{([a-zA-Z]+)}""")
        fun parameters(message: String) = token.findAll(message).map { it.groupValues[1] }.toSet() - colors
        assertEquals(ch.keys, en.keys)
        for ((path, message) in ch) {
            assertEquals(parameters(message), parameters(en.getValue(path)), path)
        }
    }
}
