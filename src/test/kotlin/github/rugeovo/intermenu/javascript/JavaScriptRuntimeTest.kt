package github.rugeovo.intermenu.javascript

import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import org.openjdk.nashorn.api.scripting.NashornScriptEngineFactory
import javax.script.ScriptException

class JavaScriptRuntimeTest {
    private val runtime = JavaScriptRuntime(NashornScriptEngineFactory().scriptEngine, capacity = 2)

    @Test
    fun `crafting scripts can enumerate and read plain configuration maps`() {
        val items = linkedMapOf("A" to "diamond", "B" to "stone")
        val code = "var names = []; for (var k in items) names.push(items[k]); items.A + ':' + names.join(',')"
        assertEquals("diamond:diamond,stone", runtime.evaluate(code, mapOf("items" to items)).toString())
    }

    @Test
    fun `utils bind to this invocation and globals cannot leak between players`() {
        runtime.install(listOf("function who() { return player + ':' + typeof clickEvent; }"))
        val code = "var local = 42; utils.who()"
        assertEquals("Alex:string", runtime.evaluate(code, mapOf("player" to "Alex", "clickEvent" to "event")))
        assertEquals("Steve:undefined", runtime.evaluate(code, mapOf("player" to "Steve")))
        assertEquals("undefined", runtime.evaluate("typeof local", emptyMap()))
    }

    @Test
    fun `nested calls restore outer globals and helpers`() {
        runtime.install(listOf("function who() { return player; }"))
        val nested = java.util.function.Supplier { runtime.evaluate("utils.who()", mapOf("player" to "Steve")) }
        val result = runtime.evaluate("utils.who() + nested.get() + utils.who()", mapOf("player" to "Alex", "nested" to nested))
        assertEquals("AlexSteveAlex", result.toString())
    }

    @Test
    fun `same Java hash code cannot select another script`() {
        assertEquals("'Aa'".hashCode(), "'BB'".hashCode())
        assertEquals("Aa", runtime.evaluate("'Aa'", emptyMap()))
        assertEquals("BB", runtime.evaluate("'BB'", emptyMap()))
    }

    @Test
    fun `failed function compilation keeps prior library and successful reload replaces it`() {
        runtime.install(listOf("function valOf() { return 10; }"))
        assertThrows(ScriptException::class.java) { runtime.install(listOf("function valOf( {")) }
        assertEquals(10, runtime.evaluate("utils.valOf()", emptyMap()))
        runtime.install(listOf("function valOf() { return 20; }"))
        assertEquals(20, runtime.evaluate("utils.valOf()", emptyMap()))
    }
}
