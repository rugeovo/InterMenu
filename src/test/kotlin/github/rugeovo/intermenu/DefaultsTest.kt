package github.rugeovo.intermenu

import github.rugeovo.intermenu.config.util.DefaultDemoRelease
import github.rugeovo.intermenu.javascript.JavaScriptRuntime
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import github.rugeovo.intermenu.menu.MenuParser
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.ValueSource
import org.openjdk.nashorn.api.scripting.NashornScriptEngineFactory
import org.yaml.snakeyaml.Yaml
import java.io.File

class DefaultsTest {
    class MenuVariables {
        private val variables = mutableMapOf<String, Any?>()
        fun setVar(key: String, value: Any?) { variables[key] = value }
        fun getVar(key: String) = variables[key]
    }

    private fun load(language: String, folder: String): List<Map<*, *>> {
        val root = File("src/main/resources/defaults/$language/$folder")
        return root.walkTopDown().filter { it.extension == "yml" }.sortedBy { it.path }.map { file ->
            file.reader().use { Yaml().load<Map<*, *>>(it) }
        }.toList()
    }

    @ParameterizedTest
    @ValueSource(strings = ["ch", "en"])
    fun `incomplete recipes never silently omit a material`(language: String) {
        val runtime = JavaScriptRuntime(NashornScriptEngineFactory().scriptEngine)
        runtime.install(load(language, "functions").map { requireNotNull(it["functions"]).toString() })
        val script = """
            var menu = {
                getItemFromBase: function(id) {
                    if (id === 'missing') return null
                    return { getType: function() { return { isAir: function() { return id === 'air' } } } }
                }
            }
            var result = utils.convertLayoutToIndexMap(rows, ingredients)
            result ? Object.keys(result).join(',') : null
        """.trimIndent()
        fun resolve(rows: Array<String>, second: String) = runtime.evaluate(
            script, mapOf("rows" to rows, "ingredients" to mapOf("A" to "diamond", "B" to second))
        )
        val recipe = arrayOf("AB ", "B  ", "  A")
        assertEquals("0,1,3,8", resolve(recipe, "stone"))
        assertNull(resolve(recipe, "missing"))
        assertNull(resolve(recipe, "air"))
        assertNull(resolve(arrayOf("A X", "   ", "   "), "stone"))
        assertNull(resolve(arrayOf("   ", "   ", "   "), "stone"))
        assertNull(resolve(arrayOf("A"), "stone"))
    }

    @ParameterizedTest
    @ValueSource(strings = ["ch", "en"])
    fun `demo actions come from the replaceable function library`(language: String) {
        val runtime = JavaScriptRuntime(NashornScriptEngineFactory().scriptEngine)
        val actions = "['buy','sell','extractEnchantments'].map(function(k) { return typeof utils[k] }).join(',')"
        runtime.install(load(language, "functions").map { requireNotNull(it["functions"]).toString() })
        assertEquals("function,function,function", runtime.evaluate(actions, emptyMap()))
        runtime.install(emptyList())
        assertEquals("undefined,undefined,undefined", runtime.evaluate(actions, emptyMap()))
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
        assertEquals(9, menus.walkTopDown().count { it.extension == "yml" })
    }

    @ParameterizedTest
    @ValueSource(strings = ["ch", "en"])
    fun `all bundled menus parse and utils compile`(language: String) {
        val menus = load(language, "menus").map(MenuParser(5)::parse)
        assertEquals(9, menus.size)
        assertTrue(menus.any { "shop" in it.commands })
        val functions = load(language, "functions").map { requireNotNull(it["functions"]).toString() }
        assertEquals(7, functions.size)
        val runtime = JavaScriptRuntime(NashornScriptEngineFactory().scriptEngine)
        runtime.install(functions)
        assertEquals("function", runtime.evaluate("typeof utils.renderPageTo", emptyMap()))
        val menu = MenuVariables()
        val vars = mapOf("menu" to menu)
        menu.setVar("amount", 64)
        runtime.evaluate("utils.addToVariable('amount', 1)", vars)
        assertEquals(64, (menu.getVar("amount") as Number).toInt())
        runtime.evaluate("utils.initPagination(['Alex', 'Steve', 'Sam'], 2, 1)", vars)
        assertEquals("Alex,Steve", runtime.evaluate("utils.getCurrentPageItems().join(',')", vars))
        assertEquals("Sam", runtime.evaluate("utils.turnPage('next'); utils.getCurrentPageItems().join(',')", vars))
    }
}
