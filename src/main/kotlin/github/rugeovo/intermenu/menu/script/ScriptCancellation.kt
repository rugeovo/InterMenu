package github.rugeovo.intermenu.menu.script

import java.util.concurrent.CancellationException
import java.util.concurrent.CompletionException
import java.util.concurrent.ExecutionException

/** CompletableFuture.thenApply 等操作会把取消包装进 CompletionException。 */
internal fun isScriptCancellation(error: Throwable): Boolean {
    var cause = error
    while (cause is CompletionException || cause is ExecutionException) {
        cause = cause.cause ?: return false
    }
    return cause is CancellationException || cause.javaClass.simpleName == "QuestCloseException"
}
