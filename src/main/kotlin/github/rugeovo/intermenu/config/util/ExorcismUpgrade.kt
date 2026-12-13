package github.rugeovo.intermenu.config.util

import java.io.File
import java.nio.file.Files
import java.nio.file.StandardCopyOption.ATOMIC_MOVE
import java.nio.file.StandardCopyOption.REPLACE_EXISTING
import java.security.MessageDigest

/** 只迁移旧版原样示例。自定义脚本和备份不覆盖。 */
internal object ExorcismUpgrade {
    private val originals = mapOf(
        "ddda12b09a1afbad21206ad528c600bcc07141af97b701a8e1e55eab7a73194f" to "ch",
        "d97695bd2e2c397d84cee93729f0581ad97cbcec42026b44dcda479c3406c10e" to "en"
    )

    fun apply(root: File): Boolean {
        val file = root.resolve("Exorcism/ExorcismFun.yml").toPath()
        if (!Files.isRegularFile(file) || Files.isSymbolicLink(file) ||
            Files.isSymbolicLink(file.parent) || Files.isSymbolicLink(root.toPath())) return false
        val original = Files.readAllBytes(file)
        val normalized = original.toString(Charsets.UTF_8).removePrefix("\uFEFF").replace("\r\n", "\n")
        val digest = MessageDigest.getInstance("SHA-256").digest(normalized.toByteArray())
        val lang = originals[java.util.HexFormat.of().formatHex(digest)] ?: return false
        val path = "/defaults/$lang/functions/Exorcism/ExorcismFun.yml"
        val updated = checkNotNull(javaClass.getResourceAsStream(path)) { path }.use { it.readBytes() }
        val backup = file.resolveSibling("ExorcismFun.yml.bak")
        if (!Files.exists(backup)) Files.copy(file, backup)
        check(!Files.isSymbolicLink(backup) && Files.readAllBytes(backup).contentEquals(original)) {
            "Existing backup differs: $backup. Update $file manually."
        }
        val temp = Files.createTempFile(file.parent, "ExorcismFun-", ".tmp")
        try {
            Files.write(temp, updated)
            check(Files.readAllBytes(file).contentEquals(original)) { "File changed during migration: $file" }
            Files.move(temp, file, ATOMIC_MOVE, REPLACE_EXISTING)
        } finally {
            Files.deleteIfExists(temp)
        }
        return true
    }
}
