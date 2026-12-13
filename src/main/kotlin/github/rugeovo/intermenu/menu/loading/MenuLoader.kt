package github.rugeovo.intermenu.menu.loading

import github.rugeovo.intermenu.config.Config
import github.rugeovo.intermenu.config.Lang
import github.rugeovo.intermenu.config.yaml.loadYaml
import github.rugeovo.intermenu.item.MenuItemFactory
import github.rugeovo.intermenu.menu.data.Bindings
import github.rugeovo.intermenu.menu.data.Menu
import github.rugeovo.intermenu.menu.parser.MenuParser
import github.rugeovo.intermenu.menu.parser.validateDisplays
import org.bukkit.Material
import org.bukkit.NamespacedKey
import org.bukkit.persistence.PersistentDataType
import taboolib.module.configuration.Configuration
import java.io.File
import java.io.StringReader

internal fun loadMenu(file: File): Menu = buildMenu(file.nameWithoutExtension, file.loadYaml())

internal fun loadMenu(id: String, yaml: String): Menu =
    buildMenu(id, StringReader(yaml).use { Configuration.loadFromReader(it) })

/** 只有定义和绑定物品都构建成功后，这个版本才可发布。 */
private fun buildMenu(id: String, config: Configuration): Menu {
    val definition = MenuParser(Config.taskMinPeriod) { requested, minimum ->
        Lang.send("task.period_adjusted", null, "period" to requested, "minPeriod" to minimum)
    }.parse(config.toMap())
    definition.validateDisplays { name -> Material.getMaterial(name)?.isItem == true && name != "AIR" }
    val items = definition.itemDisplays.mapIndexed { index, display ->
        try {
            MenuItemFactory.createBinding(display).also { item ->
                if (definition.tagBindings) {
                    val meta = requireNotNull(item.itemMeta)
                    meta.persistentDataContainer.set(NamespacedKey("intermenu", "binding"), PersistentDataType.STRING, "$id/$index")
                    check(item.setItemMeta(meta)) { "Could not attach binding identity" }
                }
            }
        } catch (error: Exception) {
            throw IllegalArgumentException("bindings.items[$index].display: ${error.message}", error)
        }
    }
    val bindings = Bindings(definition.commands, items)
    return Menu(id, definition, bindings, config)
}
