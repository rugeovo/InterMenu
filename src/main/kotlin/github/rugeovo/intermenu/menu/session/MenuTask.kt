package github.rugeovo.intermenu.menu.session

import github.rugeovo.intermenu.menu.ChestMenu
import taboolib.common.platform.function.submit
import taboolib.common.platform.service.PlatformExecutor
import java.util.concurrent.CompletableFuture

/** 周期脚本上一次执行尚未结束时跳过本次调度。 */
internal class MenuTask(private val session: ChestMenu) {
    private var task: PlatformExecutor.PlatformTask? = null

    fun start() {
        val config = session.menu.task
        if (!config.isValid) return
        val failures = java.util.concurrent.atomic.AtomicInteger()
        var previous: CompletableFuture<*>? = null
        task = submit(delay = config.period, period = config.period) {
            if (!session.player.isOnline || session.inventory == null || !MenuSessions.running) {
                cancel()
            } else if (previous?.isDone != false) {
                if (failures.get() >= 3) {
                    cancel()
                    return@submit
                }
                val start = System.nanoTime()
                previous = session.scripts.run("task", config.script).whenComplete { _, error ->
                    MenuTimings.record(MenuTimings.Operation.TASK, start)
                    if (error == null) failures.set(0) else failures.incrementAndGet()
                }
            }
        }
    }

    fun stop() {
        task?.cancel()
        task = null
    }
}
