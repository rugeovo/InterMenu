package github.rugeovo.intermenu.menu

import github.rugeovo.intermenu.config.AnvilConfig
import github.rugeovo.intermenu.metrics.ItemsUtility
import org.bukkit.Material
import org.bukkit.entity.Player
import taboolib.common.platform.function.submit
import taboolib.module.chat.colored
import taboolib.module.ui.buildMenu
import taboolib.module.ui.type.Anvil
import github.rugeovo.intermenu.kether.replacePlaceholder
import java.util.concurrent.CompletableFuture

/** 取消时返回 null，保留菜单中原有的变量。关闭窗口后才恢复 Kether 执行。 */
internal fun requestAnvilInput(player: Player, defaultText: String): CompletableFuture<String?> {
    val result = CompletableFuture<String?>()
    val display = AnvilConfig.inputItemSection.toMutableMap()
    val initial = defaultText.ifBlank { display["name"]?.toString() ?: " " }
    display["name"] = initial
    var text = initial
    var accepted: String? = null
    val inventory = buildMenu<Anvil>(AnvilConfig.title.replacePlaceholder(player).colored()) {
        set(0, ItemsUtility.createMenuItem(player, Material.PAPER, display))
        onRename { _, value, _ -> text = value }
        onClick(lock = true) { event ->
            if (event.rawSlot != 2 || accepted != null) return@onClick
            accepted = text
            val holder = player.topInventory().holder
            submit {
                if (player.isOnline && player.topInventory().holder === holder) player.closeInventory()
            }
        }
        onClose {
            MenuSessions.input(player, null)
            if (MenuSessions.running) result.complete(accepted) else result.cancel(false)
        }
    }
    if (player.openInventory(inventory) == null) {
        result.complete(null)
    } else {
        MenuSessions.input(player, inventory)
    }
    return result
}
