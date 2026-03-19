package github.rugeovo.intermenu.config.util

import taboolib.common.platform.function.getDataFolder
import java.io.File

object LanguageResources {

    fun normalizeLanguage(language: String?): String {
        return when (language?.trim()?.lowercase()) {
            "ch", "zh", "cn" -> "ch"
            "en" -> "en"
            else -> "en"
        }
    }

    fun langFile(language: String): File {
        val normalizedLanguage = normalizeLanguage(language)
        return File(getDataFolder(), "lang/$normalizedLanguage.yml")
    }

    fun langResourcePath(language: String): String {
        return "defaults/${normalizeLanguage(language)}/lang.yml"
    }

    fun menuResourcePath(language: String): String {
        return "defaults/${normalizeLanguage(language)}/menus"
    }

    fun functionResourcePath(language: String): String {
        return "defaults/${normalizeLanguage(language)}/functions"
    }

    fun ensureLanguageFile(language: String) {
        DefaultDemoRelease.releaseFileIfMissing(
            langResourcePath(language),
            langFile(language)
        )
    }
}
