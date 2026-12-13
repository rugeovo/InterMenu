package github.rugeovo.intermenu.config

import github.rugeovo.intermenu.config.util.LanguageResources.normalizeLanguage
import taboolib.module.configuration.Config
import taboolib.module.configuration.Configuration

/**
 * 插件配置管理
 */
object Config {

    @Config("config.yml")
    lateinit var config: Configuration
        internal set

    /**
     * 任务最小周期（单位：tick）
     */
    val taskMinPeriod: Long
        get() = config.getLong("task.min_period", 5L).coerceAtLeast(1)

    /** 仅启动且目录为空时，按需安装完整演示。 */
    val installExamples: Boolean
        get() = config.getBoolean("install_examples", false)

    val menuFolder: String
        get() = config.getString("menu.folder", "menus") ?: "menus"

    /**
     * 默认语言
     */
    val language: String
        get() = normalizeLanguage(config.getString("language", "en"))

    /**
     * 默认材质类型
     */
    val menuDefaultMaterial: String
        get() = config.getString("menu.default_material", "STONE") ?: "STONE"

    /**
     * 按钮冷却期间重复点击时执行的 Kether 脚本，空字符串表示不执行
     */
    val cooldownScript: String
        get() = config.getString("menu.cooldown_script", "") ?: ""

    /** 连续 Shift 左键请求的最大间隔。0 表示保留所有输入。 */
    val shiftRepeatGapMillis: Long
        get() = config.getLong("menu.shift_repeat_gap_ms", 90L).coerceAtLeast(0L)
}
