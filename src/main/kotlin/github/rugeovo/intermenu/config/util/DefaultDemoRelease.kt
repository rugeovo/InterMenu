package github.rugeovo.intermenu.config.util

import java.io.File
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

        listResourceFiles(resourceRoot).forEach { resourcePath ->
            val relativePath = resourcePath.removePrefix("$resourceRoot/")
            val targetFile = File(targetDir, relativePath)
            targetFile.parentFile?.mkdirs()
            copyResource(resourcePath, targetFile)
        }
    }

    fun releaseFileIfMissing(resourcePath: String, targetFile: File) {
        if (targetFile.exists()) {
            return
        }
        targetFile.parentFile?.mkdirs()
        copyResource(resourcePath, targetFile)
    }

    private fun listResourceFiles(resourceRoot: String): List<String> {
        val resourceUrl = DefaultDemoRelease::class.java.classLoader.getResource(resourceRoot)
            ?: return emptyList()

        return if (resourceUrl.protocol.equals("file", ignoreCase = true)) {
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
            targetFile.outputStream().use { output ->
                input.copyTo(output)
            }
        }
    }
}
