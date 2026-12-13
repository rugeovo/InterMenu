package github.rugeovo.intermenu.defaults

import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.ValueSource

class BundledFunctionsTest {
    @ParameterizedTest
    @ValueSource(strings = ["ch", "en"])
    fun `shop rejects overrides and stale catalog data before accessing the economy`(language: String) {
        val runtime = defaultFunctions(language)
        val script = """
            var catalog = {"icons.A.material": "minecraft:stone", "icons.A.buy": "8", "icons.A.sell": "2"};
            var vars = {product:"A", material:"minecraft:diamond", buy:1, amount:1};
            var menu = {
                getMenuConfig:function() { return {getString:function(path) { return catalog[path]; }}; },
                getVar:function(k) { return vars[k]; },
                setVar:function(k,v) { vars[k] = v; }
            };
            utils.selectProduct();
            var valid = vars.material === "minecraft:stone" && vars.buy === 8 && vars.sell === 2;
            catalog["icons.A.buy"] = "19";
            var stale = utils.buy() === false;
            vars.product = "../A";
            utils.selectProduct();
            valid && stale && vars.buy === 0 && vars.material === "minecraft:barrier" && utils.buy() === false;
        """.trimIndent()
        assertEquals(true, runtime.evaluate(script, emptyMap()))
    }

    class MenuVariables {
        private val variables = mutableMapOf<String, Any?>()
        fun setVar(key: String, value: Any?) { variables[key] = value }
        fun getVar(key: String) = variables[key]
    }

    @ParameterizedTest
    @ValueSource(strings = ["ch", "en"])
    fun `demo actions come from the replaceable function library`(language: String) {
        val runtime = defaultFunctions(language)
        val actions = "['buy','sell','extractEnchantments'].map(function(k) { return typeof utils[k] }).join(',')"
        assertEquals("function,function,function", runtime.evaluate(actions, emptyMap()))
        runtime.install(emptyList())
        assertEquals("undefined,undefined,undefined", runtime.evaluate(actions, emptyMap()))
    }

    @ParameterizedTest
    @ValueSource(strings = ["ch", "en"])
    fun `bundled helpers support session variables and pagination`(language: String) {
        val runtime = defaultFunctions(language)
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
