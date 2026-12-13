package github.rugeovo.intermenu.menu.session

/** 只保存每类操作最近 256 个计时，不保留玩家、脚本或菜单引用。 */
internal object MenuTimings {
    enum class Operation { OPEN, RENDER, JAVASCRIPT, PAPI, RELOAD, TASK }

    private class Samples {
        val values = LongArray(256)
        var count = 0L
        @Synchronized fun record(elapsed: Long) {
            values[(count++ % values.size).toInt()] = elapsed
        }
        @Synchronized fun summary(): String {
            if (count == 0L) return "0"
            val n = minOf(values.size.toLong(), count).toInt()
            val p95 = values.copyOf(n).sortedArray()[(n * 95 - 1) / 100]
            return "$count / ${p95 / 1000} µs"
        }
    }

    private val samples = Operation.entries.associateWith { Samples() }
    fun record(op: Operation, start: Long) = samples.getValue(op).record(System.nanoTime() - start)
    fun summary() = samples.map { (op, data) -> "${op.name}  ${data.summary()}" }
}
