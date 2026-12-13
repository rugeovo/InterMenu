package github.rugeovo.intermenu.architecture

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.io.File

/** 按项目约定检查顶格声明。函数文件和只服务于主类型的嵌套声明均可保留。 */
class KotlinLayoutTest {
    private val roots = listOf(File("src/main/kotlin"), File("src/test/kotlin"))
    private val type = Regex(
        """^(?:(?:public|internal|data|sealed|open|abstract|enum|value|annotation|fun)\s+)*(?:class|object|interface|typealias)\s+(\w+)"""
    )

    @Test
    fun `package follows the source directory`() {
        for (root in roots) {
            for (file in root.walkTopDown().filter { it.extension == "kt" }) {
                val path = file.parentFile.relativeTo(root).invariantSeparatorsPath
                val declaration = file.useLines { lines -> lines.firstOrNull { it.startsWith("package ") } }
                assertEquals("package " + path.replace('/', '.'), declaration, file.path)
            }
        }
    }

    @Test
    fun `a source file has at most one primary type with the same name`() {
        for (root in roots) {
            for (file in root.walkTopDown().filter { it.extension == "kt" }) {
                val names = file.readLines().mapNotNull { type.find(it)?.groupValues?.get(1) }
                assertTrue(names.isEmpty() || names == listOf(file.nameWithoutExtension)) {
                    "${file.path} declares $names"
                }
            }
        }
    }
}
