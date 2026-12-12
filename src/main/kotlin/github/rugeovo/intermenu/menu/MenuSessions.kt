package github.rugeovo.intermenu.menu

import org.bukkit.Bukkit
import org.bukkit.entity.Player
import org.bukkit.event.player.PlayerQuitEvent
import org.bukkit.inventory.Inventory
import taboolib.common.platform.event.SubscribeEvent
import taboolib.module.ui.InventoryViewProxy
import java.util.UUID

internal fun Player.topInventory(): Inventory = InventoryViewProxy.getTopInventory(openInventory)

/** 同一玩家只能有一个待打开窗口。早先的异步 open 完成时不能抢回焦点。 */
internal object MenuSessions {
    private val pending = mutableMapOf<UUID, ChestMenu>()
    private val inputs = mutableMapOf<UUID, Inventory>()
    var running = false
        private set

    fun start() {
        running = true
    }

    fun begin(session: ChestMenu) {
        pending[session.player.uniqueId] = session
    }

    fun pending(session: ChestMenu) = running && pending[session.player.uniqueId] === session

    fun finish(session: ChestMenu) {
        pending.remove(session.player.uniqueId, session)
    }

    fun input(player: Player, inventory: Inventory?) {
        if (inventory == null) inputs.remove(player.uniqueId) else inputs[player.uniqueId] = inventory
    }

    @SubscribeEvent
    fun onQuit(event: PlayerQuitEvent) {
        pending.remove(event.player.uniqueId)
        inputs.remove(event.player.uniqueId)
    }

    fun close() {
        running = false
        pending.clear()
        for (player in Bukkit.getOnlinePlayers()) {
            val top = player.topInventory()
            if (top.holder is CustomMenuHolder || inputs[player.uniqueId] == top) {
                player.closeInventory()
            }
        }
        inputs.clear()
    }
}
