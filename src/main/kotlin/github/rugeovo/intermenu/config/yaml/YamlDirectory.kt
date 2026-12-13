package github.rugeovo.intermenu.config.yaml

import java.io.File
import java.nio.file.Files

/** 按相对路径排序。同名配置冲突或解析失败时，保留对应文件上次加载成功的数据。 */
internal class YamlDirectory<T : Any>(
    private val idOf: (File) -> String,
    private val parse: (File) -> T
) {
    private data class Entry<T>(val file: File, val value: T)

    private var entries = emptyMap<String, Entry<T>>()

    fun clear() {
        entries = emptyMap()
    }

    fun load(
        root: File,
        changed: Set<File>? = null,
        onError: (File, Exception) -> Unit
    ): Map<String, T> {
        val files = root.walkTopDown()
            .onEnter { !Files.isSymbolicLink(it.toPath()) }
            .onFail { _, error -> throw error }
            .filter { it.isFile && it.isYaml() }
            .sortedBy { it.relativeTo(root).invariantSeparatorsPath }
            .toList()
        val next = linkedMapOf<String, Entry<T>>()
        for ((id, candidates) in files.groupBy(idOf)) {
            val old = entries[id]
            val file = candidates.firstOrNull { it == old?.file } ?: candidates.first()
            for (duplicate in candidates - file) {
                onError(duplicate, IllegalArgumentException("Duplicate ID '$id' also defined by $file"))
            }
            val previous = old?.takeIf { it.file == file }
            val needsLoad = previous == null || changed == null || changed.any { file.toPath().startsWith(it.toPath()) }
            val entry = if (needsLoad) {
                try {
                    Entry(file, parse(file))
                } catch (error: Exception) {
                    onError(file, error)
                    previous
                }
            } else previous
            if (entry != null) next[id] = entry
        }
        entries = next
        return next.mapValues { it.value.value }
    }
}
