package github.rugeovo.intermenu.config.reload

import github.rugeovo.intermenu.menu.session.MenuTimings
import github.rugeovo.intermenu.config.AnvilConfig
import github.rugeovo.intermenu.config.Config
import github.rugeovo.intermenu.config.FileWatcher
import github.rugeovo.intermenu.config.Lang
import github.rugeovo.intermenu.config.function.FunctionLibrary
import github.rugeovo.intermenu.config.util.DefaultDemoRelease
import github.rugeovo.intermenu.config.util.LanguageResources
import github.rugeovo.intermenu.config.yaml.loadYaml
import github.rugeovo.intermenu.menu.MenuConfig
import github.rugeovo.intermenu.menu.loading.MenuReloader
import java.io.File

/** 在主线程按依赖顺序加载全局配置、函数和菜单。 */
internal class ConfigReloader(private val watch: (File, File, File) -> Unit) {
    private val menus = MenuReloader()

    fun load(data: File, changed: Set<File>?, startup: Boolean = false): FileWatcher.Result {
        val start = System.nanoTime()
        val failures = ReloadFailures()
        val settings = data.resolve("config.yml")
        val anvil = data.resolve("Anvil.yml")
        val scope = ReloadScope(changed, settings)
        if (!startup) {
            if (scope.global) failures.attempt(settings) { Config.config = settings.loadYaml() }
            if (scope.affects(anvil)) failures.attempt(anvil) { AnvilConfig.config = anvil.loadYaml() }
        }

        // 菜单目录和语言均依赖刚读入的 config.yml。
        val language = Config.language
        val langFile = LanguageResources.langFile(language).absoluteFile.normalize()
        if (!startup && (scope.global || scope.affects(langFile))) {
            failures.attempt(langFile) { Lang.reload(language) }
        }
        val menuDir = data.resolve(Config.menuFolder).normalize()
        val functionDir = data.resolve("functions")
        if (startup) {
            failures.attempt(menuDir) {
                val menus = if (Config.installExamples) LanguageResources.menuResourcePath(language)
                    else "starter/$language/menus"
                DefaultDemoRelease.releaseDirectoryIfEmpty(menus, menuDir)
            }
            failures.attempt(functionDir) {
                if (Config.installExamples) {
                    DefaultDemoRelease.releaseDirectoryIfEmpty(LanguageResources.functionResourcePath(language), functionDir)
                }
            }
        }
        if (scope.refreshWatches) {
            failures.attempt(data) { watch(menuDir, functionDir, langFile.parentFile) }
        }
        if (scope.global || scope.affects(functionDir)) {
            failures.attempt(functionDir) { FunctionLibrary.reload(functionDir, scope.updates, failures::report) }
        }
        if (scope.global || scope.affects(menuDir)) {
            failures.attempt(menuDir) { menus.reload(menuDir, scope.updates, failures::report) }
        }
        MenuTimings.record(MenuTimings.Operation.RELOAD, start)
        return FileWatcher.Result(MenuConfig.menuConfig.size, failures.count)
    }

    fun close() {
        menus.close()
        FunctionLibrary.close()
    }
}
