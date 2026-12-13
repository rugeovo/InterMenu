package github.rugeovo.intermenu.config.util

import java.io.File
import java.nio.file.Files
import java.nio.file.LinkOption.NOFOLLOW_LINKS
import java.util.jar.JarFile

object DefaultDemoRelease {

    fun releaseDirectoryIfEmpty(resourceRoot: String, targetDir: File) {
        if (!targetDir.exists()) {
            targetDir.mkdirs()
        }
        val children = targetDir.listFiles() ?: emptyArray()
        if (children.isNotEmpty()) {
            return
        }

        installMissing(resourceRoot, targetDir)
    }

    // 菜单按文件名注册，函数按相对路径加载。保留移动过的同 ID 菜单。
    internal fun installMissing(resourceRoot: String, targetDir: File, byMenuId: Boolean = false) {
        val ids = if (byMenuId) targetDir.walkTopDown()
            .onEnter { !Files.isSymbolicLink(it.toPath()) }
            .onFail { _, error -> throw error }
            .filter { it.isFile && it.extension.equals("yml", ignoreCase = true) }
            .map { it.nameWithoutExtension }.toSet() else emptySet()
        val resources = listResourceFiles(resourceRoot)
        check(resources.isNotEmpty()) { "Missing bundled resources: $resourceRoot" }
        resources.forEach { resourcePath ->
            val relativePath = resourcePath.removePrefix("$resourceRoot/")
            val targetFile = File(targetDir, relativePath)
            if (targetFile.nameWithoutExtension in ids) return@forEach
            var parent = targetFile.parentFile
            while (parent != null && parent != targetDir) {
                if (Files.isSymbolicLink(parent.toPath())) return@forEach
                parent = parent.parentFile
            }
            releaseFileIfMissing(resourcePath, targetFile)
        }
    }

    fun releaseFileIfMissing(resourcePath: String, targetFile: File) {
        if (Files.exists(targetFile.toPath(), NOFOLLOW_LINKS)) {
            return
        }
        targetFile.parentFile?.mkdirs()
        copyResource(resourcePath, targetFile)
    }

    private fun listResourceFiles(resourceRoot: String): List<String> {
        val resourceUrl = DefaultDemoRelease::class.java.classLoader.getResource(resourceRoot)

        return if (resourceUrl != null && resourceUrl.protocol.equals("file", ignoreCase = true)) {
            val rootDir = File(resourceUrl.toURI())
            if (!rootDir.exists()) {
                emptyList()
            } else {
                rootDir.walkTopDown()
                    .filter { it.isFile }
                    .map { file -> "$resourceRoot/${file.relativeTo(rootDir).invariantSeparatorsPath}" }
                    .sorted()
                    .toList()
            }
        } else {
            val location = DefaultDemoRelease::class.java.protectionDomain.codeSource?.location?.toURI()
                ?: return emptyList()
            val sourceFile = File(location)
            if (!sourceFile.isFile) {
                return emptyList()
            }

            JarFile(sourceFile).use { jar ->
                val files = mutableListOf<String>()
                val entries = jar.entries()
                while (entries.hasMoreElements()) {
                    val entry = entries.nextElement()
                    if (!entry.isDirectory && entry.name.startsWith("$resourceRoot/")) {
                        files += entry.name
                    }
                }
                files.sorted()
            }
        }
    }

    private fun copyResource(resourcePath: String, targetFile: File) {
        val inputStream = DefaultDemoRelease::class.java.classLoader.getResourceAsStream(resourcePath)
            ?: error("Default demo resource not found: $resourcePath")

        inputStream.use { input ->
            Files.copy(input, targetFile.toPath())
        }
    }
}
