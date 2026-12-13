package github.rugeovo.intermenu.config.yaml

import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.io.File

class YamlDirectoryTest {
    @TempDir lateinit var root: File
    private val errors = mutableListOf<File>()
    private val attempts = mutableListOf<File>()
    private val directory = YamlDirectory(File::nameWithoutExtension) { file ->
        attempts.add(file)
        file.readText().toInt()
    }
    private fun load(changes: Set<File>? = null) = directory.load(root, changes) { file, _ -> errors.add(file) }

    @Test
    fun `failed edits retain last good values until corrected or deleted`() {
        val a = root.resolve("a.yml").apply { writeText("1") }
        val b = root.resolve("b.yml").apply { writeText("2") }
        assertEquals(mapOf("a" to 1, "b" to 2), load())
        attempts.clear()
        a.writeText("invalid")
        assertEquals(mapOf("a" to 1, "b" to 2), load(setOf(a)))
        assertEquals(listOf(a), errors)
        assertEquals(listOf(a), attempts)
        a.writeText("3")
        b.delete()
        assertEquals(mapOf("a" to 3), load())
        a.delete()
        assertTrue(load().isEmpty())
    }

    @Test
    fun `duplicate id does not silently take over the existing menu`() {
        val owner = root.resolve("z/shop.yml").apply { parentFile.mkdirs(); writeText("1") }
        load()
        val duplicate = root.resolve("a/shop.yml").apply { parentFile.mkdirs(); writeText("2") }
        assertEquals(mapOf("shop" to 1), load())
        assertEquals(listOf(duplicate), errors)
        owner.delete()
        assertEquals(mapOf("shop" to 2), load(setOf(owner)))
    }

    @Test
    fun `a directory event reloads only its own subtree and closing clears cached entries`() {
        val group = root.resolve("shop").apply { mkdirs() }
        val first = group.resolve("one.yml").apply { writeText("1") }
        val second = root.resolve("two.yml").apply { writeText("2") }
        load()
        attempts.clear()
        first.writeText("3")
        second.writeText("4")
        assertEquals(mapOf("one" to 3, "two" to 2), load(setOf(group)))
        assertEquals(listOf(first), attempts)
        directory.clear()
        assertEquals(mapOf("one" to 3, "two" to 4), load(emptySet()))
    }
}
