package github.rugeovo.intermenu.api

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Test
import java.io.PrintWriter
import java.io.StringWriter
import java.util.jar.JarFile
import java.util.spi.ToolProvider

/** 直接检查交给接入方的 JAR。新增签名可以通过，删除或修改已发布签名必须先处理兼容性。 */
class ApiSignatureTest {
    @Test
    fun `published API keeps v1 signatures without implementation dependencies`() {
        val path = System.getProperty("intermenu.apiJar")
        val classes = JarFile(path).use { jar ->
            jar.entries().asSequence().map { it.name }.filter { it.endsWith(".class") }
                .map { it.removeSuffix(".class").replace('/', '.') }.toList()
        }
        val output = StringWriter()
        val writer = PrintWriter(output)
        val javap = ToolProvider.findFirst("javap").orElseThrow { IllegalStateException("Run tests with a JDK") }
        val exit = javap.run(writer, writer, "-public", "-classpath", path, *classes.toTypedArray())
        val signatures = output.toString()
        assertEquals(0, exit, signatures)
        assertFalse(Regex("""\b(?:kotlin\.|taboolib\.|github\.rugeovo\.intermenu\.(?!api\.))""").containsMatchIn(signatures))
        val actual = members(signatures.replace("github.rugeovo.intermenu.api.", ""))
        val baseline = requireNotNull(javaClass.getResource("/api/v1.txt")).readText()
        assertEquals(emptySet<String>(), members(baseline) - actual, "Missing v1 API members")
    }

    private fun members(source: String): Set<String> = buildSet {
        var owner = ""
        for (line in source.lineSequence()) {
            if (line.startsWith("public ")) {
                owner = line.trimEnd()
                add(owner)
            } else if (line.startsWith("  public ")) {
                add(owner + " " + line.trim())
            }
        }
    }
}
