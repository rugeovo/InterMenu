package github.rugeovo.intermenu.platform

import org.bukkit.Bukkit
import taboolib.common.platform.function.submit
import java.util.concurrent.CompletableFuture
import java.util.concurrent.Executor

/** 已在服务器线程时立即执行，保留 Kether 同步条件和占位符的返回语义。 */
internal val serverThread = Executor { action ->
    if (Bukkit.isPrimaryThread()) action.run() else submit { action.run() }
}

internal fun <T> onServerThread(block: () -> T): CompletableFuture<T> =
    CompletableFuture.supplyAsync(block, serverThread)
