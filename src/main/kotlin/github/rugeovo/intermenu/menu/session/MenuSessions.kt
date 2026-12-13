package github.rugeovo.intermenu.menu.session

import github.rugeovo.intermenu.api.OpenResult.Status
import github.rugeovo.intermenu.menu.CustomMenuHolder
import github.rugeovo.intermenu.menu.data.Menu
import github.rugeovo.intermenu.platform.topInventory
import org.bukkit.Bukkit
import org.bukkit.entity.Player
import org.bukkit.event.player.PlayerQuitEvent
import org.bukkit.inventory.Inventory
import taboolib.common.platform.event.SubscribeEvent
import java.util.UUID

/** 同一玩家只能有一个待打开窗口。早先的异步 open 完成时不能抢回焦点。 */
internal object MenuSessions {
    private val pending = mutableMapOf<UUID, MenuOpening>()
    private val inputs = mutableMapOf<UUID, Inventory>()
    var running = false
        private set

    fun start() {
        running = true
    }

    fun hasPending(player: Player) = pending.containsKey(player.uniqueId)

    fun begin(request: MenuOpening) {
        pending.put(request.session.player.uniqueId, request)?.cancel(Status.SUPERSEDED)
    }

    fun finish(request: MenuOpening) {
        pending.remove(request.session.player.uniqueId, request)
    }

    fun invalidate(previous: Map<String, Menu>, next: Map<String, Menu>) {
        pending.values.filter {
            val menu = it.session.menu
            previous[menu.menuId] === menu && next[menu.menuId] !== menu
        }.forEach { it.cancel(Status.SUPERSEDED) }
    }

    fun input(player: Player, inventory: Inventory?) {
        if (inventory == null) inputs.remove(player.uniqueId) else inputs[player.uniqueId] = inventory
    }

    @SubscribeEvent
    fun onQuit(event: PlayerQuitEvent) {
        pending.remove(event.player.uniqueId)?.cancel(Status.PLAYER_OFFLINE)
        inputs.remove(event.player.uniqueId)
    }

    fun close() {
        running = false
        pending.values.toList().forEach { it.cancel(Status.DISABLED) }
        for (player in Bukkit.getOnlinePlayers()) {
            val top = player.topInventory()
            if (top.holder is CustomMenuHolder || inputs[player.uniqueId] == top) {
                player.closeInventory()
            }
        }
        inputs.clear()
    }
}
