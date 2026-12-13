package github.rugeovo.intermenu.menu.session

import github.rugeovo.intermenu.api.OpenResult
import github.rugeovo.intermenu.api.OpenResult.Status
import github.rugeovo.intermenu.integration.MenuEvents
import github.rugeovo.intermenu.menu.ChestMenu
import github.rugeovo.intermenu.menu.MenuConfig
import github.rugeovo.intermenu.platform.serverThread
import github.rugeovo.intermenu.platform.topInventory
import java.util.concurrent.CompletableFuture

/** 一次打开请求。完成旧请求之前先移除待打开记录，避免回调覆盖新的请求。 */
internal class MenuOpening(val session: ChestMenu) {
    private val player = session.player
    private val menu = session.menu
    private var previous = player.topInventory()
    private val registered = MenuConfig[menu.menuId] === menu
    private val result = CompletableFuture<OpenResult>()

    fun start(): CompletableFuture<OpenResult> {
        val start = System.nanoTime()
        result.whenComplete { _, _ -> MenuTimings.record(MenuTimings.Operation.OPEN, start) }
        val afterClose = WindowTransitions.closing
        if (afterClose && MenuSessions.hasPending(player)) {
            return CompletableFuture.completedFuture(OpenResult.rejected(Status.SUPERSEDED))
        }
        MenuSessions.begin(this)
        WindowTransitions.dispatch {
            if (afterClose && player.isOnline && player.topInventory().type == org.bukkit.event.inventory.InventoryType.CRAFTING) {
                previous = player.topInventory()
            }
            startIfCurrent()
        }
        // 调用者取消返回的 Future 不会改变内部请求。
        return result.thenApply { it }
    }

    private fun startIfCurrent() {
        try {
            if (valid() && MenuEvents.allowOpen(session)) {
                if (valid()) runScripts()
            } else {
                cancel(Status.CANCELLED)
            }
        } catch (error: Exception) {
            failed(error)
        }
    }

    private fun valid(): Boolean {
        if (result.isDone) return false
        when {
            !MenuSessions.running -> cancel(Status.DISABLED)
            !player.isOnline -> cancel(Status.PLAYER_OFFLINE)
            player.topInventory() != previous -> cancel(Status.SUPERSEDED)
            menu.definition.permission?.let { !player.hasPermission(it) } == true -> cancel(Status.CANCELLED)
            registered && MenuConfig[menu.menuId] !== menu -> cancel(Status.SUPERSEDED)
            else -> return true
        }
        return false
    }

    private fun runScripts() {
        session.prepareView()
        if (!valid()) return
        session.scripts.run("open", menu.events.open).thenComposeAsync({
            if (!valid()) return@thenComposeAsync CompletableFuture.completedFuture(null)
            session.refresh()
            session.scripts.run("post_open", menu.events.postOpen)
        }, serverThread).whenCompleteAsync({ _, error ->
            if (result.isDone) return@whenCompleteAsync
            try {
                if (error != null) failed(error)
                else if (valid()) show()
            } catch (failure: Exception) {
                failed(failure)
            }
        }, serverThread)
    }

    private fun show() {
        if (!session.showView()) {
            cancel(Status.CANCELLED)
            return
        }
        if (result.isDone) return
        MenuSessions.finish(this)
        MenuEvents.opened(session)
        result.complete(OpenResult.opened(session.handle))
    }

    fun cancel(status: Status) {
        if (result.isDone) return
        MenuSessions.finish(this)
        result.complete(OpenResult.rejected(status))
        session.discardView()
    }

    private fun failed(error: Throwable) {
        session.scripts.report("open", error)
        cancel(Status.FAILED)
    }
}
