package github.rugeovo.intermenu.menu.script

import java.util.concurrent.CompletableFuture

/** 只读表达式需要立即返回。等待下一 tick 的 Future 会在服务器主线程造成死锁。 */
internal fun CompletableFuture<Any?>.immediateValue(): Any? {
    check(isDone) { "Expected a synchronous Kether expression" }
    return getNow(null)
}
