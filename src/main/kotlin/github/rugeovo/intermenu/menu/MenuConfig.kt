package github.rugeovo.intermenu.menu

import github.rugeovo.intermenu.config.Config
import github.rugeovo.intermenu.config.Lang
import github.rugeovo.intermenu.menu.data.Bindings
import github.rugeovo.intermenu.menu.data.Menu
import github.rugeovo.intermenu.metrics.ItemsUtility
import org.bukkit.Material
import org.bukkit.inventory.ItemStack
import taboolib.module.configuration.Configuration
import java.io.File
import java.util.Collections

/** 菜单和绑定物品索引始终来自同一批配置。 */
object MenuConfig {
    @Volatile
    private var snapshot = Snapshot(emptyMap())

    val menuConfig: Map<String, Menu> get() = snapshot.menus

    operator fun get(id: String): Menu? = snapshot.menus[id]

    internal fun parse(file: File): Menu {
        val config = file.bufferedReader().use { Configuration.loadFromReader(it) }
        val definition = MenuParser(Config.taskMinPeriod) { requested, minimum ->
            Lang.send("task.period_adjusted", null, "period" to requested, "minPeriod" to minimum)
        }.parse(config.toMap())
        val bindings = Bindings(definition.commands, definition.itemDisplays.map(ItemsUtility::createMenuItem))
        return Menu(file.nameWithoutExtension, definition, bindings, config)
    }

    internal fun publish(menus: Map<String, Menu>) {
        snapshot = Snapshot(Collections.unmodifiableMap(LinkedHashMap(menus)))
    }

    internal fun matchItem(item: ItemStack): Menu? =
        snapshot.byMaterial[item.type]?.firstOrNull { (binding, _) -> binding.isSimilar(item) }?.second

    private class Snapshot(val menus: Map<String, Menu>) {
        val byMaterial: Map<Material, List<Pair<ItemStack, Menu>>> = menus.values
            .flatMap { menu -> menu.bindings.items.map { it to menu } }
            .groupBy { (item, _) -> item.type }
    }
}
