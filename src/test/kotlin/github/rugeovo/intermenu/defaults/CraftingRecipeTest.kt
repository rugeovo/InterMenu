package github.rugeovo.intermenu.defaults

import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.ValueSource

class CraftingRecipeTest {
    @ParameterizedTest
    @ValueSource(strings = ["ch", "en"])
    fun `incomplete recipes never silently omit a material`(language: String) {
        val runtime = defaultFunctions(language)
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
}
