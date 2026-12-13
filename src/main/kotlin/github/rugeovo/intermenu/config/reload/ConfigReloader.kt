package github.rugeovo.intermenu.config.reload

import github.rugeovo.intermenu.menu.session.MenuTimings
import github.rugeovo.intermenu.config.AnvilConfig
import github.rugeovo.intermenu.config.Config
import github.rugeovo.intermenu.config.FileWatcher
import github.rugeovo.intermenu.config.Lang
import github.rugeovo.intermenu.config.function.FunctionLibrary
import github.rugeovo.intermenu.config.util.DefaultDemoRelease
import github.rugeovo.intermenu.config.util.LanguageResources
import github.rugeovo.intermenu.config.util.ExorcismUpgrade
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
        if (scope.global && Config.installExamples) {
            failures.attempt(menuDir) {
                DefaultDemoRelease.installMissing(LanguageResources.menuResourcePath(language), menuDir, byMenuId = true)
            }
            failures.attempt(functionDir) {
                DefaultDemoRelease.installMissing(LanguageResources.functionResourcePath(language), functionDir)
            }
        } else if (startup) {
            failures.attempt(menuDir) {
                DefaultDemoRelease.releaseDirectoryIfEmpty("starter/$language/menus", menuDir)
            }
        }
        if (startup) {
            failures.attempt(functionDir) {
                if (ExorcismUpgrade.apply(functionDir)) {
                    taboolib.common.platform.function.info("Updated ExorcismFun.yml, previous file saved as ExorcismFun.yml.bak")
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
